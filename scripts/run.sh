#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f ".env" ]]; then
  echo "Missing .env file."
  echo "Create it from .env.example:"
  echo "  cp .env.example .env"
  exit 1
fi

set -a
source ".env"
set +a

# Prefer Java 17 for this project.
if [[ -d "/usr/lib/jvm/java-17-openjdk-amd64" ]]; then
  export JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

run_mvn_clean_env() {
  # Run Maven with a minimal, clean environment to avoid Snap-injected variables
  # (which can cause the JVM to load incompatible libs from /snap/...).
  env -i \
    HOME="${HOME}" \
    USER="${USER:-}" \
    LOGNAME="${LOGNAME:-}" \
    PATH="${JAVA_HOME}/bin:/usr/bin:/bin" \
    JAVA_HOME="${JAVA_HOME}" \
    LANG="${LANG:-C.UTF-8}" \
    LC_ALL="${LC_ALL:-C.UTF-8}" \
    DISPLAY="${DISPLAY:-}" \
    XAUTHORITY="${XAUTHORITY:-${HOME}/.Xauthority}" \
    JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true -Djava.net.preferIPv6Addresses=false" \
    HOTELNOVA_DB_URL="${HOTELNOVA_DB_URL:-}" \
    HOTELNOVA_DB_USER="${HOTELNOVA_DB_USER:-}" \
    HOTELNOVA_DB_PASSWORD="${HOTELNOVA_DB_PASSWORD:-}" \
    mvn "$@"
}

echo "Running tests..."
run_mvn_clean_env -q test

echo "Starting HotelNova (Swing UI)..."
run_mvn_clean_env -q exec:java -Dexec.mainClass=com.hotelnova.Main
