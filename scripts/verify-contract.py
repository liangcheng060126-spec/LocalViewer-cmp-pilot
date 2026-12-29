#!/usr/bin/env python3
"""Portable, stdlib-only Stage 0 source contract. Does not claim Apple SDK validation."""
from pathlib import Path
import hashlib
import json
import plistlib
import re
import shutil
import struct
import subprocess
import sys
import tomllib
import zlib

ROOT = Path(__file__).resolve().parents[1]
CHECKS = 0


def require(ok, message):
    global CHECKS
    CHECKS += 1
    if not ok:
        raise AssertionError(message)


def text(path):
    return (ROOT / path).read_text(encoding='utf-8')


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def icon_contract():
    path = ROOT / 'iosApp/Resources/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png'
    data = path.read_bytes()
    require(sha(path) == 'c8f4441f03ed102c3a3e3f545def542c510b36cc18c8e0550d684338d10b97e4', 'Original icon SHA-256 changed')
    require(data[:8] == b'\x89PNG\r\n\x1a\n', 'Invalid PNG signature')
    cursor, image_data, ended = 8, bytearray(), False
    while cursor < len(data):
        size = struct.unpack_from('>I', data, cursor)[0]
        kind = data[cursor+4:cursor+8]
        chunk = data[cursor+8:cursor+8+size]
        require(len(chunk) == size, 'Truncated PNG chunk')
        crc = struct.unpack_from('>I', data, cursor+8+size)[0]
        require(zlib.crc32(kind+chunk) & 0xffffffff == crc, 'PNG chunk CRC mismatch')
        if kind == b'IHDR':
            require(struct.unpack('>IIBBBBB',chunk) == (1024,1024,8,2,0,0,0), 'Icon must be 1024x1024 noninterlaced 8-bit RGB')
        if kind == b'IDAT':
            image_data.extend(chunk)
        if kind == b'IEND':
            ended = True
        cursor += size+12
    require(ended and cursor == len(data), 'Missing IEND or trailing PNG bytes')
    raw = zlib.decompress(image_data)
    require(len(raw) == 1024*(1+1024*3), 'Unexpected decoded RGB size')
    require(all(raw[row*(1+1024*3)] in range(5) for row in range(1024)), 'Invalid PNG filter')


def palette_contract():
    solar = text('shared/src/commonMain/kotlin/lv/theme/SolarizedColors.kt')
    consts = {}
    for name,value in re.findall(r'const val (\w+) = (\w+)',solar):
        consts[name] = int(value[:-1],16) if value.startswith('0x') else consts[value]
    source = text('shared/src/commonMain/kotlin/lv/theme/ColorPalettes.kt')
    calls = re.findall(r'^    palette\(([^\n]+)\), // (.+)$',source,re.M)
    fixture = json.loads(text('docs/upstream-palette-stops.json'))
    require(len(calls) == len(fixture) == 69, 'Expected 69 original five-color palettes')
    for index,((args,name),expected) in enumerate(zip(calls,fixture),1):
        values = [int(x.strip(),16) if x.strip().startswith('0x') else consts[x.strip()] for x in args.split(',')]
        require(values == expected['argb'] and len(values) == 5 and name == expected['name'] and index == expected['id'], f'Palette {index} differs from original')
    choices = json.loads(text('docs/upstream-theme-choices.json'))
    require(list(map(int,choices['color_theme_values'])) == [0,1]+list(range(3,70)), 'Wrong light menu order')
    require(list(map(int,choices['dark_color_theme_values'])) == [-1,0,2]+list(range(3,70)), 'Wrong dark menu order')
    require(len(choices['color_theme_entries']) == 69 and len(choices['dark_color_theme_entries']) == 70, 'Wrong menu length')
    theme = text('shared/src/commonMain/kotlin/lv/theme/EhTheme.kt')
    require('MotionScheme by MotionScheme.expressive()' in theme and 'defaultSpatialSpec() = defaultEffectsSpec<T>()' in theme, 'Original motion scheme lost')
    require('@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")' in theme, 'Pinned M3 1.9.0 motion adapter changed')


def defaults_contract():
    expected = json.loads(text('docs/settings-defaults.json'))
    prefs = text('shared/src/commonMain/kotlin/lv/UiPreferences.kt')
    actual = dict(re.findall(r'val (\w+): (?:Int|Boolean) = (-?\d+|true|false)',prefs))
    for row in expected:
        require(actual.get(row['property']) == str(row['default']).lower(), 'Default mismatch: '+row['key'])
        require('"'+row['key']+'"' in prefs, 'Persisted key missing: '+row['key'])
    require(actual['enableSecure'] == 'false', 'Background privacy must default to OFF')


