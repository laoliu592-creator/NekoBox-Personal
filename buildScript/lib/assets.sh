#!/bin/bash

set -euo pipefail

DIR=app/src/main/assets/sing-box
rm -rf "$DIR"
mkdir -p "$DIR"
cd "$DIR"

get_latest_release() {
  local repository="$1"
  local tag
  tag="$(curl --retry 3 --retry-all-errors --retry-delay 2 -fLsS "https://api.github.com/repos/${repository}/releases/latest" | jq -er '.tag_name')"
  if [[ -z "$tag" || "$tag" == "null" ]]; then
    echo "Unable to resolve latest release tag for ${repository}" >&2
    return 1
  fi
  printf '%s' "$tag"
}

VERSION_GEOIP="$(get_latest_release "SagerNet/sing-geoip")"
echo "VERSION_GEOIP=${VERSION_GEOIP}"
printf '%s' "$VERSION_GEOIP" > geoip.version.txt
curl --retry 3 --retry-all-errors --retry-delay 2 -fLsS -o geoip.db "https://github.com/SagerNet/sing-geoip/releases/download/${VERSION_GEOIP}/geoip.db"
xz -9 geoip.db

VERSION_GEOSITE="$(get_latest_release "SagerNet/sing-geosite")"
echo "VERSION_GEOSITE=${VERSION_GEOSITE}"
printf '%s' "$VERSION_GEOSITE" > geosite.version.txt
curl --retry 3 --retry-all-errors --retry-delay 2 -fLsS -o geosite.db "https://github.com/SagerNet/sing-geosite/releases/download/${VERSION_GEOSITE}/geosite.db"
xz -9 geosite.db
