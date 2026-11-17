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
| `JAVA_OPTS`                                                                                    | options JVM                        | `-XX:MaxRAMPercentage=75 -XX:+UseG1GC` |

> **Important** : la clé `DOU_SCHOOL_ENCRYPTION_KEY` doit rester **stable**. La changer après avoir chiffré des données rend celles-ci illisibles. Sauvegardez-la séparément de la base.

Pour un vrai envoi d'e-mails, remplacez les variables `MAIL_*` par celles de votre fournisseur SMTP (Gmail, OVH, Brevo…) ; avec Gmail, utilisez un mot de passe d'application et `MAIL_SMTP_AUTH=true`, `MAIL_SMTP_STARTTLS=true`, `MAIL_PORT=587`.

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
