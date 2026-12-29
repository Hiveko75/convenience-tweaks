#!/bin/bash
# Runs ./gradlew for one Minecraft version: mc-gradle.sh <minecraft version> <gradle arguments...>
# Minecraft 26.4 needs a newer Loom than the other versions (26.4's LWJGL version "3.4.3-mojang-2.15.0" breaks
# older Loom; fixed in Loom 1.19.7), and that Loom needs Gradle 9.8. For 26.4 the Gradle wrapper is switched to
# gradle_version_mc26_4 and Loom to loom_version_mc26_4 (both in gradle.properties) for this one run, then the
# wrapper file is put back. Run from the folder that has gradlew and gradle.properties.
set -euo pipefail
mc="$1"; shift
prop() { grep "^$1=" gradle.properties | cut -d= -f2; }
if [[ "$mc" == "26.4" ]]; then
  wrapper=gradle/wrapper/gradle-wrapper.properties
  gradle_version=$(prop gradle_version_mc26_4)
  loom_version=$(prop loom_version_mc26_4)
  backup=$(mktemp "$wrapper.XXXXXX")
  cp -p "$wrapper" "$backup"
  trap 'mv -f "$backup" "$wrapper"' EXIT
  # Read from the backup so both BSD and GNU sed can write to stdout.
  sed "s/gradle-[0-9.]*-bin\.zip/gradle-$gradle_version-bin.zip/" "$backup" > "$wrapper"
  grep -Fq "gradle-$gradle_version-bin.zip" "$wrapper" || { echo "Gradle wrapper version not set" >&2; exit 1; }
  ./gradlew "$@" -Ploom_version="$loom_version"
else
  ./gradlew "$@"
fi
