#!/usr/bin/env python3
"""Audit an actual unsigned device IPA on macOS; never infer this from source checks."""
import argparse
import hashlib
import os
from pathlib import Path, PurePosixPath
import plistlib
import re
import stat
import subprocess
import tempfile
import zipfile


def require(condition, message):
    if not condition:
        raise RuntimeError(message)


def command(*args):
    return subprocess.check_output(args, text=True, stderr=subprocess.STDOUT)


def check_binary(binary):
    require(command('xcrun', 'lipo', '-archs', str(binary)).strip() == 'arm64', f'Expected arm64 only: {binary.name}')
    output = command('xcrun', 'vtool', '-show-build', str(binary))
    require(re.search(r'platform\s+IOS\b', output) is not None, 'Expected Mach-O platform IOS, not simulator')
    require(re.search(r'minos\s+16\.0(?:\.0)?\b', output) is not None, 'Deployment target must be 16.0')
    loads = command('xcrun', 'otool', '-l', str(binary))
    require('LC_CODE_SIGNATURE' not in loads, 'Unexpected Mach-O signature command')
    libraries = command('xcrun', 'otool', '-L', str(binary))
    for row in libraries.splitlines()[1:]:
        name = row.strip().split(' (')[0]
        require(name.startswith(('/System/Library/', '/usr/lib/')) or name.startswith('@rpath/libswift'), f'Unexpected dependency: {name}')
        require('LVShared.framework' not in name, 'Static LVShared must not be dynamically loaded')


def audit(path):
    require(os.uname().sysname == 'Darwin', 'IPA Mach-O audit requires macOS')
    command('unzip', '-tq', str(path))
    with zipfile.ZipFile(path) as archive:
        require(archive.testzip() is None, 'ZIP CRC failure')
        names = archive.namelist()
        require(len(names) == len(set(names)), 'Duplicate ZIP paths')
        for item in archive.infolist():
            parts = PurePosixPath(item.filename).parts
            require(parts and parts[0] == 'Payload' and '..' not in parts and '\\' not in item.filename, 'Invalid IPA member path')
            mode = item.external_attr >> 16
            require(not stat.S_ISLNK(mode), 'Unexpected symlink in device payload')
            require('_CodeSignature' not in parts and not item.filename.endswith('.mobileprovision'), 'Signing/provisioning material found')
            require('LVShared.framework' not in parts, 'Static framework was embedded twice')
        apps = {PurePosixPath(n).parts[1] for n in names if len(PurePosixPath(n).parts) > 1}
        require(apps == {'LVPilot.app'}, 'Expected a single Payload/LVPilot.app')
        prefix = 'Payload/LVPilot.app/'
        info = plistlib.loads(archive.read(prefix + 'Info.plist'))
        require(info.get('CFBundleIdentifier') == 'moe.tarsin.localviewer.cmppilot', 'Wrong bundle identifier')
        require(info.get('CFBundleShortVersionString') == '0.1.0' and info.get('CFBundleVersion') == '1', 'Wrong app version')
        require(info.get('CFBundleDisplayName') == 'LocalViewer CMP', 'Wrong display name')
        require(info.get('DTPlatformName') == 'iphoneos', 'Expected iphoneos platform')
        require(info.get('MinimumOSVersion') == '16.0', 'Wrong minimum iOS version')
        require(info.get('CADisableMinimumFrameDurationOnPhone') is True, 'High refresh key missing')
        require(info.get('UIApplicationSceneManifest', {}).get('UIApplicationSupportsMultipleScenes') is False, 'Expected a single scene')
        require(not any(k.endswith('UsageDescription') for k in info), 'Stage 0 must not request permissions')
        privacy = plistlib.loads(archive.read(prefix + 'PrivacyInfo.xcprivacy'))
        require(privacy.get('NSPrivacyTracking') is False and privacy.get('NSPrivacyCollectedDataTypes') == [], 'Unexpected privacy declaration')
        access = privacy.get('NSPrivacyAccessedAPITypes', [])
        require(any(x.get('NSPrivacyAccessedAPIType') == 'NSPrivacyAccessedAPICategoryUserDefaults' and 'CA92.1' in x.get('NSPrivacyAccessedAPITypeReasons',[]) for x in access), 'UserDefaults privacy reason missing')
        require(info.get('CFBundleIcons',{}).get('CFBundlePrimaryIcon',{}).get('CFBundleIconName') == 'AppIcon', 'Compiled app icon declaration missing')
        require(prefix + 'Assets.car' in names, 'Asset catalog missing')
        executable = prefix + info['CFBundleExecutable']
        require(archive.getinfo(executable).external_attr >> 16 & 0o111 != 0, 'Main executable lacks ZIP execute permissions')
        frameworks = [n for n in names if '/Frameworks/' in n and not n.endswith('/')]
        require(all(PurePosixPath(n).name.startswith('libswift') and n.endswith('.dylib') for n in frameworks), 'Unexpected embedded runtime')
        with tempfile.TemporaryDirectory(prefix='lv-ipa-audit-') as tmp:
            archive.extractall(tmp)
            app = Path(tmp) / 'Payload/LVPilot.app'
            binary = app / info['CFBundleExecutable']
            check_binary(binary)
            signed = subprocess.run(['codesign','-dvv',str(app)],capture_output=True,text=True)
            require(signed.returncode != 0 and 'not signed' in signed.stderr.lower(), 'Expected explicitly unsigned application')
    print('PASS: device IPA platform IOS / arm64 / minos 16.0 / icon / privacy / permissions / unsigned / static linkage / ZIP CRC')
    print('SHA256:', hashlib.sha256(path.read_bytes()).hexdigest())


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('ipa', type=Path)
    audit(parser.parse_args().ipa.resolve())
