# Schéma relationnel — Dou School (GestionEcole)

Le script SQL complet se trouve dans [`schema_relationnel.sql`](schema_relationnel.sql).
Il est dérivé du modèle JDL (`ecole.jdl`) et des changelogs Liquibase générés.

## Tables

### Socle sécurité (JHipster)

| Table                | Rôle                                               |
| -------------------- | -------------------------------------------------- |
| `jhi_user`           | Comptes (login, hash du mot de passe, activation…) |
| `jhi_authority`      | Rôles applicatifs (`ROLE_ADMIN`, `ROLE_USER`)      |
| `jhi_user_authority` | Association N-N comptes ↔ rôles applicatifs        |

### Domaine scolaire

| Table            | Colonnes (hors `id`)                                                                                       |
| ---------------- | ---------------------------------------------------------------------------------------------------------- |
| `role`           | `nomrole` (NOT NULL)                                                                                       |
| `utilisateur`    | `prenom` (NOT NULL), `nom` (NOT NULL), `email` (NOT NULL), `telephone`, `motdepasse` (NOT NULL), `role_id` |
| `enseignant`     | `specialite`, `grade`, `utilisateur_id`                                                                    |
| `matiere`        | `nommatiere` (NOT NULL), `coefficient`, `enseignant_id`                                                    |
| `classe`         | `nomclasse` (NOT NULL), `niveau`, `matiere_id`, `note_id`, `inscription_id`                                |
| `eleve`          | `matricule` (NOT NULL), `sexe`, `datnaiss`, `adresse`                                                      |
| `inscription`    | `dateinscription` (NOT NULL), `eleve_id`                                                                   |
| `note`           | `valeur` (NOT NULL), `typenote`, `datenote`, `semestre`, `eleve_id`                                        |
| `bulletin`       | `semestre`, `moyenne`, `rang`, `appreciation`, `eleve_id`                                                  |
| `paiement`       | `montant` (NOT NULL), `datepaiement` (NOT NULL), `modepaiement`, `libelle`, `eleve_id`                     |
| `annee_scolaire` | `datedebut` (NOT NULL), `datefin` (NOT NULL), `libelle`, `bulletin_id`, `paiement_id`, `absence_id`        |
| `absence`        | `dateabsence` (NOT NULL), `motif`, `nbrheures`, `eleve_id`                                                 |

Toutes les clés primaires sont de type `BIGINT` et alimentées par la séquence
`sequence_generator` (stratégie JHipster/Hibernate).

## Relations (clés étrangères)

| Relation                                   | Contrainte                                                  |
| ------------------------------------------ | ----------------------------------------------------------- |
| `jhi_user` 1 — N `jhi_user_authority`      | `fk_user_id`                                                |
| `jhi_authority` 1 — N `jhi_user_authority` | `fk_authority_name`                                         |
| `role` 1 — N `utilisateur`                 | `fk_utilisateur__role_id` (FK côté `utilisateur`)           |
| `utilisateur` 1 — N `enseignant`           | `fk_enseignant__utilisateur_id` (FK côté `enseignant`)      |
| `enseignant` 1 — N `matiere`               | `fk_matiere__enseignant_id` (FK côté `matiere`)             |
| `matiere` 1 — N `classe`                   | `fk_classe__matiere_id` (FK côté `classe`)                  |
| `eleve` 1 — N `inscription`                | `fk_inscription__eleve_id` (FK côté `inscription`)          |
| `eleve` 1 — N `note`                       | `fk_note__eleve_id` (FK côté `note`)                        |
| `eleve` 1 — N `bulletin`                   | `fk_bulletin__eleve_id` (FK côté `bulletin`)                |
| `eleve` 1 — N `paiement`                   | `fk_paiement__eleve_id` (FK côté `paiement`)                |
| `eleve` 1 — N `absence`                    | `fk_absence__eleve_id` (FK côté `absence`)                  |
| `classe` 1 — N `note`                      | `fk_classe__note_id` (FK côté `classe`)                     |
| `classe` 1 — N `inscription`               | `fk_classe__inscription_id` (FK côté `classe`)              |
| `bulletin` — `annee_scolaire`              | `fk_annee_scolaire__bulletin_id` (FK côté `annee_scolaire`) |
| `paiement` — `annee_scolaire`              | `fk_annee_scolaire__paiement_id` (FK côté `annee_scolaire`) |
| `absence` — `annee_scolaire`               | `fk_annee_scolaire__absence_id` (FK côté `annee_scolaire`)  |

