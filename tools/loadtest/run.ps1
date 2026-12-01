param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

$k6 = Join-Path $PSScriptRoot "..\k6\k6-v2.4.0-windows-amd64\k6.exe"
if (-not (Test-Path $k6)) {
    throw "k6 introuvable : $k6. Voir tools/loadtest/README.md."
}

try {
    $sante = Invoke-WebRequest -Uri "$BaseUrl/management/health" -UseBasicParsing -TimeoutSec 5
    if ($sante.StatusCode -ne 200) {
        throw "Healthcheck en echec ($($sante.StatusCode))."
    }
} catch {
    throw "Application indisponible sur $BaseUrl. Demarrez-la avant le test de charge."
}

New-Item -ItemType Directory -Path (Join-Path $PSScriptRoot "..\..\target\loadtest") -Force | Out-Null

$env:BASE_URL = $BaseUrl
try {
    & $k6 run (Join-Path $PSScriptRoot "charge.js")
    $code = $LASTEXITCODE
} finally {
    Remove-Item Env:BASE_URL -ErrorAction SilentlyContinue
}

Write-Host ""
Write-Host "Resume : target/loadtest/summary.json"
exit $code
