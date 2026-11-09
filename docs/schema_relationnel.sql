-- =====================================================================
-- Schema relationnel SQL - Dou School (application GestionEcole)
-- =====================================================================
-- Source du modele : ecole.jdl (+ changelogs Liquibase generes)
-- SGBD cible        : PostgreSQL / H2 (les deux syntaxes sont compatibles)
--
-- Regles de nommage :
--   * cle primaire           : id  (BIGINT, generee par la sequence sequence_generator)
--   * cles etrangeres        : <table_referencee>_id
--   * contraintes FK         : fk_<table>__<colonne>
-- =====================================================================

-- ---------------------------------------------------------------------
-- 0. Sequence globale des cles primaires (strategie JHipster/Hibernate)
-- ---------------------------------------------------------------------
CREATE SEQUENCE sequence_generator START WITH 1050 INCREMENT BY 50;

-- ---------------------------------------------------------------------
-- 1. Tables de securite / gestion des comptes (socle JHipster)
-- ---------------------------------------------------------------------
CREATE TABLE jhi_user (
    id                  BIGINT        NOT NULL,
    login               VARCHAR(50)   NOT NULL,
    password_hash       VARCHAR(60)   NOT NULL,
    first_name          VARCHAR(50),
    last_name           VARCHAR(50),
    email               VARCHAR(191),
    image_url           VARCHAR(256),
    activated           BOOLEAN       NOT NULL DEFAULT FALSE,
    lang_key            VARCHAR(10),
    activation_key      VARCHAR(20),
    reset_key           VARCHAR(20),
    created_by          VARCHAR(50)   NOT NULL,
    created_date        TIMESTAMP,
    reset_date          TIMESTAMP,
    last_modified_by    VARCHAR(50),
    last_modified_date  TIMESTAMP,
    CONSTRAINT pk_jhi_user PRIMARY KEY (id)
);

CREATE TABLE jhi_authority (
    name  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_jhi_authority PRIMARY KEY (name)
);

CREATE TABLE jhi_user_authority (
    user_id         BIGINT       NOT NULL,
    authority_name  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_jhi_user_authority PRIMARY KEY (user_id, authority_name)
);

-- ---------------------------------------------------------------------
-- 2. Tables applicatives (entites du modele ecole.jdl)
-- ---------------------------------------------------------------------

-- Profil de role applicatif (ex. ADMIN, ENSEIGNANT, ELEVE)
CREATE TABLE role (
    id       BIGINT        NOT NULL,
    nomrole  VARCHAR(255)  NOT NULL,
    CONSTRAINT pk_role PRIMARY KEY (id)
);

-- Personne gerant l'application / l'etablissement
CREATE TABLE utilisateur (
    id           BIGINT        NOT NULL,
    prenom       VARCHAR(255)  NOT NULL,
    nom          VARCHAR(255)  NOT NULL,
    email        VARCHAR(255)  NOT NULL,
    telephone    VARCHAR(255),
    motdepasse   VARCHAR(255)  NOT NULL,
    role_id      BIGINT,
    CONSTRAINT pk_utilisateur PRIMARY KEY (id)
);

-- Profil enseignant rattache a un utilisateur applicatif
CREATE TABLE enseignant (
    id              BIGINT        NOT NULL,
    specialite      VARCHAR(255),
    grade           VARCHAR(255),
    utilisateur_id  BIGINT,
    CONSTRAINT pk_enseignant PRIMARY KEY (id)
);

-- Discipline enseignee a l'ecole
CREATE TABLE matiere (
    id             BIGINT        NOT NULL,
    nommatiere     VARCHAR(255)  NOT NULL,
    coefficient    INTEGER,
    enseignant_id  BIGINT,
    CONSTRAINT pk_matiere PRIMARY KEY (id)
);

-- Groupe d'eleves d'un niveau donne
CREATE TABLE classe (
    id              BIGINT        NOT NULL,
    nomclasse       VARCHAR(255)  NOT NULL,
    niveau          VARCHAR(255),
    matiere_id      BIGINT,
    note_id         BIGINT,
    inscription_id  BIGINT,
    CONSTRAINT pk_classe PRIMARY KEY (id)
);

