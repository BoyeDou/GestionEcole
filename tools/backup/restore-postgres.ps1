# Restauration PostgreSQL de Dou School, version Windows.
#
# Usage :
#   .\tools\backup\restore-postgres.ps1 -File backups\douschool-20261126T020000Z.dump
#   .\tools\backup\restore-postgres.ps1 -File ... -Yes
#   .\tools\backup\restore-postgres.ps1 -File ... -NoStopApp   (test uniquement)

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$File,

    [switch]$Yes,

    [switch]$NoStopApp
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'common.ps1')

$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$settings = Get-BackupSettings -Root $root

if (-not (Test-Path -LiteralPath $File)) {
    throw "Archive introuvable : $File"
}
if ($File.EndsWith('.gpg')) {
    throw "Dechiffrez l'archive avec gpg avant de lancer la restauration."
}

$archive = (Resolve-Path -LiteralPath $File).Path
Set-Location $root

Write-BackupLog "Restauration de $(Split-Path -Leaf $File) dans la base $($settings.Database)"

if (-not $Yes) {
    $reponse = Read-Host 'Cette operation remplace les donnees actuelles. Continuer ? (oui/non)'
    if ($reponse -ne 'oui') {
        Write-BackupLog 'Restauration annulee.'
        exit 1
    }
}

Invoke-Docker @('cp', $archive, "$($settings.Service):/tmp/restauration.dump")
try {
    Invoke-Docker @('exec', '-T', $settings.Service, 'pg_restore', '-l', '/tmp/restauration.dump') | Out-Null
} catch {
    Invoke-Docker @('exec', '-T', $settings.Service, 'rm', '-f', '/tmp/restauration.dump')
    throw "Archive illisible : restauration annulee."
}

$stamp = (Get-Date).ToUniversalTime().ToString('yyyyMMddTHHmmssZ')
$prefixeSecurite = "pre-restore-$stamp"
$ancienPrefixe = $env:BACKUP_PREFIX
$env:BACKUP_PREFIX = $prefixeSecurite
try {
    & (Join-Path $PSScriptRoot 'backup-postgres.ps1')
} finally {
    if ($ancienPrefixe) {
        $env:BACKUP_PREFIX = $ancienPrefixe
    } else {
        Remove-Item Env:BACKUP_PREFIX -ErrorAction SilentlyContinue
    }
}

if (-not $NoStopApp) {
    Write-BackupLog "Arret de l'application"
    Invoke-Docker @('stop', 'app')
}

try {
    Write-BackupLog 'Restauration des donnees...'
    Invoke-Docker @(
        'exec', '-T', $settings.Service, 'pg_restore',
        '-U', $settings.User,
        '-d', $settings.Database,
        '--clean',
        '--if-exists',
        '--no-owner',
        '--no-privileges',
        '--exit-on-error',
        '/tmp/restauration.dump'
    )
    Invoke-Docker @('exec', '-T', $settings.Service, 'rm', '-f', '/tmp/restauration.dump')

    Write-BackupLog 'Verification :'
    try {
        Invoke-Docker @(
            'exec', '-T', $settings.Service, 'psql', '-U', $settings.User, '-d', $settings.Database,
            '-tAc', "select 'utilisateurs=' || count(*) from jhi_user"
        )
    } catch {
        Write-BackupLog "Table jhi_user absente de l'archive."
    }
    try {
        Invoke-Docker @(
            'exec', '-T', $settings.Service, 'psql', '-U', $settings.User, '-d', $settings.Database,
            '-tAc', "select 'migrations=' || count(*) from databasechangelog"
        )
    } catch {
        Write-BackupLog "Table databasechangelog absente de l'archive."
    }

    $archivePj = "$($archive -replace '\.dump$', '.attachments.tar.gz')"
    if (Test-Path "$archivePj.gpg") {
        Write-BackupLog "Archive de pieces jointes chiffree : dechiffrez-la puis relancez la restauration."
    } elseif ((Test-Path $archivePj) -and (& docker compose images -q $settings.AppService)) {
        Write-BackupLog 'Restauration des pieces jointes...'
        Invoke-Docker @(
            'run', '--rm', '--no-deps', '--user', '0',
            '-v', "$(Split-Path -Parent $archivePj):/backup",
            '--entrypoint', 'sh', $settings.AppService,
            '-c', "rm -rf /app/data/attachments/* && tar -xzf '/backup/$(Split-Path -Leaf $archivePj)' -C /app/data && chown -R 1001:1001 /app/data/attachments"
        )
    } else {
        Write-BackupLog 'Aucune archive de pieces jointes a restaurer.'
    }
} catch {
    Write-BackupLog "Echec de la restauration. L'application reste arretee." 
    Write-BackupLog "Utilisez la sauvegarde de securite $prefixeSecurite pour revenir en arriere."
    throw
}

if (-not $NoStopApp) {
    Write-BackupLog "Redemarrage de l'application"
    Invoke-Docker @('start', 'app')
    Wait-AppHealth -Port $settings.Port
}

Write-BackupLog 'Restauration terminee.'
Write-BackupLog "Controlez les comptes, les notes et les paiements dans l'interface avant de reprendre l'exploitation."
