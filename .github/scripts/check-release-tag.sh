#!/usr/bin/env bash
# Fails unless the release tag is "v" + VERSION_NAME from gradle.properties and points at a
# commit on main. Published Maven Central versions can't be replaced, so a mistake must stop here.
# Usage: check-release-tag.sh <tag> <commit sha>
set -euo pipefail

tag="$1"
sha="$2"
# Read the version from the tagged commit, not the working tree, so the check holds wherever it runs.
version="$(git show "$sha:gradle.properties" | grep -E '^VERSION_NAME=' | cut -d= -f2)"

if [ "$tag" != "v$version" ]; then
  echo "::error::Tag $tag does not match VERSION_NAME=$version (expected v$version)."
  exit 1
fi

git fetch --quiet origin main
if ! git merge-base --is-ancestor "$sha" origin/main; then
  echo "::error::Tag $tag points at $sha, which is not on main. Release from main only."
  exit 1
fi

echo "Releasing $version from $sha."
