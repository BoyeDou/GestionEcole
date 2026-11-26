#!/usr/bin/env bash
# Test de bout en bout de la sauvegarde et de la restauration sur une base jetable.
# Prerequis : Docker Compose disponible (utilise dans la CI).
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"
load_backup_env "$ROOT_DIR"

TEST_DB="${BACKUP_TEST_DB:-douschool_backup_test}"
TMP_DIR="$(mktemp -d)"

nettoyage() {
  docker compose exec -T "$POSTGRES_SERVICE" dropdb -U "$POSTGRES_USER" --if-exists "$TEST_DB" >/dev/null 2>&1 || true
  rm -rf "$TMP_DIR"
}
trap nettoyage EXIT

log_backup "Demarrage de PostgreSQL..."
docker compose up -d "$POSTGRES_SERVICE" >/dev/null

pret=false
for _ in $(seq 1 60); do
  if docker compose exec -T "$POSTGRES_SERVICE" pg_isready -U "$POSTGRES_USER" -d postgres >/dev/null 2>&1; then
    pret=true
    break
  fi
  sleep 2
done
if ! $pret; then
  log_backup "PostgreSQL n'est pas pret." >&2
  exit 1
fi

log_backup "Creation de la base de test $TEST_DB"
docker compose exec -T "$POSTGRES_SERVICE" dropdb -U "$POSTGRES_USER" --if-exists "$TEST_DB"
docker compose exec -T "$POSTGRES_SERVICE" createdb -U "$POSTGRES_USER" "$TEST_DB"
docker compose exec -T "$POSTGRES_SERVICE" psql -U "$POSTGRES_USER" -d "$TEST_DB" -v ON_ERROR_STOP=1 -c \
  "create table backup_test (id integer primary key, libelle text); insert into backup_test select g, 'ligne ' || g from generate_series(1, 100) g;"

log_backup "Sauvegarde de la base de test"
BACKUP_DIR="$TMP_DIR" BACKUP_PREFIX="test" POSTGRES_DB="$TEST_DB" BACKUP_ATTACHMENTS=false bash "$SCRIPT_DIR/backup-postgres.sh"

ARCHIVE="$(find "$TMP_DIR" -maxdepth 1 -name 'test-*.dump' | sort | tail -n 1)"
if [[ -z "$ARCHIVE" ]]; then
  log_backup "Aucune archive produite." >&2
  exit 1
fi

log_backup "Suppression des donnees puis restauration"
docker compose exec -T "$POSTGRES_SERVICE" psql -U "$POSTGRES_USER" -d "$TEST_DB" -c "delete from backup_test"
BACKUP_DIR="$TMP_DIR" POSTGRES_DB="$TEST_DB" BACKUP_ATTACHMENTS=false bash "$SCRIPT_DIR/restore-postgres.sh" \
  --file "$ARCHIVE" \
  --yes \
  --no-stop-app

LIGNES="$(docker compose exec -T "$POSTGRES_SERVICE" psql -U "$POSTGRES_USER" -d "$TEST_DB" -tAc \
  "select count(*) from backup_test" | tr -d '[:space:]')"
if [[ "$LIGNES" != "100" ]]; then
  log_backup "Echec : $LIGNES lignes restaurees au lieu de 100." >&2
  exit 1
fi

log_backup "Test de sauvegarde/restauration reussi : 100 lignes restaurees."
