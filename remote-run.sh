
#!/usr/bin/env bash
set -Eeuo pipefail

# ============================================================
# Arguments
# ============================================================

if [[ $# -ne 2 ]]; then
    echo "Usage: $0 <user@host> <remote_dir>"
    echo ""
    echo "Example:"
    echo "  $0 bskjon@192.168.2.250 /docker/streamit"
    exit 1
fi

REMOTE="$1"
REMOTE_DIR="${2%/}"

REMOTE_JAR="$REMOTE_DIR/app.jar"
REMOTE_OVERRIDE="$REMOTE_DIR/docker-compose.dev.yaml"

COMPOSE_SERVICE="streamit"

# ============================================================
# Local configuration
# ============================================================

export JAVA_HOME="$HOME/.gradle/jdks/eclipse_adoptium-21-amd64-linux.2"
export PATH="$JAVA_HOME/bin:$PATH"

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOCAL_JAR="$ROOT_DIR/build/libs/app.jar"

LOG_PID=""

# ============================================================
# Cleanup
# ============================================================

cleanup() {
    echo ""
    echo ">>> Avbryter..."

    if [[ -n "$LOG_PID" ]]; then
        kill "$LOG_PID" 2>/dev/null || true
        wait "$LOG_PID" 2>/dev/null || true
    fi

    echo ">>> Remote container fortsetter å kjøre."
    echo ">>> Compose override beholdes."

    exit 0
}

trap cleanup SIGINT SIGTERM

# ============================================================
# Build
# ============================================================

build() {
    echo ""
    echo ">>> Bygger Spring Boot..."

    cd "$ROOT_DIR"

    if ! ./gradlew bootJar -x test; then
        echo ">>> Bygg feilet!"
        return 1
    fi

    if [[ ! -f "$LOCAL_JAR" ]]; then
        echo ">>> Fant ikke JAR: $LOCAL_JAR"
        return 1
    fi

    echo ">>> Build OK."
}

# ============================================================
# Deploy
# ============================================================

deploy() {
    echo ""
    echo ">>> Overfører JAR..."

    scp "$LOCAL_JAR" "$REMOTE:$REMOTE_JAR"

    echo ">>> Oppretter Compose override..."

    ssh "$REMOTE" "cat > '$REMOTE_OVERRIDE' <<'EOF'
services:
  streamit:
    volumes:
      - ./app.jar:/app.jar:ro
EOF"

    echo ">>> Restarter streamit..."

    ssh "$REMOTE" "
        set -e
        cd '$REMOTE_DIR'

        docker compose \
            -f docker-compose.yml \
            -f docker-compose.dev.yaml \
            up -d \
            --no-deps \
            --force-recreate \
            $COMPOSE_SERVICE
    "

    echo ">>> Deploy fullført!"
}

# ============================================================
# Initial deployment
# ============================================================

echo ""
echo "============================================================"
echo " Streamit remote development"
echo "============================================================"
echo ""

echo ">>> Remote: $REMOTE"
echo ">>> Directory: $REMOTE_DIR"
echo ">>> Service: $COMPOSE_SERVICE"

build
deploy

# ============================================================
# Log streaming
# ============================================================

echo ""
echo ">>> Starter loggstrøm..."

ssh "$REMOTE" "
    cd '$REMOTE_DIR'
    docker compose \
        -f docker-compose.yml \
        -f docker-compose.dev.yaml \
        logs -f --tail=100 $COMPOSE_SERVICE
" &
LOG_PID=$!

# ============================================================
# File watcher
# ============================================================

WATCH_PATHS=()

for path in \
    src \
    build.gradle.kts \
    settings.gradle.kts \
    gradle.properties \
    gradle
do
    if [[ -e "$ROOT_DIR/$path" ]]; then
        WATCH_PATHS+=("$ROOT_DIR/$path")
    fi
done

if [[ ${#WATCH_PATHS[@]} -eq 0 ]]; then
    echo ">>> Ingen paths å overvåke!"
    exit 1
fi

echo ""
echo ">>> Overvåker:"
printf '    %s\n' "${WATCH_PATHS[@]}"
echo ""
echo ">>> Trykk Ctrl+C for å avslutte."
echo ""

# ============================================================
# Watch loop
# ============================================================

while true; do

    inotifywait -q -r \
        -e close_write,create,delete,move \
        "${WATCH_PATHS[@]}" >/dev/null

    # Debounce filesystem events
    sleep 1

    while inotifywait -q -t 1 -r \
        -e close_write,create,delete,move \
        "${WATCH_PATHS[@]}" >/dev/null 2>&1
    do
        :
    done

    echo ""
    echo ">>> Endring oppdaget!"

    if build; then
        if deploy; then
            echo ""
            echo ">>> Remote redeploy fullført."
        else
            echo ">>> Deploy feilet!"
        fi
    else
        echo ">>> Bygg feilet! Beholder forrige deploy."
    fi

done
