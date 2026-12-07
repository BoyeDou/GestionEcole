# Validation de la pile de production

Ce document consigne la validation de bout en bout de la pile Docker Compose :
PostgreSQL 16, application Spring Boot en profil `prod`, reverse proxy Caddy et
HTTPS.

## 1. Environnement

| Élément           | Valeur                                                |
| ----------------- | ----------------------------------------------------- |
| Hôte              | Windows, Docker Desktop 29.4.1                        |
| Image applicative | `douschool:latest` (build multi-étapes du Dockerfile) |
| Base              | PostgreSQL 16 (conteneur `postgres`)                  |
| Reverse proxy     | Caddy 2.8 (certificat interne pour `localhost`)       |
| Instance          | une seule instance applicative                        |
| Données           | jeu de validation : 1 élève, 1 paiement, 1 annonce    |

Les secrets sont générés localement dans `.env` (non versionné) :
mot de passe PostgreSQL, clé AES-256-GCM, secret JWT et secret de vérification.
Le profil `prod` a démarré sans violation du validateur de secrets.

## 2. Démarrage

```powershell
docker compose up -d --build
```

L'application attend que PostgreSQL soit sain, puis Caddy attend que
l'application soit saine. Le healthcheck applicatif répond sur
`http://localhost:8080/management/health` et l'accès public passe par
`https://localhost`.

## 3. HTTPS et en-têtes

| Contrôle                    | Résultat                                                |
| --------------------------- | ------------------------------------------------------- |
| `https://localhost/`        | **200 OK**                                              |
| Redirection HTTP → HTTPS    | **308** vers `https://localhost/`                       |
| `Strict-Transport-Security` | présent, `max-age=31536000; includeSubDomains; preload` |
| `Content-Security-Policy`   | présent, `default-src 'self'`                           |
| `X-Frame-Options`           | `DENY`                                                  |
| `X-Content-Type-Options`    | `nosniff`                                               |
| `Referrer-Policy`           | `strict-origin-when-cross-origin`                       |
| `Permissions-Policy`        | présent                                                 |
| En-tête `Server`            | supprimé par Caddy                                      |

Le certificat est émis par l'autorité interne de Caddy pour `localhost` ; les
appels de validation utilisent `curl -k`. En production, `DOMAIN` doit être un
vrai nom de domaine pour obtenir un certificat Let's Encrypt.

## 4. Smoke test applicatif

`tools/production/smoke-test.ps1` vérifie :

- le healthcheck `UP` ;
- les en-têtes HSTS, CSP et X-Frame-Options ;
- la redirection HTTP vers HTTPS ;
- l'authentification admin ;
- l'accès aux annonces ;
- la vérification publique d'un reçu par QR code.

Exécution :

```powershell
powershell -ExecutionPolicy Bypass -File tools/production/smoke-test.ps1 -BaseUrl https://localhost
```

Résultat observé : `[OK]` sur les six contrôles.

## 5. Sauvegarde et restauration

Sauvegarde exécutée avec `tools/backup/backup-postgres.ps1` :

| Élément         | Résultat               |
| --------------- | ---------------------- |
| Dump PostgreSQL | 67 488 octets          |
| Rôles           | archive `globals.sql`  |
| Pièces jointes  | `attachments.tar.gz`   |
| Empreinte       | fichier `.sha256`      |
| Vérification    | `pg_restore -l` réussi |

Le drill de restauration a consisté à :

1. archiver l'annonce de validation et annuler le paiement ;
2. restaurer le dump avec `restore-postgres.ps1 -Yes` ;
3. vérifier le retour à l'état sauvegardé.

Résultats : `utilisateurs=7`, `migrations=76`, annonce de validation de nouveau
visible, paiement de nouveau actif, QR de nouveau valide. L'application est
revenue en ligne en environ 62 secondes. Une sauvegarde de sécurité
`pre-restore-...` est créée automatiquement avant l'opération.

## 6. Charge sur PostgreSQL

Campagnes exécutées via HTTPS et Caddy, avec k6.

### Écritures auditées

| Indicateur  | Valeur         |
| ----------- | -------------- |
| Requêtes    | **1 117**      |
| Débit       | **49,3 req/s** |
| Erreurs     | **0 %**        |
| Latence p95 | **481 ms**     |
| Contrôles   | 1 076 / 1 076  |

### Lectures et vérification QR

| Indicateur          | Valeur          |
| ------------------- | --------------- |
| Requêtes            | **4 692**       |
| Débit               | **116,3 req/s** |
| Erreurs             | **0 %**         |
| Latence p95 globale | **293 ms**      |
| Lectures p95        | 338 ms          |
| Vérification QR p95 | 273 ms          |
| Contrôles           | 8 218 / 8 218   |

À titre de comparaison, la campagne H2 locale donnait 178,1 req/s et un p95 de
196 ms. L'écart s'explique par PostgreSQL, le passage par Caddy/TLS et la
virtualisation Docker, pour une charge équivalente de 40 utilisateurs virtuels.

La limitation de production a été vérifiée : **30 réponses 200 puis 5 réponses
429** sur 35 vérifications QR consécutives.

## 7. Rejouer

```powershell
# Démarrage
docker compose up -d --build

# Smoke test
powershell -ExecutionPolicy Bypass -File tools/production/smoke-test.ps1 -BaseUrl https://localhost

# Sauvegarde puis restauration
powershell -ExecutionPolicy Bypass -File tools/backup/backup-postgres.ps1
powershell -ExecutionPolicy Bypass -File tools/backup/restore-postgres.ps1 -File backups\<archive>.dump -Yes

# Charge (le secret QR est lu dans .env)
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -BaseUrl https://localhost -Insecure
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -BaseUrl https://localhost -Insecure -Script audit.js

# Arrêt
docker compose down
```

Pour mesurer la capacité QR, relever temporairement
`RATE_LIMIT_VERIFICATION_PER_MINUTE` dans `.env`, recréer le service `app`,
puis rétablir la valeur de production (30).

## 8. Limites

- Validation sur une seule instance et un poste de développement ; les chiffres
  ne constituent pas un dimensionnement de production.
- Certificat interne Caddy et domaine `localhost` ; un vrai domaine et
  Let's Encrypt restent à valider.
- Jeu de données réduit ; un volume élevé modifiera les temps de réponse.
- Pas de test de bascule ni de multi-instances ; le rate limiting reste en
  mémoire et devra être déplacé vers Redis en cas de scale-out.
- La supervision Prometheus/Grafana est branchée localement (profil `monitoring`) ; l'envoi d'alertes vers un canal externe (Alertmanager, e-mail) reste à configurer.
