#!/bin/zsh
set -eu
cd "${0:A:h}"
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
exec ./gradlew :app:run "$@"
