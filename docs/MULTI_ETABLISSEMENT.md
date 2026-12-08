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
lourdes. Le choix définitif doit être pris avant la phase 1.

## Ce qui est implémenté

| Élément | Détail |
|---|---|
| Entité `Etablissement` | code unique, nom, adresse, téléphone, email, logo, actif |
| École par défaut | `DOUSCHOOL` / « Dou School », identifiant 1 |
| Rattachement utilisateur | `jhi_user.etablissement_id` + relation `User.etablissement` |
| Tables socles | `eleve`, `classe`, `annee_scolaire`, `annonce`, `audit_event` préparées avec `etablissement_id` |
| Contexte | `TenantContext` (ThreadLocal) alimenté par `TenantFilter` |
| JWT | claim `etablissementId` ajouté au jeton |
| Autorité | `ROLE_SUPER_ADMIN` créée (non attribuée automatiquement) |
| Endpoint | `GET /api/etablissements/current` |
| Backfill | toutes les données existantes rattachées à l'école 1 |

## Migration

Le changelog `20261208120000_etablissement.xml` :

1. crée la séquence et la table `etablissement` ;
2. insère l'école par défaut ;
3. ajoute les colonnes `etablissement_id`, les clés étrangères et les index ;
4. rattache les données existantes à l'école 1 ;
5. ajoute `ROLE_SUPER_ADMIN`.

Les colonnes restent **nullable** pendant la phase 0 : les services existants
continuent de fonctionner sans être modifiés. La phase 1 les rendra obligatoires
après avoir mis à jour tous les points de création.

## Sécurité

- Le jeton JWT porte `etablissementId` pour un utilisateur rattaché.
- `TenantFilter` place cet identifiant dans `TenantContext` puis nettoie le
  contexte dans un `finally`.
- Un super-administrateur sans établissement n'a pas de contexte : l'endpoint
  courant renvoie 404.
- Le filtrage automatique des requêtes Hibernate n'est **pas encore activé** :
  la phase 0 ne doit pas être exposée à plusieurs écoles réelles.

## Suite

| Phase | Contenu |
|---|---|
| 1 | Filtrage Hibernate/repositories, contraintes composites, élèves, classes, inscriptions, notes, bulletins, paiements, absences, emplois du temps |
| 2 | Utilisateurs, parents, enseignants, messagerie, annonces, notifications, audit, pièces jointes |
| 3 | Login par école/sous-domaine, sélecteur super-admin, branding, onboarding |
| 4 | Migration des données, tests d'isolation, sauvegardes par école, documentation |

## Tests de la phase 0

- `TenantContextTest` : set/get/require/clear.
- `EtablissementResourceIT` : école par défaut, claim `etablissementId`,
  endpoint `/api/etablissements/current`.

## Limites

- Pas encore d'isolation automatique : une requête peut toujours lire les
  données d'une autre école si elle connaît l'identifiant.
- Pas encore de sélection d'école à la connexion.
- Les autres tables seront rattachées en phase 1 et 2.
- Les sauvegardes restent globales.