-- Dossier de l'eleve
CREATE TABLE eleve (
    id         BIGINT        NOT NULL,
    matricule  VARCHAR(255)  NOT NULL,
    sexe       VARCHAR(255),
    datnaiss   DATE,
    adresse    VARCHAR(255),
    CONSTRAINT pk_eleve PRIMARY KEY (id)
);

-- Adhesion d'un eleve a l'ecole (et a une classe)
CREATE TABLE inscription (
    id              BIGINT  NOT NULL,
    dateinscription  DATE    NOT NULL,
    eleve_id        BIGINT,
    CONSTRAINT pk_inscription PRIMARY KEY (id)
);

-- Note obtenue par un eleve
CREATE TABLE note (
    id         BIGINT         NOT NULL,
    valeur     DOUBLE PRECISION  NOT NULL,
    typenote   VARCHAR(255),
    datenote   DATE,
    semestre   INTEGER,
    eleve_id   BIGINT,
    CONSTRAINT pk_note PRIMARY KEY (id)
);

-- Bulletin de resultats d'un eleve
CREATE TABLE bulletin (
    id            BIGINT            NOT NULL,
    semestre      INTEGER,
    moyenne       DOUBLE PRECISION,
    rang          INTEGER,
    appreciation  VARCHAR(255),
    eleve_id      BIGINT,
    CONSTRAINT pk_bulletin PRIMARY KEY (id)
);

-- Reglement (frais de scolarite) effectue pour un eleve
CREATE TABLE paiement (
    id            BIGINT            NOT NULL,
    montant       DOUBLE PRECISION  NOT NULL,
    datepaiement  DATE              NOT NULL,
    modepaiement  VARCHAR(255),
    libelle       VARCHAR(255),
    eleve_id      BIGINT,
    CONSTRAINT pk_paiement PRIMARY KEY (id)
);

-- Annee academique de reference
CREATE TABLE annee_scolaire (
    id            BIGINT        NOT NULL,
    datedebut     DATE          NOT NULL,
    datefin       DATE          NOT NULL,
    libelle       VARCHAR(255),
    bulletin_id   BIGINT,
    paiement_id   BIGINT,
    absence_id    BIGINT,
    CONSTRAINT pk_annee_scolaire PRIMARY KEY (id)
);

