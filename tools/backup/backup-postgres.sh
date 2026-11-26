#!/usr/bin/env bash
# Sauvegarde PostgreSQL de Dou School (conteneur Docker Compose).
#
# Variables (fichier .env ou environnement) :
#   POSTGRES_SERVICE          service Compose (postgres)
#   POSTGRES_DB / POSTGRES_USER
#   BACKUP_DIR                repertoire de destination (./backups)
#   BACKUP_RETENTION_DAYS     duree de conservation (14)
#   BACKUP_PREFIX             prefixe des fichiers (douschool)
#   BACKUP_GPG_RECIPIENT      cle publique GPG optionnelle pour chiffrer
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"
load_backup_env "$ROOT_DIR"

STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
BASE="${BACKUP_PREFIX}-${STAMP}"
DUMP="$BACKUP_DIR/$BASE.dump"
GLOBALS="$BACKUP_DIR/$BASE.globals.sql"

mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR" 2>/dev/null || true

log_backup "Sauvegarde PostgreSQL ($POSTGRES_DB) vers $BACKUP_DIR"

docker compose exec -T "$POSTGRES_SERVICE" pg_dump \
  -U "$POSTGRES_USER" \
  -d "$POSTGRES_DB" \
  --format=custom \
  --compress=9 \
  --no-owner \
  --no-privileges \
  -f "/tmp/$BASE.dump"
docker compose cp "$POSTGRES_SERVICE:/tmp/$BASE.dump" "$DUMP"
docker compose exec -T "$POSTGRES_SERVICE" rm -f "/tmp/$BASE.dump"

# Les roles (globals) sont sauvegardes separement ; l'echec n'empeche pas la sauvegarde des donnees.
if docker compose exec -T "$POSTGRES_SERVICE" pg_dumpall -U "$POSTGRES_USER" --globals-only -f "/tmp/$BASE.globals.sql" 2>/dev/null; then
  docker compose cp "$POSTGRES_SERVICE:/tmp/$BASE.globals.sql" "$GLOBALS"
  docker compose exec -T "$POSTGRES_SERVICE" rm -f "/tmp/$BASE.globals.sql"
else
  log_backup "Avertissement : roles non sauvegardes (droits insuffisants)"
fi

# Verification de la lisibilite de l'archive avant de la considerer comme valide.
docker compose cp "$DUMP" "$POSTGRES_SERVICE:/tmp/verification.dump"
docker compose exec -T "$POSTGRES_SERVICE" pg_restore -l /tmp/verification.dump >/dev/null
docker compose exec -T "$POSTGRES_SERVICE" rm -f /tmp/verification.dump

if [[ -f "$GLOBALS" ]]; then
  (
    cd "$BACKUP_DIR"
    sha256_file "$BASE.dump" "$BASE.globals.sql"
  ) > "$BACKUP_DIR/$BASE.sha256"
else
  (
    cd "$BACKUP_DIR"
    sha256_file "$BASE.dump"
  ) > "$BACKUP_DIR/$BASE.sha256"
fi

if [[ -n "${BACKUP_GPG_RECIPIENT:-}" ]]; then
  if ! command -v gpg >/dev/null 2>&1; then
    log_backup "gpg est requis pour BACKUP_GPG_RECIPIENT" >&2
    exit 1
  fi
  gpg --batch --yes --trust-model always --recipient "$BACKUP_GPG_RECIPIENT" --encrypt "$DUMP"
  rm -f "$DUMP"
  if [[ -f "$GLOBALS" ]]; then
    gpg --batch --yes --trust-model always --recipient "$BACKUP_GPG_RECIPIENT" --encrypt "$GLOBALS"
    rm -f "$GLOBALS"
  fi
  (
    cd "$BACKUP_DIR"
    sha256_file "$BASE.dump.gpg"
    if [[ -f "$BASE.globals.sql.gpg" ]]; then
      sha256_file "$BASE.globals.sql.gpg"
    fi
  ) > "$BACKUP_DIR/$BASE.sha256"
fi

if [[ "$BACKUP_RETENTION_DAYS" =~ ^[0-9]+$ ]] && (( BACKUP_RETENTION_DAYS > 0 )); then
  find "$BACKUP_DIR" -maxdepth 1 -type f -name "${BACKUP_PREFIX}-*" -mtime "+$BACKUP_RETENTION_DAYS" -print -delete || true
fi

log_backup "Sauvegarde terminee : $BASE"
log_backup "Verifiez la taille et copiez l'archive hors du serveur."