def build_contract():
    versions = tomllib.loads(text('gradle/libs.versions.toml'))['versions']
    require(versions == dict(kotlin='2.4.20',compose='1.11.0',material3='1.9.0',agp='9.3.1',activity='1.13.0'), 'Toolchain pins drifted')
    wrapper = text('gradle/wrapper/gradle-wrapper.properties')
    require('gradle-9.5.0-bin.zip' in wrapper and 'distributionSha256Sum=553c78f50dafcd54d65b9a444649057857469edf836431389695608536d6b746' in wrapper, 'Official Gradle 9.5.0 checksum missing')
    shared = text('shared/build.gradle.kts')
    for part in ['jvmToolchain(21)','compileSdk = 36','minSdk = 31','JvmTarget.JVM_17','iosArm64()','iosSimulatorArm64()','isStatic = true','baseName = "LVShared"','osVersionMin.ios_arm64=16.0','osVersionMin.ios_simulator_arm64=16.0','withHostTestBuilder']:
        require(part in shared, 'Shared build contract missing: '+part)
    preview = text('androidPreview/build.gradle.kts')
    for part in ['moe.tarsin.localviewer.cmppreview','CAPABILITY_PROFILE','capabilityProfile in setOf("ios", "android")','jvmToolchain(21)']:
        require(part in preview, 'Preview build contract missing: '+part)
    require('local.properties' in text('.gitignore') and '**/build/' in text('.gitignore'), 'Local build files must be ignored')
    project = text('iosApp/project.yml')
    installer = text('scripts/install-xcodegen.sh')
    digest = 'a2e905fb68446e9bb4008cdfe2e13e3f176d0cbcca828b71770f8e53fca91b73'
    require('2.44.1' in project and digest in project and digest in installer and 'shasum -a 256 -c' in installer, 'XcodeGen release must be checksum locked')
    require('embed: false' in project and 'link: true' in project and 'buildScripts:' not in project and 'preBuildScripts:' not in project, 'Static framework must have a single prelinked entry')
    require('moe.tarsin.localviewer.cmppilot' in project and 'SWIFT_VERSION: "5.0"' in project and 'IPHONEOS_DEPLOYMENT_TARGET: "16.0"' in project, 'Xcode target settings drifted')
    script = text('scripts/build-unsigned-ipa.sh')
    require(script.count(':shared:linkReleaseFrameworkIosArm64') == 1, 'Multiple framework linking entry points')
    for part in ['ARCHS=arm64','CODE_SIGNING_ALLOWED=NO','CODE_SIGNING_REQUIRED=NO','verify-ipa.py','SHA256SUMS.txt','timings.json','LVPilot-0.1.0-1-ios-arm64-unsigned.ipa']:
        require(part in script, 'IPA build script missing: '+part)
    ci = text('codemagic.yaml')
    for part in ['pilot-device:','mac_mini_m2','xcode: "26.4"','java: 21','max_build_duration: 60','pattern: pilot/stage0','pattern: main','~/.konan']:
        require(part in ci, 'Codemagic contract missing: '+part)


