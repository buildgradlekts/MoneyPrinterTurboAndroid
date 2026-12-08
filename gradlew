#!/bin/sh

APP_HOME="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
DEFAULT_JVM_OPTS="-Dfile.encoding=UTF-8"

if [ -n "$JAVA_HOME" ]; then
  JAVACMD="$JAVA_HOME/bin/java"
else
  JAVACMD="java"
fi

exec "$JAVACMD" $DEFAULT_JVM_OPTS -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
