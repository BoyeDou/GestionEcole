#!/usr/bin/env bash
# Fonctions communes aux scripts de sauvegarde et de restauration PostgreSQL.
# Ce fichier est source par backup-postgres.sh, restore-postgres.sh et smoke-test.sh.

log_backup() {
  printf '[%s] %s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" "$*"
}

load_backup_env() {
  local root="$1"
  cd "$root" || exit 1

  if [[ -f .env ]]; then
    local line key value
    while IFS= read -r line || [[ -n "$line" ]]; do
      [[ "$line" =~ ^[[:space:]]*# ]] && continue
      [[ "$line" =~ ^([A-Za-z_][A-Za-z0-9_]*)=(.*)$ ]] || continue
      key="${BASH_REMATCH[1]}"
      value="${BASH_REMATCH[2]%$'\r'}"
      if [[ "$value" == \"*\" && "$value" == *\" ]] || [[ "$value" == \'*\' && "$value" == *\' ]]; then
        value="${value:1:${#value}-2}"
      fi
      if ! declare -p "$key" >/dev/null 2>&1; then
        export "$key=$value"
      fi
    done < .env
  fi

  export POSTGRES_SERVICE="${POSTGRES_SERVICE:-postgres}"
  export POSTGRES_DB="${POSTGRES_DB:-GestionEcole}"
  export POSTGRES_USER="${POSTGRES_USER:-GestionEcole}"
  export APP_SERVICE="${APP_SERVICE:-app}"
  export BACKUP_ATTACHMENTS="${BACKUP_ATTACHMENTS:-true}"
  export BACKUP_DIR="${BACKUP_DIR:-$root/backups}"
  export BACKUP_RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-14}"
  export BACKUP_PREFIX="${BACKUP_PREFIX:-douschool}"
  if [[ "$BACKUP_DIR" != /* ]]; then
    export BACKUP_DIR="$root/$BACKUP_DIR"
  fi
}

sha256_file() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$@"
  elif command -v shasum >/dev/null 2>&1; then
    shasum -a 256 "$@"
  else
    log_backup "Aucun outil SHA-256 disponible" >&2
    return 1
  fi
}

wait_app_health() {
  local port="${APP_PORT:-8080}"
  local url="http://localhost:${port}/management/health"
  local tentative
  if ! command -v curl >/dev/null 2>&1; then
    log_backup "curl indisponible : verifiez manuellement $url"
    return 0
  fi
  for tentative in $(seq 1 60); do
    if curl -fsS "$url" >/dev/null 2>&1; then
      log_backup "Application en ligne ($url)"
      return 0
    fi
    sleep 2
  done
  log_backup "Application non joignable sur $url" >&2
  return 1
}