def native_contract():
    info = plistlib.loads((ROOT/'iosApp/Config/Info.plist').read_bytes())
    require(info['CFBundleDisplayName'] == 'LocalViewer CMP' and info['CADisableMinimumFrameDurationOnPhone'] is True, 'iOS display/refresh contract')
    manifest = info['UIApplicationSceneManifest']
    require(manifest['UIApplicationSupportsMultipleScenes'] is False, 'Expected single-scene application')
    require(manifest['UISceneConfigurations']['UIWindowSceneSessionRoleApplication'][0]['UISceneDelegateClassName'].endswith('.SceneDelegate'), 'SceneDelegate not registered')
    require(not any(key.endswith('UsageDescription') for key in info), 'Stage 0 has no permission requests')
    privacy = plistlib.loads((ROOT/'iosApp/Resources/PrivacyInfo.xcprivacy').read_bytes())
    require(privacy['NSPrivacyTracking'] is False and privacy['NSPrivacyCollectedDataTypes'] == [], 'Stage 0 privacy declaration')
    require(privacy['NSPrivacyAccessedAPITypes'] == [{'NSPrivacyAccessedAPIType':'NSPrivacyAccessedAPICategoryUserDefaults','NSPrivacyAccessedAPITypeReasons':['CA92.1']}], 'Isolated UserDefaults requires CA92.1')
    scene = text('iosApp/App/SceneDelegate.swift')
    require(scene.count('MainViewControllerKt.makeRoot(host: host)') == 1 and 'UIWindow(windowScene: windowScene)' in scene, 'Expected one Compose root in correct scene')
    host = text('iosApp/App/HostServices.swift')
    require('moe.tarsin.localviewer.cmppilot.stage0' in host and 'UserDefaults.standard' not in host, 'iOS defaults must be isolated')
    require('private var secure = false' in host and 'setActive(false)' in scene, 'Native privacy default/lifecycle mismatch')
    labels = text('shared/src/commonMain/kotlin/lv/Labels.kt')
    for label in ['滚动模式','翻页模式','展开调速面板','按行滚动','按页滚动']:
        require(label in labels, 'Original reader wording missing: '+label)
    common = ROOT/'shared/src/commonMain/kotlin/lv'
    for file in common.rglob('*.kt'):
        source = file.read_text(encoding='utf-8')
        require(not re.search(r'^import (?:android\.|java\.|javax\.|com\.hippo\.|com\.ehviewer\.)',source,re.M), 'Platform dependency leaked into commonMain: '+str(file))
        require(not re.search(r'\b(?:java|javax)\.[A-Za-z]',source), 'Fully qualified JVM reference leaked into commonMain: '+str(file))
        require(not re.search(r'"\?{3,}"',source), 'Text encoding replacement found: '+str(file))


def provenance_contract():
    for row in json.loads(text('docs/upstream-manifest.json')):
        path = Path(row['repository']) / row['source']
        # Cloud clone does not have the original local checkouts. Local verification does.
        if path.is_file():
            require(sha(path) == row['sha256'], 'Upstream changed since extraction: '+row['source'])
        require(re.fullmatch(r'[0-9a-f]{40}',row['commit']) is not None, 'Unpinned provenance commit')
        destination = ROOT / row['destination']
        if row['adaptation'] == 'Package rename only':
            restored = destination.read_text(encoding='utf-8').replace('package lv.theme','package com.hippo.ehviewer.ui.theme').replace('package lv.reader','package com.hippo.ehviewer.ui.reader')
            if path.is_file():
                require(restored == path.read_text(encoding='utf-8'), 'Unapproved change to copied original: '+row['source'])
    icon_manifest = json.loads(text('docs/material-icons-provenance.json'))
    require(sum(x['source'].endswith(('/LibraryBooks.kt','/Explore.kt','/History.kt','/Settings.kt')) for x in icon_manifest['files']) == 8, 'Expected eight material nav vectors')
    for row in icon_manifest['files']:
        require(sha(ROOT/row['destination']) == row['sha256'], 'Material vector source changed')


def main():
    required = text('docs/stage0-file-list.txt').splitlines()
    for path in required:
        if path.strip():
            require((ROOT/path).is_file(), 'Required file missing: '+path)
    icon_contract()
    palette_contract()
    defaults_contract()
    build_contract()
    native_contract()
    provenance_contract()
    bash = Path('C:/Program Files/Git/bin/bash.exe') if sys.platform == 'win32' else Path(shutil.which('bash') or '/bin/bash')
    require(bash.is_file(), 'bash is required for shell syntax checks')
    for script in ['scripts/install-xcodegen.sh','scripts/build-unsigned-ipa.sh']:
        require(subprocess.run([str(bash),'-n',script],cwd=ROOT).returncode == 0, 'Shell syntax error: '+script)
    for script in ['scripts/verify-contract.py','scripts/verify-ipa.py']:
        compile(text(script),script,'exec')
    swift = shutil.which('swiftc')
    if swift:
        files = sorted(str(p) for p in (ROOT/'iosApp/App').glob('*.swift'))
        require(subprocess.run([swift,'-frontend','-parse','-swift-version','5','-warnings-as-errors',*files]).returncode == 0,'Swift 5 syntax failed')
    else:
        print('INFO: Swift frontend not on this host PATH; run the documented WSL Swift 5 parse separately.')
    print(f'PASS: {CHECKS} source contract checks, 69 palettes / original defaults / RGB PNG CRC / locked toolchain / native structure / provenance / shell syntax')


if __name__ == '__main__':
    main()
