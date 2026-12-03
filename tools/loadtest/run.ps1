param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Script = "charge.js",
    [switch]$Insecure
)

$ErrorActionPreference = "Stop"

$k6 = Join-Path $PSScriptRoot "..\k6\k6-v2.4.0-windows-amd64\k6.exe"
if (-not (Test-Path $k6)) {
    throw "k6 introuvable : $k6. Voir tools/loadtest/README.md."
}

try {
    if ($Insecure) {
        $code = & curl.exe -k -s -o NUL -w "%{http_code}" "$BaseUrl/management/health"
        if ($code -ne "200") {
            throw "Healthcheck en echec ($code)."
        }
    } else {
        $sante = Invoke-WebRequest -Uri "$BaseUrl/management/health" -UseBasicParsing -TimeoutSec 5
        if ($sante.StatusCode -ne 200) {
            throw "Healthcheck en echec ($($sante.StatusCode))."
        }
    }
} catch {
    throw "Application indisponible sur $BaseUrl. Demarrez-la avant le test de charge."
}

New-Item -ItemType Directory -Path (Join-Path $PSScriptRoot "..\..\target\loadtest") -Force | Out-Null

$scriptPath = Join-Path $PSScriptRoot $Script
if (-not (Test-Path $scriptPath)) {
    throw "Scenario introuvable : $scriptPath."
}

if (-not $env:VERIFICATION_SECRET) {
    $envFile = Join-Path $PSScriptRoot "..\..\.env"
    if (Test-Path $envFile) {
        $ligne = Get-Content $envFile | Where-Object { $_ -match '^VERIFICATION_SECRET=' } | Select-Object -First 1
        if ($ligne) {
            $env:VERIFICATION_SECRET = $ligne.Substring('VERIFICATION_SECRET='.Length)
        }
    }
}

$env:BASE_URL = $BaseUrl
if ($Insecure) {
    $env:INSECURE = "true"
} else {
    Remove-Item Env:INSECURE -ErrorAction SilentlyContinue
}
try {
    & $k6 run $scriptPath
    $code = $LASTEXITCODE
} finally {
    Remove-Item Env:BASE_URL -ErrorAction SilentlyContinue
    Remove-Item Env:INSECURE -ErrorAction SilentlyContinue
}

$resume = if ($Script -eq "audit.js") { "target/loadtest/audit-summary.json" } else { "target/loadtest/summary.json" }
Write-Host ""
Write-Host "Resume : $resume"
exit $code