-- Enregistrement des absences d'un eleve
CREATE TABLE absence (
    id           BIGINT        NOT NULL,
    dateabsence  DATE          NOT NULL,
    motif        VARCHAR(255),
    nbrheures    INTEGER,
    eleve_id     BIGINT,
    CONSTRAINT pk_absence PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------
-- 3. Clefs uniques
-- ---------------------------------------------------------------------
ALTER TABLE jhi_user
    ADD CONSTRAINT ux_user_login UNIQUE (login);

ALTER TABLE jhi_user
    ADD CONSTRAINT ux_user_email UNIQUE (email);

-- ---------------------------------------------------------------------
-- 4. Clefs etrangeres - securite
-- ---------------------------------------------------------------------
ALTER TABLE jhi_user_authority
    ADD CONSTRAINT fk_authority_name
    FOREIGN KEY (authority_name)
    REFERENCES jhi_authority (name);

ALTER TABLE jhi_user_authority
    ADD CONSTRAINT fk_user_id
    FOREIGN KEY (user_id)
    REFERENCES jhi_user (id);

-- ---------------------------------------------------------------------
-- 5. Clefs etrangeres - domaine scolaire
--    Un utilisateur (membre du personnel) possede un role applicatif
-- ---------------------------------------------------------------------
ALTER TABLE utilisateur
    ADD CONSTRAINT fk_utilisateur__role_id
    FOREIGN KEY (role_id)
    REFERENCES role (id);

-- Un enseignant est rattache a un utilisateur (compte applicatif)
ALTER TABLE enseignant
    ADD CONSTRAINT fk_enseignant__utilisateur_id
    FOREIGN KEY (utilisateur_id)
    REFERENCES utilisateur (id);

-- Une matiere est assuree par un enseignant
ALTER TABLE matiere
    ADD CONSTRAINT fk_matiere__enseignant_id
    FOREIGN KEY (enseignant_id)
    REFERENCES enseignant (id);

-- Une classe est associee a une matiere principale
ALTER TABLE classe
    ADD CONSTRAINT fk_classe__matiere_id
    FOREIGN KEY (matiere_id)
    REFERENCES matiere (id);

-- Une classe est associee a une note (schema genere : cote classe)
ALTER TABLE classe
    ADD CONSTRAINT fk_classe__note_id
    FOREIGN KEY (note_id)
    REFERENCES note (id);

-- Une classe est associee a une inscription (schema genere : cote classe)
ALTER TABLE classe
    ADD CONSTRAINT fk_classe__inscription_id
    FOREIGN KEY (inscription_id)
    REFERENCES inscription (id);

-- Une inscription concerne un eleve
ALTER TABLE inscription
    ADD CONSTRAINT fk_inscription__eleve_id
    FOREIGN KEY (eleve_id)
    REFERENCES eleve (id);

-- Une note est obtenue par un eleve
ALTER TABLE note
    ADD CONSTRAINT fk_note__eleve_id
    FOREIGN KEY (eleve_id)
    REFERENCES eleve (id);

-- Un bulletin est publie pour un eleve
ALTER TABLE bulletin
    ADD CONSTRAINT fk_bulletin__eleve_id
    FOREIGN KEY (eleve_id)
    REFERENCES eleve (id);

-- Un paiement est effectue pour un eleve
ALTER TABLE paiement
    ADD CONSTRAINT fk_paiement__eleve_id
    FOREIGN KEY (eleve_id)
    REFERENCES eleve (id);

-- Une absence concerne un eleve
ALTER TABLE absence
    ADD CONSTRAINT fk_absence__eleve_id
    FOREIGN KEY (eleve_id)
    REFERENCES eleve (id);

-- Un bulletin est rattache a une annee scolaire (schema genere : cote annee)
ALTER TABLE annee_scolaire
    ADD CONSTRAINT fk_annee_scolaire__bulletin_id
    FOREIGN KEY (bulletin_id)
    REFERENCES bulletin (id);

-- Un paiement est rattache a une annee scolaire (schema genere : cote annee)
ALTER TABLE annee_scolaire
    ADD CONSTRAINT fk_annee_scolaire__paiement_id
    FOREIGN KEY (paiement_id)
    REFERENCES paiement (id);

-- Une absence est rattachee a une annee scolaire (schema genere : cote annee)
ALTER TABLE annee_scolaire
    ADD CONSTRAINT fk_annee_scolaire__absence_id
    FOREIGN KEY (absence_id)
    REFERENCES absence (id);

-- ---------------------------------------------------------------------
-- 6. Index de performance sur les clefs etrangeres (recommande)
-- ---------------------------------------------------------------------
CREATE INDEX idx_utilisateur__role_id        ON utilisateur (role_id);
CREATE INDEX idx_enseignant__utilisateur_id  ON enseignant (utilisateur_id);
CREATE INDEX idx_matiere__enseignant_id      ON matiere (enseignant_id);
CREATE INDEX idx_classe__matiere_id          ON classe (matiere_id);
CREATE INDEX idx_classe__note_id             ON classe (note_id);
CREATE INDEX idx_classe__inscription_id      ON classe (inscription_id);
CREATE INDEX idx_inscription__eleve_id       ON inscription (eleve_id);
CREATE INDEX idx_note__eleve_id              ON note (eleve_id);
CREATE INDEX idx_bulletin__eleve_id          ON bulletin (eleve_id);
CREATE INDEX idx_paiement__eleve_id          ON paiement (eleve_id);
CREATE INDEX idx_absence__eleve_id           ON absence (eleve_id);
CREATE INDEX idx_annee_scolaire__bulletin_id ON annee_scolaire (bulletin_id);
CREATE INDEX idx_annee_scolaire__paiement_id ON annee_scolaire (paiement_id);
CREATE INDEX idx_annee_scolaire__absence_id  ON annee_scolaire (absence_id);
CREATE INDEX idx_jhi_user_authority__user_id ON jhi_user_authority (user_id);
