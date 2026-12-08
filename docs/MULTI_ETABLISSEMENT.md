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
| Rattachement utilisateur | `jhi_user.etablissement_id` + relation `User.etablissement`                                     |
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

## Migration

Deux changelogs :

1. `20261208120000_etablissement.xml` : table, école par défaut, colonnes
   socles, `ROLE_SUPER_ADMIN` ;
2. `20261208130000_etablissement_phase1.xml` : colonnes des entités de la
   phase 1, valeurs par défaut, clés étrangères, index composites, backfill et
   contraintes de non-nullité.

Les données existantes sont rattachées à l'école 1.

## Sécurité

- Le jeton JWT porte `etablissementId` pour un utilisateur rattaché.
- `TenantFilter` place cet identifiant dans `TenantContext` puis nettoie le
  contexte dans un `finally`.
- `@TenantId` active le filtrage Hibernate pour les entités de la phase 1.
- Un super-administrateur sans établissement utilise actuellement l'école 1 ;
  le mode multi-écoles super-admin sera traité en phase 3.
- Les endpoints publics (QR) utilisent l'école 1 par défaut ; les jetons
  multi-écoles seront enrichis en phase 2/3.

## Suite

| Phase | Contenu                                                                                        |
| ----- | ---------------------------------------------------------------------------------------------- |
| 2     | Utilisateurs, parents, enseignants, messagerie, annonces, notifications, audit, pièces jointes |
| 3     | Login par école/sous-domaine, sélecteur super-admin, branding, onboarding                      |
| 4     | Migration des données, sauvegardes par école, tests de charge, documentation finale            |

## Tests

- `TenantContextTest` : set/get/require/clear.
- `EtablissementResourceIT` : école par défaut, claim `etablissementId`,
  endpoint `/api/etablissements/current`.
- `MultiTenantIsolationIT` : un élève/une classe créés dans l'école A sont
  invisibles pour l'école B, et inversement.

## Limites

- Les utilisateurs, parents, enseignants, annonces, messages, notifications,
  pièces jointes et audit ne sont pas encore filtrés (phase 2).
- Le login par école et le super-admin multi-écoles restent à faire (phase 3).
- Les QR codes d'autres écoles que l'école par défaut ne sont pas encore
  résolus par tenant (phase 2/3).
- Les sauvegardes restent globales.
