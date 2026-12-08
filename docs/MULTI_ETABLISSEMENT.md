# Multi-établissement — Phase 0

Branche : `multi-écoles`.

## Objectif

Poser les fondations permettant d'héberger plusieurs écoles dans une même
plateforme, sans encore activer l'isolation complète des données. La phase 0
prépare le modèle, l'école par défaut, le contexte de requête et le jeton JWT.

## Décision d'architecture (à confirmer)

L'approche recommandée est le **schéma partagé avec `etablissement_id`** :

- une seule base et une seule instance ;
- filtrage automatique par établissement dans les couches repository/service ;
- un `ROLE_SUPER_ADMIN` pour administrer la plateforme ;
- un utilisateur rattaché à un établissement dans le MVP.

L'alternative **un schéma PostgreSQL par école** offre une isolation plus forte
et des sauvegardes par école, au prix de migrations et d'une exploitation plus
lourdes. La phase 1 met en œuvre le **schéma partagé** ; le passage à un schéma
par école reste possible si l'isolation devient une exigence réglementaire.

## Ce qui est implémenté

| Élément                  | Détail                                                                                          |
| ------------------------ | ----------------------------------------------------------------------------------------------- |
| Entité `Etablissement`   | code unique, nom, adresse, téléphone, email, logo, actif                                        |
| École par défaut         | `DOUSCHOOL` / « Dou School », identifiant 1                                                     |
| Rattachement utilisateur | `jhi_user.etablissement_id` + `@TenantId` sur `User`                                            |
| Tables socles            | `eleve`, `classe`, `annee_scolaire`, `annonce`, `audit_event` préparées avec `etablissement_id` |
| Contexte                 | `TenantContext` (ThreadLocal) alimenté par `TenantFilter`                                       |
| JWT                      | claim `etablissementId` ajouté au jeton                                                         |
| Autorité                 | `ROLE_SUPER_ADMIN` créée (non attribuée automatiquement)                                        |
| Endpoint                 | `GET /api/etablissements/current`                                                               |
| Backfill                 | toutes les données existantes rattachées à l'école 1                                            |

### Phase 1 — isolation des entités socles

| Entité          | Isolation                        |
| --------------- | -------------------------------- |
| `Eleve`         | `@TenantId` + filtre automatique |
| `Classe`        | `@TenantId`                      |
| `AnneeScolaire` | `@TenantId`                      |
| `Matiere`       | `@TenantId`                      |
| `Inscription`   | `@TenantId`                      |
| `Note`          | `@TenantId`                      |
| `Bulletin`      | `@TenantId`                      |
| `Paiement`      | `@TenantId`                      |
| `Absence`       | `@TenantId`                      |
| `EmploiDuTemps` | `@TenantId`                      |

- Hibernate filtre automatiquement les lectures, les `findById` et les
  collections par établissement.
- Le champ `etablissementId` est renseigné automatiquement à la création.
- Le cache de second niveau encode l'établissement dans sa clé.
- Les colonnes sont non nulles et disposent d'index composites
  `(etablissement_id, ...)` pour les requêtes fréquentes.
- Le resolver `TenantIdentifierResolver` retombe sur l'école 1 lorsqu'aucun
  contexte n'est présent (appels publics, tests, tâches système).

### Phase 2 — comptes, tiers, annonces, notifications, audit et messagerie

| Entité | Isolation |
|---|---|
| `User` | `@TenantId` |
| `Parent` | `@TenantId` |
| `Enseignant` | `@TenantId` |
| `Annonce` | `@TenantId` |
| `Notification` | `@TenantId` |
| `Conversation` | `@TenantId`, clé unique `(etablissement_id, cle)` |
| `Message` | `@TenantId` |
| `Contact` | `@TenantId` |
| `MessageAttachment` | `@TenantId` |
| `AuditEvent` | `@TenantId` |

- La connexion accepte un champ `etablissementCode` (facultatif, `DOUSCHOOL`
  par défaut). Le contexte est posé avant l'authentification, ce qui permet à
  Hibernate de retrouver l'utilisateur dans la bonne école.
- `AuditService` capture l'établissement de l'appelant et le restaure dans le
  thread d'écriture asynchrone.
- Les pièces jointes et les messages sont filtrés par établissement ; une
  association inter-écoles déclenche une `EntityFilterException`.

## Migration

Trois changelogs :

1. `20261208120000_etablissement.xml` : table, école par défaut, colonnes
   socles, `ROLE_SUPER_ADMIN` ;
2. `20261208130000_etablissement_phase1.xml` : colonnes des entités de la
   phase 1, valeurs par défaut, clés étrangères, index composites, backfill et
   contraintes de non-nullité ;
3. `20261208140000_etablissement_phase2.xml` : comptes, parents, enseignants,
   notifications, annonces, audit, messagerie, clé de conversation composite,
   index et non-nullité.

Les données existantes sont rattachées à l'école 1.

## Sécurité

- Le jeton JWT porte `etablissementId` pour un utilisateur rattaché.
- `TenantFilter` place cet identifiant dans `TenantContext` puis nettoie le
  contexte dans un `finally`.
- `@TenantId` active le filtrage Hibernate pour les entités des phases 1 et 2.
- La connexion par code d'établissement est opérationnelle côté API et
  interface ; le sous-domaine et le sélecteur super-admin restent en phase 3.
- Un super-administrateur sans établissement utilise actuellement l'école 1 ;
  le mode multi-écoles super-admin sera traité en phase 3.
- Les endpoints publics (QR) utilisent l'école 1 par défaut ; les jetons
  multi-écoles seront enrichis en phase 3.

## Suite

| Phase | Contenu |
|---|---|
| 3 | Login par sous-domaine, sélecteur super-admin, branding, onboarding, unicité des logins/téléphones par école |
| 4 | Migration des données, sauvegardes par école, tests de charge, documentation finale |

## Tests

- `TenantContextTest` : set/get/require/clear.
- `EtablissementResourceIT` : école par défaut, claim `etablissementId`,
  endpoint `/api/etablissements/current`.
- `MultiTenantIsolationIT` : élèves et classes isolés entre deux écoles.
- `MultiTenantPhase2IT` : comptes, parents, enseignants, annonces,
  notifications, messagerie, contacts et audit isolés.
- `MultiTenantLoginIT` : connexion par code d'établissement, refus sans code
  pour un compte d'une autre école.

## Limites

- Les logins et e-mails restent globalement uniques ; l'unicité par école sera
  traitée en phase 3 avec le sous-domaine.
- Les téléphones parents et les clés de conversation restent partiellement
  contraints globalement.
- Le super-admin multi-écoles et les QR des autres écoles restent en phase 3.
- Les sauvegardes restent globales.
