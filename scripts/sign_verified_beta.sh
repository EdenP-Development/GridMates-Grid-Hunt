#!/usr/bin/env bash
# Trusted runner only. No archive upload, key persistence or publication.
set -euo pipefail
umask 077
[[ $# == 3 ]] || { echo "Usage: sign_verified_beta.sh unsigned.apk output.apk expected-version-code"; exit 2; }
input=$1
output=$2
version=$3
[[ "$version" =~ ^[0-9]+$ ]] && (( version > 10302 )) || { echo "Invalid or non-increasing beta version"; exit 1; }
[[ ! -e "$output" ]] || { echo "Refusing to overwrite existing artifact"; exit 1; }
tools="${ANDROID_HOME:?Android SDK required}/build-tools/35.0.0"
cert=004f83350ed36c019987db2168090b318857d0e00f921bebf6076c4830ccafe6
python3 scripts/check_soundtrack_apk.py "$input"
check_identity() {
    local badging line
    badging=$("$tools/aapt" dump badging "$1")
    line=$(printf '%s\n' "$badging" | sed -n '1p')
    [[ "$line" == *"name='com.playereden.gridmates.gridhunt.beta'"* ]]
    [[ "$line" == *"versionCode='$version'"* ]]
    [[ "$line" == *"versionName='0.3.0-gh02c-beta.$((version - 10000))'"* ]]
}
check_identity "$input"
if "$tools/apksigner" verify "$input" >/dev/null 2>&1; then
    echo "Expected unsigned APK"; exit 1
fi
[[ -n "${KEYSTORE_BASE64:-}" && -n "${KEYSTORE_PASSWORD:-}" ]] || { echo "Signing credentials unavailable"; exit 1; }
d=$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/gridhunt-sign.XXXXXXXX")
trap 'rm -rf "$d"' EXIT
printf '%s' "$KEYSTORE_BASE64" | base64 --decode > "$d/key.p12"
unset KEYSTORE_BASE64
actual=$(keytool -exportcert -storetype PKCS12 -keystore "$d/key.p12" -storepass:env KEYSTORE_PASSWORD -alias gridhunt-beta | sha256sum | awk '{print $1}')
[[ "$actual" == "$cert" ]] || { echo "Pinned certificate mismatch"; exit 1; }
"$tools/zipalign" -P 16 -f 4 "$input" "$d/aligned.apk"
"$tools/apksigner" sign --ks "$d/key.p12" --ks-type PKCS12 --ks-key-alias gridhunt-beta --ks-pass env:KEYSTORE_PASSWORD --key-pass env:KEYSTORE_PASSWORD --out "$d/signed.apk" "$d/aligned.apk"
unset KEYSTORE_PASSWORD
"$tools/apksigner" verify --print-certs "$d/signed.apk" > "$d/signer.txt"
[[ $(grep -c '^Signer #[0-9]* certificate SHA-256 digest:' "$d/signer.txt") == 1 ]]
[[ $(awk '/Signer #1 certificate SHA-256 digest:/ {print $NF}' "$d/signer.txt") == "$cert" ]]
"$tools/zipalign" -c -P 16 4 "$d/signed.apk"
check_identity "$d/signed.apk"
python3 scripts/check_soundtrack_apk.py "$d/signed.apk"
cp --no-clobber "$d/signed.apk" "$output"
sha256sum "$output"
echo "PASS: signed beta identity and soundtrack verified; not published."
