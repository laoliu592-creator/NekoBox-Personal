#!/bin/bash

set -euo pipefail

DIR=app/src/main/assets/sing-box
rm -rf "$DIR"
mkdir -p "$DIR"
cd "$DIR"

get_latest_release() {
  local repository="$1"
  local tag=""
  tag="$(curl --retry 3 --retry-all-errors --retry-delay 2 -fLsS "https://api.github.com/repos/${repository}/releases/latest" 2>/dev/null | jq -er '.tag_name' 2>/dev/null || true)"

  # GitHub API may be rate-limited or return 403 in CI. Resolve the same
  # latest-release tag through GitHub's redirect endpoint as a fallback.
  if [[ -z "$tag" || "$tag" == "null" ]]; then
    local release_url
    release_url="$(curl --retry 3 --retry-all-errors --retry-delay 2 -fLsS -o /dev/null -w '%{url_effective}' "https://github.com/${repository}/releases/latest" 2>/dev/null || true)"
    tag="${release_url##*/}"
    if [[ "$tag" == "latest" || "$tag" == "$release_url" ]]; then
      tag=""
    fi
  fi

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
