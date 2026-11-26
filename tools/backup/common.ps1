# Fonctions communes aux scripts PowerShell de sauvegarde et de restauration.

function Import-DotEnv {
    param([string]$Path)

    if (-not (Test-Path -LiteralPath $Path)) {
        return
    }
    foreach ($line in Get-Content -LiteralPath $Path -Encoding UTF8) {
        $trimmed = $line.Trim()
        if ($trimmed -eq '' -or $trimmed.StartsWith('#')) {
            continue
        }
        $index = $trimmed.IndexOf('=')
        if ($index -lt 1) {
            continue
        }
        $key = $trimmed.Substring(0, $index)
        $value = $trimmed.Substring($index + 1)
        if ($value.Length -ge 2 -and (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'")))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        if (-not [Environment]::GetEnvironmentVariable($key, 'Process')) {
            [Environment]::SetEnvironmentVariable($key, $value, 'Process')
        }
    }
}

function Get-BackupSettings {
    param([string]$Root)

    Import-DotEnv (Join-Path $Root '.env')

    [pscustomobject]@{
        Root = $Root
        Service = if ($env:POSTGRES_SERVICE) { $env:POSTGRES_SERVICE } else { 'postgres' }
        AppService = if ($env:APP_SERVICE) { $env:APP_SERVICE } else { 'app' }
        Database = if ($env:POSTGRES_DB) { $env:POSTGRES_DB } else { 'GestionEcole' }
        User = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { 'GestionEcole' }
        BackupAttachments = if ($env:BACKUP_ATTACHMENTS) { $env:BACKUP_ATTACHMENTS -ne 'false' } else { $true }
        BackupDir = if ($env:BACKUP_DIR) { $env:BACKUP_DIR } else { Join-Path $Root 'backups' }
        RetentionDays = if ($env:BACKUP_RETENTION_DAYS) { [int]$env:BACKUP_RETENTION_DAYS } else { 14 }
        Prefix = if ($env:BACKUP_PREFIX) { $env:BACKUP_PREFIX } else { 'douschool' }
        Port = if ($env:APP_PORT) { [int]$env:APP_PORT } else { 8080 }
    }
}

function Write-BackupLog {
    param([string]$Message)
    Write-Host ("[{0}] {1}" -f (Get-Date).ToUniversalTime().ToString('yyyy-MM-ddTHH:mm:ssZ'), $Message)
}

function Invoke-Docker {
    param([string[]]$Arguments)

    & docker compose @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose $($Arguments -join ' ') a echoue (code $LASTEXITCODE)"
    }
}

function Wait-AppHealth {
    param([int]$Port = 8080)

    $url = "http://localhost:$Port/management/health"
    for ($tentative = 0; $tentative -lt 60; $tentative++) {
        try {
            $response = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3
            if ($response.StatusCode -eq 200) {
                Write-BackupLog "Application en ligne ($url)"
                return
            }
        } catch {
            # L'application redemarre encore.
        }
        Start-Sleep -Seconds 2
    }
    throw "Application non joignable sur $url"
}
