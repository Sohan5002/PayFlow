#!/usr/bin/env bash
# Creates infrastructure/docker/.env from .env.example, filling every empty *_PASSWORD with a random value.
# Refuses to overwrite an existing .env.
set -euo pipefail

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
docker_dir="$script_dir/../infrastructure/docker"
example="$docker_dir/.env.example"
target="$docker_dir/.env"

if ! command -v openssl >/dev/null 2>&1; then
  echo "openssl is required to generate passwords." >&2
  exit 1
fi
if [[ -f "$target" ]]; then
  echo "$target already exists; not overwriting it." >&2
  exit 1
fi

umask 077
while IFS= read -r line || [[ -n "$line" ]]; do
  if [[ "$line" =~ ^([A-Z0-9_]+_PASSWORD)=$ ]]; then
    printf '%s=%s\n' "${BASH_REMATCH[1]}" "$(openssl rand -hex 24)"
  else
    printf '%s\n' "$line"
  fi
done < "$example" > "$target"

echo "Created $target"
