#!/usr/bin/env bash
# Verantwortlich: <Name>
#
# Setzt die Demo auf macOS/Linux auf einen frischen Stand zurueck: loescht Prozessinstanzen (Engine),
# Fachdaten (MySQL-Volume) und die von Camel erzeugten Dateien im Ordner daten/.
# Vorher den Beschwerde-Service mit Ctrl+C beenden. Danach: demo-start.command bzw. ./demo-start.sh

cd "$(dirname "$0")"
docker compose down -v
rm -rf daten
echo "Zurueckgesetzt. Neu starten mit demo-start.command bzw. ./demo-start.sh"
