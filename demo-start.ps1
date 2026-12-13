# Generiert mit Claude (KI)
# Verantwortlich: <Name>
#
# Startet die komplette Demo: Infrastruktur (Docker) + Beschwerde-Service (Quarkus Dev-Modus).
# Aufruf: Doppelklick auf demo-start.cmd  oder  powershell -ExecutionPolicy Bypass -File demo-start.ps1
# Beenden: Strg+C in diesem Fenster, danach optional "docker compose down".

# Fehler werden unten explizit geprueft (docker schreibt Fortschritt auf stderr)
$ErrorActionPreference = "Continue"
Set-Location $PSScriptRoot

# 1. JDK 17 finden (JAVA_HOME oder portable Installation unter %USERPROFILE%\.jdks)
if (-not ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe") -and
          ((& "$env:JAVA_HOME\bin\java.exe" -version 2>&1 | Out-String) -match 'version "17'))) {
    $jdk = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -Filter "jdk-17*" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $jdk) { throw "Kein JDK 17 gefunden. Bitte JAVA_HOME auf ein JDK 17 setzen." }
    $env:JAVA_HOME = $jdk.FullName
}
Write-Host "JDK: $env:JAVA_HOME"

# 2. Freien Port fuer die Engine waehlen (8080, sonst 8085)
$enginePort = 8080
if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
    $laeuftSchon = docker compose ps --services --filter "status=running" 2>$null | Select-String "cibseven"
    if (-not $laeuftSchon) { $enginePort = 8085 }
    else { $enginePort = (docker compose port cibseven 8080).Split(":")[-1] }
}
$env:ENGINE_PORT = "$enginePort"
$env:ENGINE_REST_URL = "http://localhost:$enginePort/engine-rest"
Write-Host "Engine-Port: $enginePort"

# 3. Infrastruktur starten und warten, bis alle 7 Prozessmodelle deployt sind
docker compose up -d
if ($LASTEXITCODE -ne 0) { throw "docker compose ist fehlgeschlagen. Laeuft Docker Desktop?" }
Write-Host "Warte auf CIB seven ..."
for ($i = 0; $i -lt 90; $i++) {
    try {
        $anzahl = (Invoke-RestMethod "$env:ENGINE_REST_URL/process-definition/count" -TimeoutSec 2).count
        if ($anzahl -ge 7) { break }
    } catch { }
    Start-Sleep -Seconds 2
}
Write-Host "Engine bereit ($anzahl Prozessmodelle). Warte auf MySQL ..."
for ($i = 0; $i -lt 60; $i++) {
    if ((docker compose exec -T mysql mysqladmin -uroot -pabcd1234 ping 2>$null) -match "alive") { break }
    Start-Sleep -Seconds 2
}

Write-Host ""
Write-Host "Cockpit:   http://localhost:$enginePort/camunda/app/cockpit   (demo/demo)"
Write-Host "Tasklist:  http://localhost:$enginePort/camunda/app/tasklist  (demo/demo)"
Write-Host "ActiveMQ:  http://localhost:8161/admin/queues.jsp             (admin/admin)"
Write-Host "Service:   http://localhost:8088/beschwerden"
if ($enginePort -ne 8080) { Write-Host "Postman: Collection-Variable 'engine' auf http://localhost:$enginePort/engine-rest setzen!" }
Write-Host ""

# 4. Beschwerde-Service im Vordergrund starten (Strg+C beendet ihn)
Set-Location "$PSScriptRoot\beschwerde-service"
& .\mvnw.cmd quarkus:dev
