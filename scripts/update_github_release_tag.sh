#!/usr/bin/env bash
# Keep GitHub's automatically generated Source code ZIP/tar.gz aligned with the
# source revision used by a manually dispatched release. This deliberately moves
# the existing lightweight tag after the release assets/notes have been updated.
set -euo pipefail

: "${GITHUB_REPOSITORY:?GITHUB_REPOSITORY is required}"
: "${GITHUB_SHA:?GITHUB_SHA is required}"
: "${RELEASE_TAG:?RELEASE_TAG is required}"
: "${GH_TOKEN:?GH_TOKEN is required}"

if [[ ! "$RELEASE_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "Invalid release tag: $RELEASE_TAG" >&2
  exit 1
fi
if [[ ! "$GITHUB_SHA" =~ ^[0-9a-f]{40}$ ]]; then
  echo "Invalid source commit SHA." >&2
  exit 1
fi

get_ref="repos/${GITHUB_REPOSITORY}/git/ref/tags/${RELEASE_TAG}"
update_ref="repos/${GITHUB_REPOSITORY}/git/refs/tags/${RELEASE_TAG}"
old_sha=$(gh api "$get_ref" --jq '.object.sha')
if [[ ! "$old_sha" =~ ^[0-9a-f]{40}$ ]]; then
  echo "GitHub returned an invalid current tag SHA." >&2
  exit 1
fi

if [[ "$old_sha" == "$GITHUB_SHA" ]]; then
  echo "$RELEASE_TAG already points at this build."
  exit 0
fi

gh api --method PATCH "$update_ref" -f "sha=${GITHUB_SHA}" -F force=true >/dev/null
echo "Moved $RELEASE_TAG from $old_sha to $GITHUB_SHA; GitHub's Source code (zip/tar.gz) now follows this build."
