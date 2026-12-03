# Smoke test de la pile de production Dou School (Docker Compose + Caddy).
#
# Usage :
#   powershell -ExecutionPolicy Bypass -File tools/production/smoke-test.ps1
#   powershell -ExecutionPolicy Bypass -File tools/production/smoke-test.ps1 -BaseUrl https://douschool.example.com -AdminPassword '...'

[CmdletBinding()]
param(
    [string]$BaseUrl = 'https://localhost',
    [string]$AdminUser = 'admin',
    [string]$AdminPassword = 'admin',
    [string]$VerificationSecret = ''
)

$ErrorActionPreference = 'Stop'
$curl = (Get-Command curl.exe -ErrorAction Stop).Source

function Invoke-Curl {
    param([string[]]$Arguments)
    $sortie = & $curl @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "curl a echoue (code $LASTEXITCODE) : $($Arguments -join ' ')"
    }
    return $sortie
}

function Assert-Egal {
    param([string]$Nom, [object]$Attendu, [object]$Obtenu)
    if ("$Attendu" -ne "$Obtenu") {
        throw "$Nom : attendu '$Attendu', obtenu '$Obtenu'"
    }
    Write-Host "[OK] $Nom"
}

function Signer-Qr([string]$Contenu, [string]$Secret) {
    $charge = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($Contenu)).TrimEnd('=').Replace('+', '-').Replace('/', '_')
    $hmac = [Security.Cryptography.HMACSHA256]::new([Text.Encoding]::UTF8.GetBytes($Secret))
    try {
        $signature = [Convert]::ToBase64String($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($charge))).TrimEnd('=').Replace('+', '-').Replace('/', '_')
    } finally {
        $hmac.Dispose()
    }
    return "$charge.$signature"
}

Write-Host "Smoke test de $BaseUrl"

$sante = Invoke-Curl @('-k', '-s', "$BaseUrl/management/health") | ConvertFrom-Json
Assert-Egal 'health' 'UP' $sante.status

$entetes = (Invoke-Curl @('-k', '-s', '-D', '-', '-o', 'NUL', "$BaseUrl/")) -join "`n"
if ($entetes -notmatch 'Strict-Transport-Security') { throw 'En-tete HSTS absent' }
if ($entetes -notmatch 'Content-Security-Policy') { throw 'En-tete CSP absent' }
if ($entetes -notmatch 'X-Frame-Options') { throw 'En-tete X-Frame-Options absent' }
Write-Host '[OK] en-tetes de securite (HSTS, CSP, X-Frame-Options)'

$redirection = Invoke-Curl @('-s', '-o', 'NUL', '-w', '%{http_code}|%{redirect_url}', 'http://localhost/')
if ($redirection -notmatch '^30[78]\|https://') { throw "Redirection HTTP vers HTTPS absente : $redirection" }
Write-Host "[OK] redirection HTTP -> HTTPS ($redirection)"

$corps = @{ username = $AdminUser; password = $AdminPassword } | ConvertTo-Json -Compress
$fichierCorps = [IO.Path]::GetTempFileName()
try {
    [IO.File]::WriteAllText($fichierCorps, $corps, (New-Object System.Text.UTF8Encoding($false)))
    $authentification = Invoke-Curl @('-k', '-s', '-X', 'POST', '-H', 'Content-Type: application/json', '--data-binary', "@$fichierCorps", "$BaseUrl/api/authenticate") | ConvertFrom-Json
} finally {
    Remove-Item -LiteralPath $fichierCorps -Force -ErrorAction SilentlyContinue
}
if (-not $authentification.id_token) { throw 'Authentification admin impossible' }
$enteteAuth = "Authorization: Bearer $($authentification.id_token)"
Write-Host '[OK] authentification admin'

$annonces = Invoke-Curl @('-k', '-s', '-H', $enteteAuth, "$BaseUrl/api/annonces") | ConvertFrom-Json
Write-Host "[OK] annonces accessibles ($(@($annonces).Count))"

$paiements = Invoke-Curl @('-k', '-s', '-H', $enteteAuth, "$BaseUrl/api/paiements") | ConvertFrom-Json
$actif = @($paiements) | Where-Object { -not $_.annule -and $_.eleve } | Select-Object -First 1
if ($actif) {
    $secret = $VerificationSecret
    if (-not $secret) {
        $secret = $env:VERIFICATION_SECRET
    }
    if (-not $secret) {
        $envFile = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..\..')) '.env'
        if (Test-Path -LiteralPath $envFile) {
            $ligne = Get-Content -LiteralPath $envFile | Where-Object { $_ -match '^VERIFICATION_SECRET=' } | Select-Object -First 1
            if ($ligne) {
                $secret = $ligne.Substring('VERIFICATION_SECRET='.Length)
            }
        }
    }
    if (-not $secret) {
        $secret = 'douschool-verification-dev-secret'
    }
    $jeton = Signer-Qr "RECU|$($actif.id)" $secret
    $verification = Invoke-Curl @('-k', '-s', "$BaseUrl/api/public/verification/$jeton") | ConvertFrom-Json
    Assert-Egal 'verification QR' 'VALIDE' $verification.statut
} else {
    Write-Host '[INFO] aucun paiement actif : verification QR ignoree'
}

Write-Host 'Smoke test termine avec succes.'
