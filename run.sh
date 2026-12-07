#!/usr/bin/env bash
# ==============================================================================
# CodeGuard - Desktop Application Launcher
# ==============================================================================

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

# Ensure classes and dependencies exist
if [ ! -d "target/classes" ] || [ ! -d "target/dependency" ]; then
    echo "First-time setup: compiling and copying dependencies..."
    mvn compile dependency:copy-dependencies -DskipTests -q
fi

# Locate Java binary (checks JAVA_HOME, Homebrew openjdk, or system java)
JAVA_BIN="java"
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_BIN="$JAVA_HOME/bin/java"
elif [ -x "/opt/homebrew/opt/openjdk/bin/java" ]; then
    JAVA_BIN="/opt/homebrew/opt/openjdk/bin/java"
fi

# Launch CodeGuard Swing Desktop Application
exec "$JAVA_BIN" -cp "target/classes:target/dependency/*" com.codeguard.Main "$@"
