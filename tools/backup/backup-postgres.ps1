# Sauvegarde PostgreSQL de Dou School (Docker Compose), version Windows.
#
# Variables lues dans .env ou dans l'environnement :
#   POSTGRES_SERVICE, POSTGRES_DB, POSTGRES_USER
#   BACKUP_DIR, BACKUP_RETENTION_DAYS, BACKUP_PREFIX, BACKUP_GPG_RECIPIENT

[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'common.ps1')

$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$settings = Get-BackupSettings -Root $root
Set-Location $root
$stamp = (Get-Date).ToUniversalTime().ToString('yyyyMMddTHHmmssZ')
$base = "$($settings.Prefix)-$stamp"
$dump = Join-Path $settings.BackupDir "$base.dump"
$globals = Join-Path $settings.BackupDir "$base.globals.sql"
$attachments = Join-Path $settings.BackupDir "$base.attachments.tar.gz"

New-Item -ItemType Directory -Force -Path $settings.BackupDir | Out-Null
Write-BackupLog "Sauvegarde PostgreSQL ($($settings.Database)) vers $($settings.BackupDir)"

Invoke-Docker @(
    'exec', '-T', $settings.Service, 'pg_dump',
    '-U', $settings.User,
    '-d', $settings.Database,
    '--format=custom',
    '--compress=9',
    '--no-owner',
    '--no-privileges',
    '-f', "/tmp/$base.dump"
)
Invoke-Docker @('cp', "$($settings.Service):/tmp/$base.dump", $dump)
Invoke-Docker @('exec', '-T', $settings.Service, 'rm', '-f', "/tmp/$base.dump")

$globalsOk = $true
try {
    Invoke-Docker @(
        'exec', '-T', $settings.Service, 'pg_dumpall',
        '-U', $settings.User,
        '--globals-only',
        '-f', "/tmp/$base.globals.sql"
    )
    Invoke-Docker @('cp', "$($settings.Service):/tmp/$base.globals.sql", $globals)
    Invoke-Docker @('exec', '-T', $settings.Service, 'rm', '-f', "/tmp/$base.globals.sql")
} catch {
    $globalsOk = $false
    Write-BackupLog "Avertissement : roles non sauvegardes (droits insuffisants)"
}

$attachmentsOk = $false
if ($settings.BackupAttachments) {
    $image = & docker compose images -q $settings.AppService 2>$null
    if ($LASTEXITCODE -eq 0 -and $image) {
        try {
            Invoke-Docker @(
                'run', '--rm', '--no-deps', '--user', '0',
                '-v', "$($settings.BackupDir):/backup",
                '--entrypoint', 'tar', $settings.AppService,
                '-czf', "/backup/$base.attachments.tar.gz",
                '-C', '/app/data', 'attachments'
            )
            $attachmentsOk = $true
        } catch {
            Write-BackupLog "Avertissement : pieces jointes non sauvegardees"
        }
    }
} else {
    Write-BackupLog "Pieces jointes ignorees (BACKUP_ATTACHMENTS=false)."
}

# Verification de l'archive avant validation.
Invoke-Docker @('cp', $dump, "$($settings.Service):/tmp/verification.dump")
Invoke-Docker @('exec', '-T', $settings.Service, 'pg_restore', '-l', '/tmp/verification.dump') | Out-Null
Invoke-Docker @('exec', '-T', $settings.Service, 'rm', '-f', '/tmp/verification.dump')

$lignes = @()
$lignes += "$((Get-FileHash -Algorithm SHA256 -LiteralPath $dump).Hash.ToLower())  $base.dump"
if ($globalsOk) {
    $lignes += "$((Get-FileHash -Algorithm SHA256 -LiteralPath $globals).Hash.ToLower())  $base.globals.sql"
}
if ($attachmentsOk) {
    $lignes += "$((Get-FileHash -Algorithm SHA256 -LiteralPath $attachments).Hash.ToLower())  $base.attachments.tar.gz"
}
Set-Content -LiteralPath (Join-Path $settings.BackupDir "$base.sha256") -Value $lignes -Encoding ASCII

if ($env:BACKUP_GPG_RECIPIENT) {
    if (-not (Get-Command gpg -ErrorAction SilentlyContinue)) {
        throw 'gpg est requis pour BACKUP_GPG_RECIPIENT'
    }
    & gpg --batch --yes --trust-model always --recipient $env:BACKUP_GPG_RECIPIENT --encrypt $dump
    if ($LASTEXITCODE -ne 0) { throw 'Chiffrement GPG du dump impossible' }
    Remove-Item -LiteralPath $dump
    $lignes = @("$((Get-FileHash -Algorithm SHA256 -LiteralPath "$dump.gpg").Hash.ToLower())  $base.dump.gpg")
    if ($globalsOk) {
        & gpg --batch --yes --trust-model always --recipient $env:BACKUP_GPG_RECIPIENT --encrypt $globals
        if ($LASTEXITCODE -ne 0) { throw 'Chiffrement GPG des roles impossible' }
        Remove-Item -LiteralPath $globals
        $lignes += "$((Get-FileHash -Algorithm SHA256 -LiteralPath "$globals.gpg").Hash.ToLower())  $base.globals.sql.gpg"
    }
    if ($attachmentsOk) {
        & gpg --batch --yes --trust-model always --recipient $env:BACKUP_GPG_RECIPIENT --encrypt $attachments
        if ($LASTEXITCODE -ne 0) { throw 'Chiffrement GPG des pieces jointes impossible' }
        Remove-Item -LiteralPath $attachments
        $lignes += "$((Get-FileHash -Algorithm SHA256 -LiteralPath "$attachments.gpg").Hash.ToLower())  $base.attachments.tar.gz.gpg"
    }
    Set-Content -LiteralPath (Join-Path $settings.BackupDir "$base.sha256") -Value $lignes -Encoding ASCII
}

if ($settings.RetentionDays -gt 0) {
    Get-ChildItem -LiteralPath $settings.BackupDir -File -Filter "$($settings.Prefix)-*" |
        Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-$settings.RetentionDays) } |
        Remove-Item -Force
}

Write-BackupLog "Sauvegarde terminee : $base"
Write-BackupLog "Copiez l'archive hors du serveur et conservez la cle de chiffrement separement."
