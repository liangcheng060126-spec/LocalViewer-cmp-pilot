#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
[[ "$(uname -s)" == Darwin ]] || { echo 'Device build requires macOS.' >&2; exit 1; }
ARTIFACTS="$ROOT/build/ios-artifacts"
mkdir -p "$ARTIFACTS" "$ROOT/build/logs"
export TIMINGS_FILE="$ARTIFACTS/timings.json"
export BUILD_STARTED="$(date +%s)"
python3 - <<'PY'
import json, os, platform, subprocess
data = {'schema': 1, 'commit': subprocess.check_output(['git','rev-parse','HEAD'],text=True).strip(),
        'architecture': platform.machine(), 'started_unix': int(os.environ['BUILD_STARTED']), 'steps': []}
with open(os.environ['TIMINGS_FILE'], 'w') as f: json.dump(data, f, indent=2)
PY
finish() {
  local code=$?
  export BUILD_EXIT_CODE="$code"
  python3 - <<'PY'
import json, os, time
p=os.environ['TIMINGS_FILE']
with open(p) as f: data=json.load(f)
data['total_seconds']=int(time.time())-int(os.environ['BUILD_STARTED'])
data['exit_code']=int(os.environ['BUILD_EXIT_CODE'])
with open(p,'w') as f: json.dump(data,f,indent=2); f.write('\n')
PY
  exit "$code"
}
trap finish EXIT
run_step() {
  local label="$1"
  shift
  local start end result
  start="$(date +%s)"
  set +e
  # The subshell restores errexit inside shell functions as well as external commands.
  (set -e; "$@") 2>&1 | tee "$ROOT/build/logs/$label.log"
  result=${PIPESTATUS[0]}
  set -e
  end="$(date +%s)"
  python3 - "$label" "$start" "$end" "$result" <<'PY'
import json, os, sys
p=os.environ['TIMINGS_FILE']
with open(p) as f: data=json.load(f)
data['steps'].append({'name':sys.argv[1], 'seconds':int(sys.argv[3])-int(sys.argv[2]), 'exit_code':int(sys.argv[4])})
with open(p,'w') as f: json.dump(data,f,indent=2)
PY
  return "$result"
}
toolchain() {
  local xcode_ver java_ver
  xcode_ver="$(xcodebuild -version)"
  printf '%s\n' "$xcode_ver"
  xcrun --sdk iphoneos --show-sdk-version
  java_ver="$(java -version 2>&1)"
  printf '%s\n' "$java_ver"
  ./gradlew --version
  git rev-parse HEAD
  uname -m
  grep -Eq '^Xcode 26\.4([.]|$)' <<< "$xcode_ver"
  grep -Eq 'version "21[.]' <<< "$java_ver"
  [[ "$(uname -m)" == arm64 ]]
  echo 'Kotlin/Compose compiler 2.4.20; CMP 1.11.0; Material3 1.9.0; Gradle 9.5.0; AGP 9.3.1'
}
framework_check() {
  local framework="$ROOT/shared/build/bin/iosArm64/releaseFramework/LVShared.framework"
  local file_desc
  test -s "$framework/LVShared"
  test -s "$framework/Headers/LVShared.h"
  test -s "$framework/Modules/module.modulemap"
  grep -q 'makeRootHost' "$framework/Headers/LVShared.h"
  grep -q 'setForegroundActive' "$framework/Headers/LVShared.h"
  file_desc="$(file "$framework/LVShared")"
  grep -q 'ar archive' <<< "$file_desc"
}
package_ipa() {
  local app="$ROOT/build/DerivedData/Build/Products/Release-iphoneos/LVPilot.app"
  test -d "$app"
  local staging
  staging="$(mktemp -d "$ROOT/build/ipa-stage.XXXXXX")"
  mkdir -p "$staging/Payload"
  ditto "$app" "$staging/Payload/LVPilot.app"
  (cd "$staging" && zip -qry "$staging/LVPilot.ipa" Payload)
  mv "$staging/LVPilot.ipa" "$ARTIFACTS/LVPilot-0.1.0-1-ios-arm64-unsigned.ipa"
  # Keep the staging directory inside ignored build/ for inspection on failure.
}
hash_artifact() {
  (cd "$ARTIFACTS" && shasum -a 256 LVPilot-0.1.0-1-ios-arm64-unsigned.ipa > SHA256SUMS.txt && shasum -a 256 -c SHA256SUMS.txt)
}
run_step toolchain toolchain
run_step contract python3 scripts/verify-contract.py
# The single framework build entry. project.yml has no second Gradle build phase.
run_step kotlin-framework ./gradlew :shared:linkReleaseFrameworkIosArm64 --build-cache --stacktrace
run_step inspect-framework framework_check
run_step xcodegen-install bash scripts/install-xcodegen.sh
run_step xcodegen .tools/xcodegen-2.44.1/xcodegen generate --spec iosApp/project.yml
run_step xcodebuild xcodebuild -project iosApp/LVPilot.xcodeproj -scheme LVPilot \
  -configuration Release -sdk iphoneos -destination 'generic/platform=iOS' \
  -derivedDataPath build/DerivedData ARCHS=arm64 ONLY_ACTIVE_ARCH=NO \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" build
run_step package package_ipa
run_step verify python3 scripts/verify-ipa.py "$ARTIFACTS/LVPilot-0.1.0-1-ios-arm64-unsigned.ipa"
run_step sha256 hash_artifact
