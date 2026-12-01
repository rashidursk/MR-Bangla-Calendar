#!/usr/bin/env bash
# Run from the GitHub repository. Never commit or share the private key.
set -euo pipefail
umask 077
for cmd in gh git keytool openssl base64; do command -v "$cmd" >/dev/null || { echo "Missing $cmd"; exit 1; }; done
git rev-parse --is-inside-work-tree >/dev/null
gh auth status >/dev/null
secrets=$(gh secret list --json name --jq '.[].name')
key_exists=0; pass_exists=0
if grep -Fxq MR_CALENDAR_KEYSTORE <<< "$secrets"; then key_exists=1; fi
if grep -Fxq MR_CALENDAR_SIGNING_PASSWORD <<< "$secrets"; then pass_exists=1; fi
dir="$HOME/.mr-bangla-calendar-signing"
key="$dir/mr-calendar.p12"
pass="$dir/password.txt"
if [[ $key_exists == 1 && $pass_exists == 1 ]]; then
  echo 'Permanent signing secrets already exist. No changes made.'
  echo "Keep your original key and password backup safe: $dir"
  exit 0
fi
mkdir -p "$dir"; chmod 700 "$dir"
if [[ ! -f "$key" && ! -f "$pass" ]]; then
  if [[ $key_exists == 1 || $pass_exists == 1 ]]; then
    echo 'Partial remote setup, local key missing. Recover original key/password; do not generate a new key.' >&2; exit 1
  fi
  openssl rand -hex 24 > "$pass"
  export MR_CALENDAR_SIGNING_PASSWORD="$(cat "$pass")"
  keytool -genkeypair -keystore "$key" -storetype PKCS12 -alias mr-calendar -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=MR Bangla Calendar' -storepass:env MR_CALENDAR_SIGNING_PASSWORD -keypass:env MR_CALENDAR_SIGNING_PASSWORD
elif [[ ! -f "$key" || ! -f "$pass" ]]; then
  echo 'Incomplete local key backup. Recover the missing file; do not regenerate.' >&2; exit 1
fi
export MR_CALENDAR_SIGNING_PASSWORD="$(cat "$pass")"
keytool -list -keystore "$key" -storetype PKCS12 -alias mr-calendar -storepass:env MR_CALENDAR_SIGNING_PASSWORD >/dev/null
# Upload only missing secrets; never silently rotate the existing key.
if [[ $key_exists == 0 ]]; then base64 -w0 "$key" | gh secret set MR_CALENDAR_KEYSTORE; fi
if [[ $pass_exists == 0 ]]; then printf '%s' "$MR_CALENDAR_SIGNING_PASSWORD" | gh secret set MR_CALENDAR_SIGNING_PASSWORD; fi
unset MR_CALENDAR_SIGNING_PASSWORD
echo "Signing setup complete. Securely back up BOTH files in $dir outside the repository."
