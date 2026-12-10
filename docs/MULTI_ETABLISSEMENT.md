# Multi-établissement (phases 0 à 4)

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

| Élément                | Détail                                                             |
| ---------------------- | ------------------------------------------------------------------ |
| Entité `Etablissement` | code unique, nom, adresse, téléphone, email, logo, actif           |
| École par défaut       | `DOUSCHOOL` / « Dou School », identifiant 1                        |
| Contexte               | `TenantContext` (ThreadLocal) alimenté par `TenantFilter`          |
| JWT                    | claim `etablissementId`                                            |
| Endpoint courant       | `GET /api/etablissements/current`                                  |
| Super-admin            | `ROLE_SUPER_ADMIN`, liste des écoles, en-tête `X-Etablissement-Id` |
| Backfill               | données existantes rattachées à l'école 1                          |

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

### Phase 4 — sélecteur, branding et comptes publics

- La barre de navigation affiche le nom de l'école courante.
- Un sélecteur permet au seul `ROLE_SUPER_ADMIN` de basculer d'école ; le choix
  est conservé dans `localStorage` et envoyé par l'en-tête `X-Etablissement-Id`.
- L'intercepteur Angular n'ajoute pas cet en-tête aux appels `/api/authenticate`
  et `/api/account` : le compte reste celui de l'utilisateur connecté.
- La réinitialisation de mot de passe accepte un code d'établissement optionnel,
  ce qui lève l'ambiguïté quand un même e-mail existe dans deux écoles.
- Les liens publics d'activation et de réinitialisation sont résolus sans filtre
  de tenant (la clé est globalement unique), puis le contexte est positionné sur
  l'école du compte avant l'écriture.
- L'endpoint `POST /api/account/reset-password/init` accepte le paramètre
  `etablissementCode` ; sans lui, la recherche reste compatible et parcourt
  toutes les écoles.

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

La phase 4 n'ajoute pas de changelog : elle ne modifie pas le schéma.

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
- Les flux publics (activation, réinitialisation) utilisent des requêtes
  natives non filtrées uniquement pour retrouver la clé, puis restaurent le
  contexte de l'école du compte.

## Interfaces

- `EtablissementService` charge l'école courante et, pour un super-admin, la
  liste des écoles actives.
- `tenantInterceptor` ajoute `X-Etablissement-Id` à partir du choix mémorisé,
  sauf sur les appels d'authentification et de compte.
- La navbar affiche le nom de l'école et le sélecteur super-admin.
- L'écran de réinitialisation propose un code d'établissement optionnel.
- L'écran **Administration → Établissements** (super-admin) permet de créer,
  renommer, renseigner les coordonnées et activer/désactiver une école.
  L'API correspondante est `/api/admin/etablissements` (`GET`, `POST`, `PUT`).

## Règles d'administration

- Le code est normalisé en majuscules et reste unique, sans tenir compte de la
  casse ; un doublon renvoie `400`.
- La désactivation est l'archivage logique : aucune suppression physique. Une
  école inactive disparaît du sélecteur et ses utilisateurs ne peuvent plus se
  connecter ; ses données sont conservées.
- L'école par défaut (`DOUSCHOOL`, id 1) ne peut pas être désactivée afin de
  garantir un accès de secours.
- Un nouvel établissement n'a pas encore de compte : le super-admin le
  sélectionne, puis crée son administrateur depuis **Comptes**.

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
- `MultiTenantPasswordResetIT` : réinitialisation par code, recherche sans code
  et activation d'un compte d'une autre école.
- `AdminEtablissementResourceIT` : création, renommage, code en double,
  désactivation et blocage des connexions, protection de l'école par défaut,
  refus d'un utilisateur ordinaire.
- Frontend : `EtablissementService`, `tenantInterceptor`, écran d'administration
  des écoles, page de réinitialisation (code optionnel).
- E2E : `multi-ecoles.spec.ts` (école courante et sélecteur super-admin),
  `etablissements.spec.ts` (création, renommage, désactivation).

## Limites

- Les téléphones parents restent globalement uniques.
- Les QR des PDF utilisent le nouveau format, mais les anciens restent acceptés
  pour l'école 1.
- Sans code d'établissement, la réinitialisation prend le premier compte trouvé
  quand un même e-mail existe dans plusieurs écoles ; le code lève l'ambiguïté.
- Les sauvegardes restent globales.
- Caddy doit être configuré en wildcard pour le login par sous-domaine réel.
