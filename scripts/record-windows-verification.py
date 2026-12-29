#!/usr/bin/env python3
"""Record existing real command outputs after completing the Windows verification run."""
from datetime import datetime
from pathlib import Path
import hashlib
import json
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]


def read_log(name):
    raw = (ROOT/name).read_bytes()
    return raw.decode('utf-16') if raw.startswith(b'\xff\xfe') else raw.decode('utf-8-sig')


def main():
    tests = []
    for path in sorted((ROOT/'shared/build/test-results/testAndroidHostTest').glob('*.xml')):
        row = ET.parse(path).getroot().attrib
        tests.append({key:row[key] for key in ['name','tests','failures','errors','skipped','time','timestamp']})
        assert int(row['failures']) == int(row['errors']) == int(row['skipped']) == 0
    assert sum(int(row['tests']) for row in tests) == 115
    artifacts = []
    for profile in ['ios','android']:
        path = ROOT/f'build/windows-artifacts/LocalViewer-cmp-stage0-profile-{profile}.apk'
        artifacts.append({'profile':profile,'path':str(path),'bytes':path.stat().st_size,
                          'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
    gate = subprocess.run([sys.executable,'scripts/verify-contract.py'],cwd=ROOT,capture_output=True,text=True)
    assert gate.returncode == 0, gate.stderr
    no_site = subprocess.run([sys.executable,'-S','scripts/verify-contract.py'],cwd=ROOT,capture_output=True,text=True)
    assert no_site.returncode == 0, no_site.stderr
    native = json.loads((ROOT/'build/windows-artifacts/native-syntax-results.json').read_text(encoding='utf-8'))
    assert all(row['exit_code'] == 0 for row in native.values())
    logs = {}
    for source,destination in [
        ('build-android-ios-final.log','stage0-build-android-ios-final.txt'),
        ('build-android-default-final.log','stage0-build-android-default-final.txt'),
        ('dependencies-final.log','stage0-resolved-dependencies.txt'),
    ]:
        body = read_log(source)
        assert 'BUILD SUCCESSFUL' in body and 'FAILED' not in body
        (ROOT/'docs'/destination).write_text(body,encoding='utf-8',newline='\n')
        logs[destination] = body
    lines = [
        'LocalViewer CMP Stage 0 - Windows verification',
        'Recorded: '+datetime.now().astimezone().isoformat(),
        'Repository: E:/GPT/LocalViewer-cmp-pilot; branch pilot/stage0',
        'Kotlin/compiler 2.4.20; CMP 1.11.0; JB M3 1.9.0; AGP 9.3.1;',
        'Gradle 9.5.0; JVM toolchain 21 / bytecode 17; Android 36 / min 31; iOS 16.0.',
        '',
        'JAVA / GRADLE',
        'Initial :shared:tasks --all: BUILD SUCCESSFUL in 2m 9s, launcher JDK 25.0.4.',
        'Foojay 1.0.0 automatically provisioned Eclipse Adoptium JDK 21.0.13.1.',
        'All final commands use the downloaded JDK 21, matching Codemagic java:21.',
        read_log('build-versions-final.log'),
        'FINAL COMMANDS',
        'JAVA_HOME=C:/Users/33034/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2',
        './gradlew.bat :shared:compileCommonMainKotlinMetadata :shared:testAndroidHostTest :androidPreview:assembleDebug -PcapabilityProfile=ios --console=plain',
        'BUILD SUCCESSFUL in 7s (incremental), 54 actionable tasks.',
        './gradlew.bat :androidPreview:assembleDebug -PcapabilityProfile=android --console=plain',
        'BUILD SUCCESSFUL in 2s (incremental), 48 actionable tasks.',
        'Full outputs: stage0-build-android-ios-final.txt and stage0-build-android-default-final.txt.',
        'These are incremental Windows timings, not cold/warm Native link timing or a 15-minute claim.',
        '',
        'HOST UNIT TEST XML RESULTS',
        json.dumps(tests,indent=2),
        'TOTAL: 115 tests, 0 failures, 0 errors, 0 skipped.',
        'Includes all 69 five-stop fixtures, role/mapping/AMOLED/default/menu tests,',
        '17 tab/default tests, original 10 reader tests, 8 frame/format/wording tests.',
        '',
        'REAL APK ARTIFACTS',
        json.dumps(artifacts,indent=2),
        'ios BuildConfig.CAPABILITY_PROFILE was checked as "ios" before copying.',
        'Final default output is Android profile: androidPreview/build/outputs/apk/debug/androidPreview-debug.apk',
        'Both APKs are independent debug previews. Neither was installed or launched.',
        '',
        'DEPENDENCY RESOLUTION',
        './gradlew.bat :shared:dependencies --configuration iosArm64CompileKlibraries :androidPreview:dependencies --configuration debugRuntimeClasspath',
        'BUILD SUCCESSFUL in 1s, 2 tasks, no FAILED coordinates.',
        'Full graphs: stage0-resolved-dependencies.txt.',
        'JB M3 1.9.0 resolves Android M3 1.4.0. The original app uses a newer Android M3.',
        'CommonMain metadata compilation also passed; no Apple binary was compiled.',
        '',
        'STATIC CONTRACT',
        'python scripts/verify-contract.py',
        gate.stdout,
        'python -S scripts/verify-contract.py',
        no_site.stdout,
        'SHELL / SWIFT 5 SYNTAX',
        json.dumps(native,ensure_ascii=True,indent=2),
        'Swift stdout was empty with exit 0: zero Swift diagnostics.',
        'WSL itself prints its existing localhost/NAT proxy warning before the compiler;',
        'that environment warning is separate from Swift diagnostics.',
        'The frontend parse does not type-check against an Apple SDK or LVShared header.',
        '',
        'EXPECTED KOTLIN COMPATIBILITY WARNINGS',
        'M3 1.9.0 internal MotionScheme access is confined to EhTheme.kt.',
        'INVISIBLE_REFERENCE is not a stable public API and remains a first Native-link gate.',
        'CMP 1.11.0 BackHandler is deprecated in favor of NavigationEventHandler.',
        '',
        'FIRST FAILURES AND FIXES',
        'M3 internal motion API: added an isolated adapter while preserving exact artifact pins.',
        'ColorScheme tests: replaced reference equality with full role output comparison.',
        'Shared back handler: added its required ExperimentalComposeUiApi opt-in.',
        'Extra metadata compilation found original JVM Locale/String.format: replaced by',
        'portable speed formatting, added a regression test, tightened JVM-reference gate.',
        'All final host tests and common metadata compilation now pass.',
        '',
        'ISOLATION / NOT EXECUTED',
        'No remote created, no push, no ADB commands. Upstream checkouts remained read-only.',
        'No Native Release framework link, Xcode build or IPA verification executed on Windows.',
        'No iPhone/simulator execution, signing, gesture ruler calibration, screenshots,',
        'pixel equivalence or Native cold/warm timing is claimed.',
        'First cloud focus: generated ObjC selectors and Swift protocol type checking,',
        'internal motion API link, system framework dependencies, real arm64 / IOS / minos 16.0,',
        'icon/privacy/ZIP permissions, unsigned payload audit and per-stage timing JSON.',
        'See stage0-acceptance.md for remaining cloud/device checks.',
    ]
    (ROOT/'docs/stage0-windows-verification.txt').write_text('\n'.join(lines)+'\n',encoding='utf-8',newline='\n')
    (ROOT/'docs/stage0-apk-artifacts.json').write_text(json.dumps(artifacts,indent=2)+'\n',encoding='utf-8')
    print('Saved actual verification record: 115 host tests, both profile APKs, syntax and dependency logs.')
    for row in artifacts:
        print(row['profile'],row['bytes'],row['sha256'])


if __name__ == '__main__':
    main()
