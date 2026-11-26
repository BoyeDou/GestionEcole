#!/usr/bin/env bash
# Restauration PostgreSQL de Dou School.
#
# Usage :
#   tools/backup/restore-postgres.sh --file backups/douschool-20261126T020000Z.dump
#   tools/backup/restore-postgres.sh --file ... --yes
#   tools/backup/restore-postgres.sh --file ... --no-stop-app   (test uniquement)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
REPERTOIRE_INVOCATION="$(pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"
load_backup_env "$ROOT_DIR"

FICHIER=""
CONFIRMATION_AUTOMATIQUE=false
ARRETER_APPLICATION=true

usage() {
  cat <<'EOF'
Usage : restore-postgres.sh --file <archive.dump> [--yes] [--no-stop-app]

  --file <archive>   archive pg_dump au format custom
  --yes              ne pas demander de confirmation
  --no-stop-app      ne pas arreter/redemarrer l'application (test de restauration)
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --file)
      FICHIER="${2:-}"
      shift 2
      ;;
    --yes|-y)
      CONFIRMATION_AUTOMATIQUE=true
      shift
      ;;
    --no-stop-app)
      ARRETER_APPLICATION=false
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      printf 'Option inconnue : %s\n' "$1" >&2
      usage
      exit 1
      ;;
  esac
done

if [[ -z "$FICHIER" ]]; then
  usage
  exit 1
fi
if [[ "$FICHIER" != /* ]]; then
  FICHIER="$REPERTOIRE_INVOCATION/$FICHIER"
fi
if [[ ! -f "$FICHIER" ]]; then
  log_backup "Archive introuvable : $FICHIER" >&2
  exit 1
fi
if [[ "$FICHIER" == *.gpg ]]; then
  log_backup "Dechiffrez l'archive avec gpg avant de lancer la restauration." >&2
  exit 1
fi

log_backup "Restauration de $(basename "$FICHIER") dans la base $POSTGRES_DB"

if ! $CONFIRMATION_AUTOMATIQUE; then
  read -r -p "Cette operation remplace les donnees actuelles. Continuer ? (oui/non) " reponse
  if [[ "$reponse" != "oui" ]]; then
    log_backup "Restauration annulee."
    exit 1
  fi
fi

# Verification de l'archive avant toute modification.
docker compose cp "$FICHIER" "$POSTGRES_SERVICE:/tmp/restauration.dump"
if ! docker compose exec -T "$POSTGRES_SERVICE" pg_restore -l /tmp/restauration.dump >/dev/null; then
  docker compose exec -T "$POSTGRES_SERVICE" rm -f /tmp/restauration.dump
  log_backup "Archive illisible : restauration annulee." >&2
  exit 1
fi

# Sauvegarde de securite avant remplacement.
STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
export BACKUP_PREFIX="pre-restore-${STAMP}"
if ! bash "$SCRIPT_DIR/backup-postgres.sh"; then
  log_backup "Sauvegarde de securite impossible : restauration annulee." >&2
  exit 1
fi
if $ARRETER_APPLICATION; then
  log_backup "Arret de l'application"
  docker compose stop app
fi

restauration() {
  log_backup "Restauration des donnees..."
  docker compose exec -T "$POSTGRES_SERVICE" pg_restore \
    -U "$POSTGRES_USER" \
    -d "$POSTGRES_DB" \
    --clean \
    --if-exists \
    --no-owner \
    --no-privileges \
    --exit-on-error \
    /tmp/restauration.dump
  docker compose exec -T "$POSTGRES_SERVICE" rm -f /tmp/restauration.dump

  log_backup "Verification :"
  docker compose exec -T "$POSTGRES_SERVICE" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tAc \
    "select 'utilisateurs=' || count(*) from jhi_user" || log_backup "Table jhi_user absente de l'archive."
  docker compose exec -T "$POSTGRES_SERVICE" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tAc \
    "select 'migrations=' || count(*) from databasechangelog" || log_backup "Table databasechangelog absente de l'archive."

  ARCHIVE_PJ="${FICHIER%.dump}.attachments.tar.gz"
  if [[ -f "$ARCHIVE_PJ.gpg" ]]; then
    log_backup "Archive de pieces jointes chiffree : dechiffrez-la puis relancez la restauration." >&2
  elif [[ -f "$ARCHIVE_PJ" ]] && [[ -n "$(docker compose images -q "$APP_SERVICE" 2>/dev/null)" ]]; then
    log_backup "Restauration des pieces jointes..."
    docker compose run --rm --no-deps --user 0 \
      -v "$(dirname "$ARCHIVE_PJ"):/backup" \
      --entrypoint sh "$APP_SERVICE" \
      -c "rm -rf /app/data/attachments/* && tar -xzf '/backup/$(basename "$ARCHIVE_PJ")' -C /app/data && chown -R 1001:1001 /app/data/attachments"
  else
    log_backup "Aucune archive de pieces jointes a restaurer."
  fi
}

if ! restauration; then
  log_backup "Echec de la restauration. L'application reste arretee." >&2
  log_backup "Utilisez la sauvegarde de securite ${BACKUP_PREFIX} pour revenir en arriere." >&2
  exit 1
fi

if $ARRETER_APPLICATION; then
  log_backup "Redemarrage de l'application"
  docker compose start app
  wait_app_health
fi

log_backup "Restauration terminee."
log_backup "Controlez les comptes, les notes et les paiements dans l'interface avant de reprendre l'exploitation."
