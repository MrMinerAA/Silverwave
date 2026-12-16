#!/usr/bin/env bash
# Publish the exact dependency sources into a checkout-local Maven repository.
set -euo pipefail

root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
properties="$root/gradle.properties"
read_property() {
  sed -n "s/^$1=//p" "$2"
}
require_sha() {
  [[ "$1" =~ ^[0-9a-f]{40}$ ]] || {
    echo "Expected a full pinned commit SHA for $2." >&2
    exit 1
  }
}
owner=$(read_property innerTubeXOwner "$properties")
[[ "$owner" == MrMinerAA ]] || {
  echo "Source preparation requires the Silverwave-owned InnerTubeX fork." >&2
  exit 1
}
inner_revision=$(read_property innerTubeXVersion "$properties")
require_sha "$inner_revision" InnerTubeX

work="$root/.gradle/silverwave-dependencies"
mkdir -p "$work/maven"
maven_repo="$work/maven"
sources=$(mktemp -d "$work/sources.XXXXXX")
trap 'rm -rf -- "$sources"' EXIT

checkout_revision() {
  local repository=$1 revision=$2 directory=$3
  git init --quiet "$directory"
  git -C "$directory" fetch --no-tags --depth=1 "https://github.com/MrMinerAA/$repository.git" "$revision"
  git -C "$directory" -c advice.detachedHead=false checkout --quiet --detach FETCH_HEAD
  [[ "$(git -C "$directory" rev-parse HEAD)" == "$revision" ]]
}

verify_publication() {
  local group_path=$1 artifact=$2 revision=$3
  local path="$maven_repo/$group_path/$artifact/$revision/$artifact-$revision"
  if [[ ! -s "$path.pom" || ! -s "$path.module" ]]; then
    echo "Missing Maven POM or Gradle module metadata for $artifact:$revision" >&2
    exit 1
  fi
}

checkout_revision innertubex "$inner_revision" "$sources/innertubex"
quack_revision=$(read_property quackJSVersion "$sources/innertubex/gradle.properties")
require_sha "$quack_revision" QuackJS
checkout_revision quackjs "$quack_revision" "$sources/quackjs"

echo "Building QuackJS $quack_revision"
(
  cd "$sources/quackjs"
  ./gradlew jvmTest testAndroidHostTest publishToMavenLocal \
    "-PVERSION_NAME=$quack_revision" "-Dmaven.repo.local=$maven_repo" \
    --no-daemon --no-configuration-cache --max-workers=2
)
verify_publication com/github/MrMinerAA/quackjs quackjs "$quack_revision"

echo "Building InnerTubeX $inner_revision"
(
  cd "$sources/innertubex"
  ./gradlew apiCheck publishToMavenLocal \
    -PGROUP=com.github.MrMinerAA.innertubex -PPOM_ARTIFACT_ID=innertubex \
    "-PVERSION_NAME=$inner_revision" -PuseMavenLocalQuackJS \
    "-Dmaven.repo.local=$maven_repo" --no-daemon --no-configuration-cache --max-workers=2
)
verify_publication com/github/MrMinerAA/innertubex innertubex "$inner_revision"
echo "Published pinned dependencies to $maven_repo"
