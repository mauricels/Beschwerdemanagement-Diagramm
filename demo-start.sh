#!/usr/bin/env bash
# Verantwortlich: <Name>
#
# Startet die komplette Demo auf macOS/Linux: Infrastruktur (Docker) + Beschwerde-Service (Quarkus Dev-Modus).
# Aufruf: Doppelklick auf demo-start.command (Finder)  oder  ./demo-start.sh im Terminal
# Beenden: Ctrl+C in diesem Fenster, danach optional "docker compose down".

cd "$(dirname "$0")"

# 1. JDK 17 finden: JAVA_HOME, macOS-java_home, oder portable Installation unter ~/.jdks
ist_jdk17() { [ -x "$1/bin/java" ] && "$1/bin/java" -version 2>&1 | grep -q 'version "17'; }
if ! { [ -n "$JAVA_HOME" ] && ist_jdk17 "$JAVA_HOME"; }; then
    if [ -x /usr/libexec/java_home ] && /usr/libexec/java_home -v 17 >/dev/null 2>&1; then
        export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
    else
        for d in "$HOME"/.jdks/jdk-17*; do ist_jdk17 "$d" && export JAVA_HOME="$d" && break; done
    fi
fi
if ! { [ -n "$JAVA_HOME" ] && ist_jdk17 "$JAVA_HOME"; }; then
    echo "Kein JDK 17 gefunden. Mac: brew install --cask temurin@17"; exit 1
fi
echo "JDK: $JAVA_HOME"

# 2. Freien Port fuer die Engine waehlen (8080, sonst 8085)
port_belegt() { (echo > "/dev/tcp/127.0.0.1/$1") >/dev/null 2>&1; }
ENGINE_PORT=8080
if docker compose ps --services --filter "status=running" 2>/dev/null | grep -q cibseven; then
    ENGINE_PORT="$(docker compose port cibseven 8080 | awk -F: '{print $NF}')"
elif port_belegt 8080; then
    ENGINE_PORT=8085
fi
export ENGINE_PORT
export ENGINE_REST_URL="http://localhost:$ENGINE_PORT/engine-rest"
echo "Engine-Port: $ENGINE_PORT"

# 3. Infrastruktur starten und warten, bis alle 7 Prozessmodelle deployt sind
if ! docker compose up -d; then
    echo "docker compose ist fehlgeschlagen. Laeuft Docker Desktop?"; exit 1
fi
echo "Warte auf CIB seven ..."
for i in $(seq 1 90); do
    anzahl="$(curl -s "$ENGINE_REST_URL/process-definition/count" | grep -o '[0-9]\+' | head -1)"
    [ "${anzahl:-0}" -ge 7 ] && break
    sleep 2
done
echo "Engine bereit (${anzahl:-0} Prozessmodelle). Warte auf MySQL ..."
for i in $(seq 1 60); do
    docker compose exec -T mysql mysqladmin -uroot -pabcd1234 ping 2>/dev/null | grep -q alive && break
    sleep 2
done

echo
echo "Cockpit:   http://localhost:$ENGINE_PORT/camunda/app/cockpit   (demo/demo)"
echo "Tasklist:  http://localhost:$ENGINE_PORT/camunda/app/tasklist  (demo/demo)"
echo "ActiveMQ:  http://localhost:8161/admin/queues.jsp             (admin/admin)"
echo "Service:   http://localhost:8088/beschwerden"
[ "$ENGINE_PORT" != "8080" ] && echo "Postman: Collection-Variable 'engine' auf http://localhost:$ENGINE_PORT/engine-rest setzen!"
echo

# 4. Beschwerde-Service im Vordergrund starten (Ctrl+C beendet ihn)
cd beschwerde-service
chmod +x mvnw 2>/dev/null
exec ./mvnw quarkus:dev
