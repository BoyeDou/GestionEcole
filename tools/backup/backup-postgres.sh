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
ATTACHMENTS="$BACKUP_DIR/$BASE.attachments.tar.gz"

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

if [[ "$BACKUP_ATTACHMENTS" != "false" ]] && [[ -n "$(docker compose images -q "$APP_SERVICE" 2>/dev/null)" ]]; then
  if docker compose run --rm --no-deps --user 0 \
    -v "$BACKUP_DIR:/backup" \
    --entrypoint tar "$APP_SERVICE" \
    -czf "/backup/$BASE.attachments.tar.gz" -C /app/data attachments; then
    log_backup "Pieces jointes archivees : $BASE.attachments.tar.gz"
  else
    log_backup "Avertissement : pieces jointes non sauvegardees"
    rm -f "$ATTACHMENTS"
  fi
else
  log_backup "Pieces jointes ignorees (BACKUP_ATTACHMENTS=false ou image applicative absente)"
fi

# Verification de la lisibilite de l'archive avant de la considerer comme valide.
docker compose cp "$DUMP" "$POSTGRES_SERVICE:/tmp/verification.dump"
docker compose exec -T "$POSTGRES_SERVICE" pg_restore -l /tmp/verification.dump >/dev/null
docker compose exec -T "$POSTGRES_SERVICE" rm -f /tmp/verification.dump

(
  cd "$BACKUP_DIR"
  fichiers=("$BASE.dump")
  [[ -f "$BASE.globals.sql" ]] && fichiers+=("$BASE.globals.sql")
  [[ -f "$BASE.attachments.tar.gz" ]] && fichiers+=("$BASE.attachments.tar.gz")
  sha256_file "${fichiers[@]}"
) > "$BACKUP_DIR/$BASE.sha256"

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
  if [[ -f "$ATTACHMENTS" ]]; then
    gpg --batch --yes --trust-model always --recipient "$BACKUP_GPG_RECIPIENT" --encrypt "$ATTACHMENTS"
    rm -f "$ATTACHMENTS"
  fi
  (
    cd "$BACKUP_DIR"
    fichiers=()
    for fichier in "$BASE.dump.gpg" "$BASE.globals.sql.gpg" "$BASE.attachments.tar.gz.gpg"; do
      [[ -f "$fichier" ]] && fichiers+=("$fichier")
    done
    sha256_file "${fichiers[@]}"
  ) > "$BACKUP_DIR/$BASE.sha256"
fi

if [[ "$BACKUP_RETENTION_DAYS" =~ ^[0-9]+$ ]] && (( BACKUP_RETENTION_DAYS > 0 )); then
  find "$BACKUP_DIR" -maxdepth 1 -type f -name "${BACKUP_PREFIX}-*" -mtime "+$BACKUP_RETENTION_DAYS" -print -delete || true
fi

log_backup "Sauvegarde terminee : $BASE"
log_backup "Verifiez la taille et copiez l'archive hors du serveur."
