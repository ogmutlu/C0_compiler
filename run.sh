#!/usr/bin/env sh
BUILD_DIR="$(dirname "$0")/build"
if [ -z "$JAVA_HOME" ] && [ -f "$BUILD_DIR/java-home" ]; then
    JAVA_HOME="$(cat "$BUILD_DIR/java-home")"
    [ -x "$JAVA_HOME/bin/java" ] && export JAVA_HOME || unset JAVA_HOME
fi
"$BUILD_DIR/install/compiler/bin/compiler" "$@"
