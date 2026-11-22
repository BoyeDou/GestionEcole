# Dou School — Docker

Image Docker autonome de la plateforme **Dou School** (Angular + Spring Boot), avec PostgreSQL et une boîte mail de test Mailpit.

## Prérequis

- Docker Desktop (ou Docker Engine + Compose v2) démarré.
- 4 Go de RAM recommandés pour la construction.

## 1. Construction de l'image

```bash
docker build -t douschool:latest .
```

L'image est construite en trois étages :

| Étage    | Base                           | Rôle                                  |
| -------- | ------------------------------ | ------------------------------------- |
| frontend | `node:24-bookworm-slim`        | compile l'application Angular         |
| backend  | `maven:3.9-eclipse-temurin-21` | compile et package Spring Boot        |
| runtime  | `eclipse-temurin:21-jre-noble` | exécute le JAR (utilisateur non-root) |

## 2. Lancement complet avec Docker Compose (recommandé)

```bash
# Facultatif : personnaliser les variables
copy .env.example .env

docker compose up -d --build
```

| Service                      | Adresse                                |
| ---------------------------- | -------------------------------------- |
| Application                  | http://localhost:8080                  |
| Boîte mail de test (Mailpit) | http://localhost:8025                  |
| PostgreSQL                   | interne au réseau Compose (non exposé) |

Suivi des journaux :

```bash
docker compose logs -f app
```

Arrêt :

```bash
docker compose down          # conserve les données PostgreSQL
docker compose down -v       # supprime aussi le volume de données
```

Mise à jour après modification du code :

```bash
docker compose up -d --build
```

## 3. Lancement de l'image seule (sans PostgreSQL)

Le profil `dev` utilise la base H2 embarquée (données non persistantes) :

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e DOU_SCHOOL_ENCRYPTION_KEY="q8P+mZQYndKtoh+n3AXOVHvA2xtDhgK/Lyph1HogiTk=" \
  douschool:latest
```

Application : http://localhost:8080

## 4. Configuration

Toutes les valeurs sont surchargeables par variables d'environnement (fichier `.env` pour Compose) :

| Variable                                                                                       | Rôle                               | Défaut                                 |
| ---------------------------------------------------------------------------------------------- | ---------------------------------- | -------------------------------------- |
| `APP_PORT`                                                                                     | port publié de l'application       | `8080`                                 |
| `MAILPIT_UI_PORT`                                                                              | port de l'interface Mailpit        | `8025`                                 |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`                                            | base PostgreSQL                    | `GestionEcole`                         |
| `DOU_SCHOOL_ENCRYPTION_KEY`                                                                    | clé AES-256-GCM (32 octets Base64) | clé de développement                   |
| `JWT_SECRET`                                                                                   | secret JWT Base64 (production)     | secret du projet                       |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM`, `MAIL_BASE_URL` | messagerie                         | Mailpit local                          |
| `SMS_ENABLED`, `SMS_PROVIDER`, `SMS_API_URL`, `SMS_API_TOKEN`, `SMS_SENDER`                    | passerelle SMS                     | désactivé, provider `log`              |
| `RELANCE_AUTO_ENABLED`, `RELANCE_AUTO_CRON`                                                    | relances automatiques des impayés  | désactivé, lundi 8 h                   |
| `JAVA_OPTS`                                                                                    | options JVM                        | `-XX:MaxRAMPercentage=75 -XX:+UseG1GC` |

> **Important** : la clé `DOU_SCHOOL_ENCRYPTION_KEY` doit rester **stable**. La changer après avoir chiffré des données rend celles-ci illisibles. Sauvegardez-la séparément de la base.

Pour un vrai envoi d'e-mails, remplacez les variables `MAIL_*` par celles de votre fournisseur SMTP (Gmail, OVH, Brevo…) ; avec Gmail, utilisez un mot de passe d'application et `MAIL_SMTP_AUTH=true`, `MAIL_SMTP_STARTTLS=true`, `MAIL_PORT=587`.

Les SMS sont désactivés par défaut. Pour les activer avec une passerelle HTTP générique, renseignez `SMS_ENABLED=true`, `SMS_PROVIDER=http`, `SMS_API_URL`, `SMS_API_TOKEN` et `SMS_SENDER`. La passerelle reçoit un JSON `{ "to": "...", "message": "...", "sender": "..." }`. Le mode `SMS_PROVIDER=log` trace les messages dans les journaux sans envoi réel. Les numéros sénégalais à neuf chiffres sont automatiquement normalisés en `+221...`.

## 5. Données et sauvegarde

- Les données PostgreSQL sont conservées dans le volume Docker `postgres-data`.
- Sauvegarde :

```bash
docker compose exec postgres pg_dump -U GestionEcole GestionEcole > sauvegarde.sql
```

- Restauration :

```bash
docker compose exec -T postgres psql -U GestionEcole GestionEcole < sauvegarde.sql
```

## 6. Vérifications et dépannage

- Santé de l'application : `curl http://localhost:8080/management/health`
- État des conteneurs : `docker compose ps`
- Journaux : `docker compose logs app` (ou `docker compose logs -f app`)
- Le démon Docker doit être démarré : `docker info` doit répondre.
- Si le port 8080 est occupé, changez `APP_PORT` dans `.env`.

