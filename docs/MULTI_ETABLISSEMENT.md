# Multi-établissement (phases 0 à 3)

Branche : `multi-écoles`.

## Objectif

Héberger plusieurs écoles dans une même plateforme avec isolation des données,
connexion par établissement et administration centrale.

## Décision d'architecture

Le choix retenu est le **schéma partagé avec `etablissement_id`** :

- une seule base et une seule instance ;
- filtrage automatique par établissement via Hibernate `@TenantId` ;
- un `ROLE_SUPER_ADMIN` pour administrer la plateforme ;
- un utilisateur rattaché à un établissement.

L'alternative **un schéma PostgreSQL par école** offrirait une isolation plus
forte et des sauvegardes par école, au prix d'une exploitation plus lourde.
Elle reste possible si l'isolation devient une exigence réglementaire.

## Ce qui est implémenté

| Élément | Détail |
|---|---|
| Entité `Etablissement` | code unique, nom, adresse, téléphone, email, logo, actif |
| École par défaut | `DOUSCHOOL` / « Dou School », identifiant 1 |
| Contexte | `TenantContext` (ThreadLocal) alimenté par `TenantFilter` |
| JWT | claim `etablissementId` |
| Endpoint courant | `GET /api/etablissements/current` |
| Super-admin | `ROLE_SUPER_ADMIN`, liste des écoles, en-tête `X-Etablissement-Id` |
| Backfill | données existantes rattachées à l'école 1 |

### Phase 1 — entités socles

`Eleve`, `Classe`, `AnneeScolaire`, `Matiere`, `Inscription`, `Note`,
`Bulletin`, `Paiement`, `Absence` et `EmploiDuTemps` utilisent `@TenantId`.

- Hibernate filtre les lectures, `findById` et collections par établissement.
- Le champ `etablissementId` est renseigné automatiquement à la création.
- Le cache de second niveau encode l'établissement dans sa clé.
- Les colonnes sont non nulles et indexées.

### Phase 2 — comptes, tiers et communication

`User`, `Parent`, `Enseignant`, `Annonce`, `Notification`, `Conversation`,
`Message`, `Contact`, `MessageAttachment` et `AuditEvent` utilisent `@TenantId`.

- La connexion accepte un `etablissementCode` (ou le sous-domaine).
- L'audit asynchrone capture et restaure l'établissement de l'appelant.
- `Conversation.cle` devient unique par établissement.
- Les associations inter-écoles sont bloquées par le filtre Hibernate.

### Phase 3 — administration et QR multi-écoles

- `ROLE_SUPER_ADMIN` est attribué à l'administrateur technique.
- `GET /api/etablissements` liste les écoles actives (super-admin seulement).
- Un super-admin peut changer d'école avec l'en-tête
  `X-Etablissement-Id` ; les autres utilisateurs ne peuvent pas l'utiliser.
- Les logins et e-mails sont uniques **par établissement**.
- Le login accepte le code d'établissement ou le sous-domaine.
- Les QR de reçus et bulletins incluent l'établissement
  (`RECU|etablissement|id`, `BULLETIN|etablissement|eleve|semestre|moyenne`).
  Les anciens jetons restent acceptés et utilisent l'école 1.

## Migration

Quatre changelogs :

1. `20261208120000_etablissement.xml` : table, école par défaut, colonnes
   socles, `ROLE_SUPER_ADMIN` ;
2. `20261208130000_etablissement_phase1.xml` : entités socles, index, backfill
   et non-nullité ;
3. `20261208140000_etablissement_phase2.xml` : comptes, tiers, annonces, audit
   et messagerie ;
4. `20261208150000_etablissement_phase3.xml` : unicité des comptes par école et
   attribution du rôle super-admin.

Les données existantes sont rattachées à l'école 1.

## Sécurité

- Le JWT porte `etablissementId` ; `TenantFilter` nettoie le contexte dans un
  `finally`.
- `@TenantId` filtre les entités des phases 1 et 2.
- L'en-tête de bascule `X-Etablissement-Id` est réservé au `ROLE_SUPER_ADMIN`.
- Les endpoints publics QR lisent l'établissement dans le jeton signé et
  positionnent le contexte avant la lecture.
- Le cache Spring `usersByLogin` a été retiré : il ne tenait pas compte du
  tenant et pouvait renvoyer l'utilisateur d'une autre école.

## Suite

| Phase | Contenu |
|---|---|
| 4 | Sélecteur d'école et branding dans l'interface, réinitialisation de mot de passe par école, QR multi-écoles des PDF, tests de charge et documentation finale |

## Tests

- `TenantContextTest` : set/get/require/clear.
- `EtablissementResourceIT` : école par défaut, claim JWT, endpoint courant.
- `MultiTenantIsolationIT` : élèves et classes isolés.
- `MultiTenantPhase2IT` : comptes, tiers, annonces, notifications, messagerie
  et audit isolés.
- `MultiTenantLoginIT` : connexion par code, même login dans deux écoles.
- `SuperAdminIT` : liste des écoles, bascule par en-tête, refus pour un
  utilisateur ordinaire.
- `MultiTenantQrIT` : vérification d'un reçu d'une autre école.

## Limites

- Le sélecteur d'école et le branding ne sont pas encore dans l'interface.
- La réinitialisation de mot de passe et l'activation par e-mail utilisent
  encore l'école par défaut.
- Les téléphones parents restent globalement uniques.
- Les QR des PDF utilisent le nouveau format, mais les anciens restent acceptés
  pour l'école 1.
- Les sauvegardes restent globales.
- Caddy doit être configuré en wildcard pour le login par sous-domaine réel.