> Remarque : pour `note <-> classe`, `inscription <-> classe`, `bulletin/paiement/absence <-> annee_scolaire`,
> la clé étrangère est portée par la table de droite (mapping généré par JHipster à partir du JDL).

## Diagramme entité-association

```mermaid
erDiagram
    ROLE ||--o{ UTILISATEUR : "possede"
    UTILISATEUR ||--o{ ENSEIGNANT : "compte de"
    ENSEIGNANT ||--o{ MATIERE : "enseigne"
    MATIERE ||--o{ CLASSE : "proposes dans"
    CLASSE ||--o{ INSCRIPTION : "regroupe"
    CLASSE ||--o{ NOTE : "evaluees dans"
    ELEVE ||--o{ INSCRIPTION : "s'inscrit"
    ELEVE ||--o{ NOTE : "obtient"
    ELEVE ||--o{ BULLETIN : "recoit"
    ELEVE ||--o{ PAIEMENT : "regle"
    ELEVE ||--o{ ABSENCE : "cumule"
    ANNEE_SCOLAIRE ||--o{ BULLETIN : "caracterise"
    ANNEE_SCOLAIRE ||--o{ PAIEMENT : "encadre"
    ANNEE_SCOLAIRE ||--o{ ABSENCE : "situe"

    ROLE {
        bigint id PK
        varchar nomrole
    }
    UTILISATEUR {
        bigint id PK
        varchar prenom
        varchar nom
        varchar email
        varchar telephone
        varchar motdepasse
        bigint role_id FK
    }
    ENSEIGNANT {
        bigint id PK
        varchar specialite
        varchar grade
        bigint utilisateur_id FK
    }
    MATIERE {
        bigint id PK
        varchar nommatiere
        integer coefficient
        bigint enseignant_id FK
    }
    CLASSE {
        bigint id PK
        varchar nomclasse
        varchar niveau
        bigint matiere_id FK
        bigint note_id FK
        bigint inscription_id FK
    }
    ELEVE {
        bigint id PK
        varchar matricule
        varchar sexe
        date datnaiss
        varchar adresse
    }
    INSCRIPTION {
        bigint id PK
        date dateinscription
        bigint eleve_id FK
    }
    NOTE {
        bigint id PK
        double valeur
        varchar typenote
        date datenote
        integer semestre
        bigint eleve_id FK
    }
    BULLETIN {
        bigint id PK
        integer semestre
        double moyenne
        integer rang
        varchar appreciation
        bigint eleve_id FK
    }
    PAIEMENT {
        bigint id PK
        double montant
        date datepaiement
        varchar modepaiement
        varchar libelle
        bigint eleve_id FK
    }
    ABSENCE {
        bigint id PK
        date dateabsence
        varchar motif
        integer nbrheures
        bigint eleve_id FK
    }
    ANNEE_SCOLAIRE {
        bigint id PK
        date datedebut
        date datefin
        varchar libelle
        bigint bulletin_id FK
        bigint paiement_id FK
        bigint absence_id FK
    }
    JHI_USER {
        bigint id PK
        varchar50 login
        varchar60 password_hash
        boolean activated
    }
    JHI_AUTHORITY {
        varchar50 name PK
    }
    JHI_USER_AUTHORITY {
        bigint user_id PK, FK
        varchar50 authority_name PK, FK
    }
```