## 7. Comptes de test

| Profil         | Identifiant         | Mot de passe |
| -------------- | ------------------- | ------------ |
| Administrateur | `admin`             | `admin`      |
| Direction      | `direction`         | `Passer123`  |
| Professeur     | `professeur`        | `professeur` |
| Élève          | `eleve`             | `eleve`      |
| Parent         | numéro à 9 chiffres | `Passer123`  |

> Ces comptes proviennent des données de démonstration. En production, créez vos propres comptes et désactivez les comptes de test.
>
> Depuis le durcissement de la sécurité, les comptes autres que `admin` qui utilisent encore le mot de passe initial sont invités à le changer dès la première connexion ; le compte `admin` reste l'accès de secours. Après cinq échecs, un compte est bloqué temporairement pendant quinze minutes, puis se débloque automatiquement.
>
> Le nouveau mot de passe doit comporter au moins **douze caractères**, dont une lettre et un chiffre, sans reprendre l'identifiant, le prénom ou le nom du compte. Les mots de passe courants et les trois derniers mots de passe utilisés sont refusés.

## 8. Déploiement sur une autre machine

Trois méthodes sont possibles selon que la machine cible dispose ou non des sources.

### Option A — Depuis les sources (recommandé)

Prérequis : Docker (Engine ou Desktop) et Git. Aucun besoin d'installer Java ou Node : la compilation se fait dans l'image.

```bash
git clone -b ecole/jour3 https://github.com/BoyeDou/GestionEcole.git
cd GestionEcole
copy .env.example .env
# Adapter .env : mots de passe PostgreSQL, ports, clé AES, messagerie
docker compose up -d --build
```

Accès : `http://<adresse-ip-de-la-machine>:8080`

### Option B — Transférer l'image déjà construite

Sur la machine d'origine :

```bash
docker save douschool:latest -o douschool.tar
```

Copier sur la machine cible : `douschool.tar`, `docker-compose.yml` et `.env`.
Puis :

```bash
docker load -i douschool.tar
docker compose up -d --no-build
```

> L'image construite ici est en architecture **amd64**. Sur une machine ARM (Mac Apple Silicon), préférer l'option A (reconstruction locale) ou construire avec `docker buildx build --platform linux/amd64`.

### Option C — Passer par un registre (Docker Hub, GitHub Container Registry…)

Sur la machine d'origine :

```bash
docker tag douschool:latest moncompte/douschool:1.0
docker login
docker push moncompte/douschool:1.0
```

Sur la machine cible, récupérer l'image et lancer la pile :

```bash
docker pull moncompte/douschool:1.0
docker compose up -d --no-build
```

Adapter le champ `image:` du fichier `docker-compose.yml` si nécessaire.

### Accès depuis le réseau

- Ouvrir le port **8080** (application) et, si besoin, **8025** (Mailpit) dans le pare-feu de la machine cible.
- Depuis un autre poste : `http://<adresse-ip>:8080`.
- Pour que les liens des e-mails soient corrects, définir `MAIL_BASE_URL` avec l'URL publique réelle (ex. `http://192.168.1.20:8080`).

### Données et première connexion

- Les données PostgreSQL sont stockées dans le volume `postgres-data` : elles survivent aux redémarrages et aux mises à jour de l'image.
- Pour repartir d'une base vierge : `docker compose down -v` puis `docker compose up -d`.
- Première connexion : `admin` / `admin`, puis changer le mot de passe (l'adresse de récupération est obligatoire) et créer les comptes réels.
