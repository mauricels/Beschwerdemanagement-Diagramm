# Generiert mit Claude (KI)
# Verantwortlich: <Name>
#
# Setzt die Demo auf einen frischen Stand zurueck: loescht Prozessinstanzen (Engine),
# Fachdaten (MySQL-Volume) und die von Camel erzeugten Dateien im Ordner daten/.
# Vorher den Beschwerde-Service mit Strg+C beenden. Danach: demo-start.cmd

Set-Location $PSScriptRoot
docker compose down -v
if (Test-Path "$PSScriptRoot\daten") { Remove-Item "$PSScriptRoot\daten" -Recurse -Force }
Write-Host "Zurueckgesetzt. Neu starten mit demo-start.cmd"
