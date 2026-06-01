#!/bin/sh
set -e
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
GRADLE_HOME=${GRADLE_HOME:-$HOME/.gradle}
GRADLE_USER_HOME=${GRADLE_USER_HOME:-$HOME/.gradle}
if [ ! -f "$GRADLE_USER_HOME/wrapper/dists/gradle-8.1.2-bin/*/gradle-8.1.2/bin/gradle" ]; then
    mkdir -p "$GRADLE_USER_HOME/wrapper/dists"
    cd "$GRADLE_USER_HOME/wrapper/dists"
    curl -sL -o gradle-8.1.2-bin.zip https://services.gradle.org/distributions/gradle-8.1.2-bin.zip
    unzip -q gradle-8.1.2-bin.zip
    rm gradle-8.1.2-bin.zip
fi
GRADLE_BIN=$(find $GRADLE_USER_HOME/wrapper/dists/gradle-8.1.2-bin -name gradle -type f | head -1)
exec "$GRADLE_BIN" "$@"
