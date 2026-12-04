#!/bin/bash
# Build locally with the established key, upload a draft, verify it, then publish.
set -euo pipefail
cd "$(dirname "$0")/.."
notes=${1:?Usage: tools/release-personal.sh notes.md}
test -f "$notes"
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
export ANDROID_HOME=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
: "${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK}"
repo=ziyu59151/xnotes-personal
[ "$(gh repo view "$repo" --json visibility --jq .visibility)" = PUBLIC ] || { echo 'Download repository must be public; no visibility changes were made.' >&2; exit 1; }
[ -z "$(git status --porcelain)" ] || { echo 'Commit reviewed changes before publishing.' >&2; exit 1; }
./gradlew assembleDebug testDebugUnitTest --console=plain
apk=app/build/outputs/apk/debug/app-debug.apk
buildtools="$ANDROID_HOME/build-tools/36.0.0"
badging=$("$buildtools/aapt" dump badging "$apk")
package=$(echo "$badging" | sed -n "s/^package: name='\([^']*\)'.*/\1/p")
version=$(echo "$badging" | sed -n "s/^package:.*versionName='\([^']*\)'.*/\1/p")
code=$(echo "$badging" | sed -n "s/^package:.*versionCode='\([^']*\)'.*/\1/p")
[ "$package" = com.xnotes.debug ]
[[ "$code" =~ ^[1-9][0-9]*$ ]]
cert=$("$buildtools/apksigner" verify --print-certs "$apk" | sed -n 's/^Signer #1 certificate SHA-256 digest: //p')
[ "$cert" = "$(cat tools/personal-signing.sha256)" ] || { echo 'Signing certificate changed; refusing release.' >&2; exit 1; }
tag="personal-$code"
if gh release view "$tag" --repo "$repo" >/dev/null 2>&1; then
    echo 'This release already exists. Inspect it before retrying; nothing was overwritten.' >&2
    exit 1
fi
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
asset="xnotes-personal-$code.apk"
cp "$apk" "$out/$asset"
cp "$apk" "$out/xnotes-personal.apk"
cp "$notes" "$out/notes.md"
printf '\nSource commit: `%s`\nPackage: `com.xnotes.debug` · versionCode: `%s`\n' "$(git rev-parse HEAD)" "$code" >> "$out/notes.md"
gh release create "$tag" "$out/$asset" "$out/xnotes-personal.apk" --repo "$repo" --target "$(git rev-parse HEAD)" --draft --title "Xnotes $version" --notes-file "$out/notes.md"
local_digest=$(shasum -a 256 "$out/$asset" | awk '{print $1}')
release_id=$(gh api "repos/$repo/releases" --jq ".[] | select(.tag_name == \"$tag\") | .id")
remote_digest=$(gh api "repos/$repo/releases/$release_id" --jq ".assets[] | select(.name == \"$asset\") | .digest")
[ "$remote_digest" = "sha256:$local_digest" ] || { echo 'Uploaded digest mismatch or unavailable. Draft retained.' >&2; exit 1; }
alias_digest=$(gh api "repos/$repo/releases/$release_id" --jq '.assets[] | select(.name == "xnotes-personal.apk") | .digest')
[ "$alias_digest" = "sha256:$local_digest" ] || { echo 'Direct-download alias digest mismatch. Draft retained.' >&2; exit 1; }
gh api --method PATCH "repos/$repo/releases/$release_id" -F draft=false -f make_latest=true --jq .html_url
