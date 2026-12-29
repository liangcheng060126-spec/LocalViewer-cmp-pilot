#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION=2.44.1
SHA256=a2e905fb68446e9bb4008cdfe2e13e3f176d0cbcca828b71770f8e53fca91b73
TOOLS="$ROOT/.tools/xcodegen-$VERSION"
mkdir -p "$TOOLS"
ARCHIVE="$TOOLS/xcodegen.zip"
if [[ ! -f "$ARCHIVE" ]] || ! printf '%s  %s\n' "$SHA256" "$ARCHIVE" | shasum -a 256 -c - >/dev/null 2>&1; then
  curl --fail --location --retry 3 --connect-timeout 30 \
    "https://github.com/yonaskolb/XcodeGen/releases/download/$VERSION/xcodegen.zip" -o "$ARCHIVE.part"
  printf '%s  %s\n' "$SHA256" "$ARCHIVE.part" | shasum -a 256 -c -
  mv "$ARCHIVE.part" "$ARCHIVE"
fi
printf '%s  %s\n' "$SHA256" "$ARCHIVE" | shasum -a 256 -c -
unzip -oq "$ARCHIVE" -d "$TOOLS/unpacked"
BIN="$(find "$TOOLS/unpacked" -type f -name xcodegen -print)"
[[ -n "$BIN" && "$BIN" != *$'\n'* ]] || { echo 'Expected one XcodeGen executable' >&2; exit 1; }
chmod +x "$BIN"
"$BIN" --version | grep -Eq '(^|[^0-9])2\.44\.1([^0-9]|$)'
# A fixed relative path is used by the build script; the archive is verified on every run.
cp "$BIN" "$TOOLS/xcodegen"
chmod +x "$TOOLS/xcodegen"
