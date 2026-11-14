# PARTIE II — CONCEPTION DE LA SOLUTION

Cette partie traduit les besoins en une solution logicielle structurée. Elle présente les besoins, les acteurs, les cas d'utilisation, les modèles dynamiques et statiques, l'architecture et les mécanismes de sécurité.

# CHAPITRE 5 — ANALYSE DES BESOINS

## 5.1. Démarche d'analyse

L'analyse des besoins s'est appuyée sur l'observation des processus de l'établissement, des entretiens avec les acteurs et l'étude des documents utilisés (listes d'élèves, emplois du temps, bulletins, reçus de paiement). Les besoins ont été classés en besoins fonctionnels, besoins non fonctionnels et règles de gestion.

## 5.2. Besoins fonctionnels

Les besoins fonctionnels sont présentés dans le tableau 3.

**Tableau 3 — Besoins fonctionnels**

| ID | Module | Exigence | Acteurs | Priorité |
|---|---|---|---|---|
| BF01 | Comptes et rôles | Créer, modifier, désactiver et réactiver les comptes ; attribuer des rôles | Administrateur | Haute |
| BF02 | Élèves | Gérer les dossiers élèves, le matricule et les informations personnelles | Admin, Direction | Haute |
| BF16 | Parents | Gérer les parents, leur compte de connexion et leur rattachement aux élèves | Admin, Direction | Haute |
| BF03 | Enseignants | Gérer les dossiers enseignants, la spécialité et les affectations | Admin, Direction | Haute |
| BF04 | Classes | Créer et modifier les classes | Admin, Direction | Haute |
| BF05 | Matières | Créer et modifier les matières et leurs coefficients | Admin, Direction | Haute |
| BF06 | Affectations | Associer une matière à une classe et un enseignant | Admin, Direction | Haute |
| BF07 | Inscriptions | Inscrire un élève dans une classe pour une année scolaire | Admin, Direction | Haute |
| BF08 | Notes | Saisir, consulter, corriger et supprimer les notes | Professeur, Admin, Direction | Haute |
| BF09 | Bulletins | Calculer, consulter, apprécier et imprimer les bulletins | Admin, Direction, Professeur, Élève, Parent | Haute |
| BF10 | Absences | Enregistrer, consulter et supprimer les absences | Professeur, Admin, Direction | Moyenne |
| BF11 | Emploi du temps | Gérer la grille des cours par classe | Admin, Direction | Moyenne |
| BF12 | Paiements | Gérer les factures et les paiements | Admin, Direction | Haute |
| BF13 | Mon espace | Afficher un tableau de bord adapté au rôle | Tous | Haute |
| BF14 | Sécurité | Authentifier, contrôler les accès et protéger les données | Tous | Critique |
| BF15 | Administration | Gérer les paramètres et les comptes système | Administrateur | Moyenne |

### 5.2.1. Gestion des comptes et des rôles

Le système distingue cinq profils : administrateur, direction, professeur, élève et parent. L'administrateur crée les comptes, attribue les rôles et peut réactiver un compte désactivé. La direction dispose des droits métier nécessaires à la gestion quotidienne, sans accéder à l'administration technique. Les professeurs, élèves et parents accèdent à un espace filtré.

La création d'un élève ou d'un enseignant génère automatiquement un compte : l'identifiant est le matricule et le mot de passe initial est `Passer123`. L'utilisateur est invité à modifier ce mot de passe.

### 5.2.2. Gestion des élèves

Le dossier élève comprend le matricule, le nom, le prénom, le sexe, la date de naissance, l'adresse et les identifiants de connexion. Le matricule est généré automatiquement selon la règle : `E` pour un élève, initiales, puis date au format `jjmmaa`. Un élève peut avoir plusieurs inscriptions au fil des années.

### 5.2.3. Gestion des enseignants

Le dossier enseignant comprend le matricule, le nom, le prénom, la spécialité, le CIN et la date de naissance. Les enseignants sont affectés aux couples classe-matière. Cette affectation détermine les classes dans lesquelles ils peuvent saisir des notes.

### 5.2.4. Gestion des classes et des matières

Une classe possède un nom et regroupe des élèves. Une matière possède un nom et un coefficient compris entre 1 et 6. L'affectation d'une matière à une classe est matérialisée par l'entité `ClasseMatiere`, qui précise également l'enseignant responsable. Une même matière peut être enseignée dans plusieurs classes par des enseignants différents.

### 5.2.5. Gestion des inscriptions

Une inscription relie un élève à une classe pour une date et une année scolaire. L'année scolaire est saisie au format `AAAA-AAAA` et couvre la période d'octobre à juillet. Elle est préremplie avec l'année en cours lors de la création et peut être ajustée. L'inscription constitue le point d'entrée du parcours de l'élève dans une classe.

### 5.2.6. Gestion des notes

Les notes sont rattachées à un élève, une matière, un semestre, une date et un type d'évaluation. Les types autorisés sont **Devoir** et **Composition**. La valeur est comprise entre 0 et 20. Le professeur ne peut saisir des notes que dans les classes où il enseigne et pour sa matière de spécialité. L'administrateur et la direction peuvent consulter les notes par classe et par matière, les corriger ou les supprimer.

### 5.2.7. Gestion des bulletins

Le bulletin est calculé automatiquement à partir des notes. Il présente, pour chaque matière, la moyenne des devoirs, la composition, la moyenne de la matière et le coefficient. Il affiche également la moyenne semestrielle, la moyenne générale, le rang dans la classe et le nombre d'absences. L'administrateur et la direction peuvent modifier l'appréciation et imprimer les bulletins, séparément pour chaque semestre.

La publication des bulletins est gérée par semestre. Tant qu'un semestre n'est pas publié, les élèves et les parents ne voient pas les bulletins correspondants : l'interface affiche « Bulletin pas encore disponible ». L'administrateur et la direction disposent en temps réel de l'ensemble des bulletins et d'un bouton de publication pour chaque semestre. Les professeurs ne consultent pas les bulletins.

### 5.2.8. Gestion des absences

Une absence est caractérisée par une date, un motif et un nombre d'heures. Elle est enregistrée pour un élève. Les professeurs peuvent saisir les absences des élèves de leurs classes ; l'administrateur et la direction peuvent les consulter et les supprimer. Les absences sont comptabilisées dans le bulletin.

### 5.2.9. Gestion de l'emploi du temps

L'emploi du temps est organisé par classe. Il se présente sous forme de grille : jours de la semaine (lundi à samedi) et créneaux horaires. Chaque cours associe une classe, une matière, un enseignant, une salle et un horaire. Les créneaux sont déduits des cours enregistrés et triés chronologiquement.

### 5.2.10. Gestion des paiements

La recherche d'un élève s'effectue par matricule. Les frais scolaires comprennent une facture d'inscription de 50 000 F CFA et neuf mensualités de 20 000 F CFA, d'octobre à juin. Le montant, la date et le mode de paiement sont renseignés lors de l'encaissement. Le système empêche le double paiement d'une même facture et affiche le statut de chaque facture ainsi que le total payé.

### 5.2.11. Espaces personnels

Chaque profil dispose d'un espace adapté :

- **administrateur et direction** : vue d'ensemble, actions rapides et suivi par élève ;
- **professeur** : classes, élèves, saisie des notes, absences et emploi du temps ;
- **élève** : informations personnelles, notes, bulletin (uniquement après publication du semestre), notifications et emploi du temps ;
- **parent** : suivi de ses enfants, notes, bulletin (uniquement après publication du semestre), notifications et paiements.

### 5.2.12. Gestion des parents

L'administrateur et la direction peuvent créer, modifier et supprimer un parent. Le dossier parent comprend le prénom, le nom et le numéro de téléphone. Ce numéro doit contenir exactement neuf chiffres : il sert d'identifiant de connexion et un compte est créé automatiquement avec le mot de passe initial `Passer123`. Le numéro doit être unique. Lorsqu'un numéro change, l'identifiant de connexion est renommé et les élèves rattachés sont mis à jour. La suppression d'un parent détache ses enfants et supprime son compte de connexion.

Le formulaire de création ou de modification d'un élève propose une liste déroulante permettant de sélectionner un parent. L'élève conserve son propre compte et son matricule, tandis que le parent peut consulter, dans son espace, les informations, les notes, le bulletin publié et les paiements de ses enfants.

### 5.2.13. Notifications

Lorsqu'un semestre est publié par l'administrateur ou la direction, chaque élève et chaque parent concerné reçoit une notification interne. Celle-ci est enregistrée dans la base, affichée dans Mon espace avec un indicateur « non lu » et peut être marquée comme lue individuellement ou en totalité. Les notifications sont également consultables via l'API `/api/notifications`.

## 5.3. Besoins non fonctionnels

Les besoins non fonctionnels sont présentés dans le tableau 4.

**Tableau 4 — Besoins non fonctionnels**

| ID | Exigence | Description | Critère d'évaluation |
|---|---|---|---|
| BNF01 | Sécurité | Protéger l'authentification, les accès et les données sensibles | Hachage, chiffrement, RBAC, tests de sécurité |
| BNF02 | Performance | Répondre rapidement aux requêtes courantes | Temps de réponse inférieur à 2 s pour les listes |
| BNF03 | Ergonomie | Fournir une interface claire et adaptée aux rôles | Navigation, cohérence visuelle, messages explicites |
| BNF04 | Compatibilité | Fonctionner sur les navigateurs modernes | Chrome, Firefox, Edge |
| BNF05 | Maintenabilité | Faciliter les évolutions et les corrections | Architecture en couches, code documenté, tests |
| BNF06 | Disponibilité | Rester accessible durant les heures de travail | Déploiement stable, supervision |
| BNF07 | Évolutivité | Permettre l'ajout de modules | Modularité, séparation des responsabilités |
| BNF08 | Traçabilité | Conserver les informations de création et de modification | Champs d'audit, journaux techniques |
| BNF09 | Accessibilité | Rendre l'interface utilisable par tous | Contrastes, libellés, navigation clavier |
| BNF10 | Sauvegarde | Protéger les données contre la perte | Procédure de sauvegarde et de restauration |

## 5.4. Règles de gestion

Les règles de gestion structurant l'application sont présentées dans le tableau 5.

**Tableau 5 — Règles de gestion**

| ID | Règle |
|---|---|
| RG01 | Le matricule d'un élève commence par `E`, celui d'un enseignant par `P`, suivi des initiales et de la date `jjmmaa`. |
| RG02 | La création d'un élève ou d'un enseignant crée un compte dont l'identifiant est le matricule et le mot de passe initial `Passer123`. |
| RG03 | L'année scolaire est au format `AAAA-AAAA` et couvre octobre à juillet. |
| RG04 | Une note est comprise entre 0 et 20. |
| RG05 | Les types de notes autorisés sont Devoir et Composition. |
| RG06 | Le coefficient d'une matière est un entier compris entre 1 et 6. |
| RG07 | La moyenne d'une matière est égale à `(moyenne des devoirs + composition) / 2`. |
| RG08 | La moyenne semestrielle est égale à `Σ(moyenne matière × coefficient) / Σ(coefficient)`. |
| RG09 | Le bulletin présente les moyennes, le rang dans la classe et le nombre d'absences ; l'appréciation est modifiable. |
| RG10 | Les frais comprennent une inscription de 50 000 F et neuf mensualités de 20 000 F d'octobre à juin ; un paiement ne peut être enregistré deux fois pour la même facture. |
| RG11 | La suppression d'une classe, d'un élève ou d'une matière entraîne la suppression de ses dépendances, après avertissement. |
| RG12 | Cinq échecs de connexion consécutifs désactivent le compte ; seul l'administrateur peut le réactiver. |
| RG13 | Les bulletins d'un semestre ne sont visibles par les élèves et les parents qu'après publication du semestre par l'administrateur ou la direction ; les professeurs ne consultent pas les bulletins. |

## 5.5. Traçabilité des besoins

Le tableau 6 met en relation les besoins, les modules et les tests.

**Tableau 6 — Traçabilité besoins — modules — tests**

| Besoin | Module | Tests associés |
|---|---|---|
| BF01, BF14 | Comptes et sécurité | Authentification, réactivation, contrôle des accès |
| BF02, BF03 | Élèves et enseignants | CRUD, génération du matricule, création du compte |
| BF04, BF05, BF06 | Classes et matières | CRUD, affectations, coefficients |
| BF07 | Inscriptions | CRUD, année scolaire, doublons |
| BF08 | Notes | CRUD, plage 0–20, restrictions du professeur |
| BF09 | Bulletins | Calculs, rang, impressions |
| BF10 | Absences | CRUD, prise en compte dans le bulletin |
| BF11 | Emploi du temps | CRUD, grille, tri des créneaux |
| BF12 | Paiements | Factures, statuts, anti-double paiement |
| BF13 | Mon espace | Affichage par rôle, données filtrées |

# CHAPITRE 6 — MODÉLISATION DES CAS D'UTILISATION

## 6.1. Acteurs et responsabilités

Les acteurs et leurs responsabilités sont présentés dans le tableau 7.

**Tableau 7 — Acteurs et responsabilités**

| Acteur | Description | Responsabilités principales |
|---|---|---|
| Administrateur | Responsable technique et fonctionnel | Comptes, rôles, administration, supervision |
| Direction | Responsable pédagogique et administratif | Élèves, enseignants, classes, matières, inscriptions, notes, bulletins, publication des bulletins, absences, paiements |
| Professeur | Enseignant | Consultation de ses classes, saisie des notes, absences, emploi du temps |
| Élève | Apprenant | Consultation de ses informations, notes, bulletins publiés, emploi du temps |
| Parent | Responsable légal | Suivi de ses enfants, notes, bulletins publiés, paiements |

Le rôle « Comptable » n'a pas été retenu : la gestion financière est assurée par l'administrateur et la direction.

## 6.2. Diagrammes de cas d'utilisation

Le diagramme de la figure 2 présente les cas d'utilisation de l'administration et de la direction. Le diagramme de la figure 3 présente ceux des professeurs, des élèves et des parents.

![Figure 2 — Diagramme de cas d'utilisation : administration et direction](diagrams/usecase_admin_direction.png)

![Figure 3 — Diagramme de cas d'utilisation : professeurs, élèves et parents](diagrams/usecase_utilisateurs.png)

## 6.3. Descriptions des cas d'utilisation

Les cas d'utilisation les plus importants sont décrits dans les tableaux 8 à 12.

**Tableau 8 — Cas d'utilisation : s'authentifier**

| Élément | Description |
|---|---|
| Acteur | Tout utilisateur |
| Objectif | Accéder à la plateforme et à son espace |
| Préconditions | Compte existant et non désactivé |
| Postconditions | Jeton JWT délivré, redirection vers l'espace du rôle |
| Scénario nominal | Saisie de l'identifiant et du mot de passe ; vérification ; génération du jeton ; redirection |
| Exceptions | Identifiants incorrects ; compte désactivé ; tentatives excessives |

**Tableau 9 — Cas d'utilisation : gérer une inscription**

| Élément | Description |
|---|---|
| Acteur | Administrateur ou direction |
| Objectif | Inscrire un élève dans une classe pour une année scolaire |
| Préconditions | Élève et classe existants ; année scolaire valide |
| Postconditions | Inscription enregistrée ; compte élève créé si nécessaire |
| Scénario nominal | Sélection de l'élève, de la classe, de la date et de l'année ; validation ; enregistrement |
| Exceptions | Élève déjà inscrit ; année invalide ; données manquantes |

**Tableau 10 — Cas d'utilisation : saisir une note**

| Élément | Description |
|---|---|
| Acteur | Professeur |
| Objectif | Enregistrer une note pour un élève |
| Préconditions | Professeur authentifié ; classe et matière autorisées ; semestre et type choisis |
| Postconditions | Note enregistrée ; moyennes et bulletin mis à jour |
| Scénario nominal | Sélection de la classe, de la matière, du semestre et du type ; saisie de la note ; validation ; enregistrement |
| Exceptions | Note hors de l'intervalle 0–20 ; professeur non autorisé ; élève absent de la classe |

**Tableau 11 — Cas d'utilisation : enregistrer un paiement**

| Élément | Description |
|---|---|
| Acteur | Administrateur ou direction |
| Objectif | Encaisser une facture scolaire |
| Préconditions | Élève identifié ; facture non payée |
| Postconditions | Paiement enregistré ; statut de la facture mis à jour ; total recalculé |
| Scénario nominal | Recherche par matricule ; sélection de la facture ; confirmation du montant, de la date et du mode ; enregistrement |
| Exceptions | Facture déjà payée ; montant invalide ; élève introuvable |

**Tableau 12 — Cas d'utilisation : consulter et imprimer un bulletin**

| Élément | Description |
|---|---|
| Acteur | Administrateur, direction, élève ou parent |
| Objectif | Consulter les résultats et imprimer le bulletin |
| Préconditions | Notes disponibles ; droits d'accès ; semestre publié pour un élève ou un parent |
| Postconditions | Bulletin affiché ou imprimé ; appréciation enregistrée si modifiée ; publication prise en compte |
| Scénario nominal | Sélection de l'élève ou de la classe ; calcul des moyennes et du rang ; affichage ; impression du semestre |
| Exceptions | Aucune note disponible ; semestre non publié (« Bulletin pas encore disponible ») ; accès non autorisé |

# CHAPITRE 7 — MODÉLISATION DYNAMIQUE

## 7.1. Diagrammes de séquence

### 7.1.1. Authentification

La figure 4 décrit le processus d'authentification. Le frontend transmet les identifiants à l'API, qui charge l'utilisateur, vérifie le mot de passe haché, contrôle l'état du compte et délivre un jeton JWT en cas de succès. En cas d'échec, le compteur de tentatives est incrémenté ; au cinquième échec, le compte est désactivé.

![Figure 4 — Diagramme de séquence : authentification](diagrams/seq_authentification.png)

### 7.1.2. Inscription d'un élève

La figure 5 illustre la création d'une inscription. Si l'élève est nouveau, le système génère son matricule, crée son compte utilisateur, enregistre le dossier élève puis l'inscription.

![Figure 5 — Diagramme de séquence : inscription d'un élève](diagrams/seq_inscription.png)

### 7.1.3. Saisie des notes

La figure 6 présente la saisie d'une note. Le contrôle d'accès vérifie que le professeur intervient bien dans la classe et pour la matière concernée. La note est validée, enregistrée, puis les moyennes et le bulletin sont recalculés.

![Figure 6 — Diagramme de séquence : saisie des notes](diagrams/seq_notes.png)

### 7.1.4. Paiement d'une facture

La figure 7 décrit l'encaissement d'une facture. Le système charge les dix factures de l'élève, vérifie le statut de la facture sélectionnée, recalcule le montant et le libellé côté serveur, puis enregistre le paiement.

![Figure 7 — Diagramme de séquence : paiement d'une facture](diagrams/seq_paiement.png)

### 7.1.5. Consultation et impression d'un bulletin

La figure 8 montre la consultation d'un bulletin. Les notes sont chargées, les moyennes et le rang sont calculés, l'appréciation est récupérée ou mise à jour, puis le bulletin est affiché et imprimé par semestre.

![Figure 8 — Diagramme de séquence : consultation et impression d'un bulletin](diagrams/seq_bulletin.png)

## 7.2. Diagrammes d'activité

La figure 9 décrit le processus de saisie des notes, avec les contrôles de validité et d'autorisation. La figure 10 décrit le processus d'inscription, avec la vérification des doublons et la création éventuelle du compte.

![Figure 9 — Diagramme d'activité : saisie des notes](diagrams/act_notes.png)

![Figure 10 — Diagramme d'activité : inscription d'un élève](diagrams/act_inscription.png)

## 7.3. Cycle de vie d'un compte

La figure 11 présente les états d'un compte utilisateur : actif, avertissement, désactivé et bloqué temporairement.

![Figure 11 — Diagramme d'états : cycle de vie d'un compte](diagrams/state_compte.png)

# CHAPITRE 8 — MODÉLISATION STATIQUE

## 8.1. Diagramme de classes

Le diagramme de classes est présenté en deux vues complémentaires. La figure 12 décrit le noyau scolaire (élèves, classes, matières, inscriptions, notes et bulletins). La figure 13 complète la vue avec les entités de sécurité, de paiement, d'absence et d'emploi du temps.

![Figure 12 — Diagramme de classes : noyau scolaire](diagrams/class_core.png)

![Figure 13 — Diagramme de classes : sécurité, paiements et suivi](diagrams/class_other.png)

Les principales relations sont les suivantes :

- un élève peut avoir plusieurs inscriptions ; une inscription concerne une classe et une année scolaire ;
- une classe propose plusieurs matières via `ClasseMatiere` ; une matière peut être affectée à plusieurs classes ;
- un enseignant est associé à plusieurs couples classe-matière ;
- un élève obtient plusieurs notes ; une note concerne une matière ;
- un élève possède des bulletins, des absences et des paiements ;
- un cours de l'emploi du temps associe une classe, une matière et un enseignant ;
- un utilisateur possède un ou plusieurs rôles.

## 8.2. Modèle relationnel

Le modèle relationnel est présenté en deux vues. La figure 14 couvre la scolarité et l'évaluation ; la figure 15 couvre les absences, les paiements et l'emploi du temps.

![Figure 14 — Modèle relationnel : scolarité et évaluation](diagrams/er_core.png)

![Figure 15 — Modèle relationnel : absences, paiements et emploi du temps](diagrams/er_other.png)

## 8.3. Dictionnaire de données

Le dictionnaire de données synthétise les principales tables et leurs champs clés (tableau 13).

**Tableau 13 — Dictionnaire de données**

| Table | Description | Champs principaux |
|---|---|---|
| jhi_user | Comptes utilisateurs | id, login, password, first_name, last_name, activated, failed_login_attempts |
| jhi_authority | Rôles | name |
| jhi_user_authority | Association utilisateur-rôle | user_id, authority_name |
| bulletin_publication | État de publication des bulletins | id, semestre, publie, date_publication |
| notification | Notifications internes | id, destinataire_login, titre, message, type, date_creation, lue, lien |
| eleve | Dossiers élèves | id, matricule, prenom, nom, sexe, datnaiss, adresse, user_login, parent_login, parent_id |
| parent | Parents d'élèves | id, prenom, nom, telephone, user_login |
| enseignant | Dossiers enseignants | id, matricule, prenom, nom, specialite, cin, datnaiss, user_login |
| classe | Classes | id, nomclasse |
| matiere | Matières | id, nommatiere, coefficient |
| classe_matiere | Affectations | classe_id, matiere_id, enseignant_id |
| inscription | Inscriptions | id, dateinscription, annee_scolaire, eleve_id, classe_id |
| note | Notes | id, valeur, typenote, datenote, semestre, eleve_id, matiere_id |
| bulletin | Bulletins | id, semestre, moyenne, rang, appreciation, eleve_id |
| absence | Absences | id, dateabsence, motif, nbrheures, eleve_id |
| paiement | Paiements | id, montant, datepaiement, modepaiement, libelle, facture, eleve_id |
| emploi_du_temps | Cours | id, jour, heure_debut, heure_fin, salle, classe_id, matiere_id, enseignant_id |

## 8.4. Contraintes d'intégrité

Les contraintes d'intégrité garantissent la cohérence des données (tableau 14).

**Tableau 14 — Contraintes d'intégrité**

| Contrainte | Description |
|---|---|
| Clés primaires | Chaque table possède un identifiant unique ; `classe_matiere` utilise une clé composite. |
| Clés étrangères | Les relations élève-classe, note-élève, note-matière, paiement-élève, etc. sont protégées. |
| Unicité | Le matricule et le login sont uniques. |
| Domaine | La note est comprise entre 0 et 20 ; le coefficient entre 1 et 6 ; le semestre vaut 1 ou 2. |
| Suppression | Les suppressions de classes, d'élèves et de matières sont encadrées par un avertissement et une cascade contrôlée. |
| Chiffrement | Les champs sensibles sont stockés sous forme chiffrée avec le préfixe `ENC:`. |

# CHAPITRE 9 — ARCHITECTURE

## 9.1. Architecture en couches

La plateforme est organisée en couches (figure 16) : présentation, sécurité, REST, métier et accès aux données. Cette séparation favorise la maintenabilité et la testabilité.

![Figure 16 — Architecture en couches](diagrams/layers.png)

## 9.2. Diagramme de composants

La figure 17 présente les composants principaux : la SPA Angular, le filtre de sécurité JWT, les contrôleurs REST, les services métier, les repositories JPA, le convertisseur de chiffrement et Liquibase.

![Figure 17 — Diagramme de composants](diagrams/component.png)

## 9.3. Diagramme de déploiement

Le déploiement cible est présenté à la figure 18 : un navigateur web accède à l'application Angular, qui communique avec l'API Spring Boot ; celle-ci accède à PostgreSQL.

![Figure 18 — Diagramme de déploiement](diagrams/deployment.png)

## 9.4. Justification de l'architecture

Le choix du monolithe modulaire se justifie par :

- la simplicité de déploiement sur une infrastructure locale ;
- la cohérence transactionnelle des opérations scolaires ;
- la réduction des coûts d'exploitation ;
- la possibilité de faire évoluer le système par modules ;
- l'adéquation avec la taille et les besoins de l'établissement.

Les modules restent séparés logiquement (contrôleurs, services, repositories), ce qui limite le couplage et prépare une éventuelle extraction future.

## 9.5. Organisation du code

Le backend est organisé en packages : `domain`, `repository`, `service`, `web.rest`, `security`, `config`. Le frontend est organisé en modules fonctionnels : `entities`, `mon-espace`, `layouts`, `core`, `shared`. Cette organisation facilite la localisation des responsabilités.

# CHAPITRE 10 — SÉCURITÉ ET GESTION DES ACCÈS

## 10.1. Authentification

L'authentification repose sur un identifiant et un mot de passe. Les mots de passe sont hachés avec BCrypt et ne sont jamais renvoyés par l'API. Après vérification, le serveur délivre un jeton JWT signé, utilisé pour les requêtes suivantes. Le jeton a une durée de validité limitée et l'utilisateur est redirigé vers l'espace correspondant à son rôle.

## 10.2. Contrôle d'accès

Le contrôle d'accès est basé sur les rôles. La matrice du tableau 15 précise les droits par module.

**Tableau 15 — Matrice des droits d'accès (C : créer, L : lire, M : modifier, S : supprimer)**

| Module | Administrateur | Direction | Professeur | Élève | Parent |
|---|---|---|---|---|---|
| Comptes et rôles | C/L/M/S | — | — | — | — |
| Élèves | C/L/M/S | C/L/M/S | L (ses classes) | L (soi) | L (ses enfants) |
| Enseignants | C/L/M/S | C/L/M/S | L (soi) | — | — |
| Classes | C/L/M/S | C/L/M/S | L (ses classes) | L (sa classe) | L (classe de l'enfant) |
| Matières | C/L/M/S | C/L/M/S | L | L | L |
| Inscriptions | C/L/M/S | C/L/M/S | — | L (soi) | L (ses enfants) |
| Notes | C/L/M/S | C/L/M/S | C/L/M (sa spécialité) | L (soi) | L (ses enfants) |
| Bulletins | L/M (appréciation) + publication | L/M (appréciation) + publication | — | L (semestres publiés) | L (semestres publiés) |
| Absences | C/L/M/S | C/L/M/S | C/L/M (ses classes) | L (soi) | L (ses enfants) |
| Emploi du temps | C/L/M/S | C/L/M/S | L (ses cours) | L (sa classe) | L (classe de l'enfant) |
| Paiements | C/L/M/S | C/L/M/S | — | L (soi) | L (ses enfants) |
| Parents | C/L/M/S | C/L/M/S | — | — | L (ses informations) |
| Notifications | L (les siennes) | L (les siennes) | L (les siennes) | L (les siennes) | L (les siennes) |
| Mon espace | L | L | L | L | L |

## 10.3. Protection contre les tentatives de connexion abusives

Le mécanisme est le suivant :

- cinq échecs consécutifs entraînent la désactivation du compte ;
- des avertissements sont affichés à trois, deux et une tentative restante ;
- après désactivation, l'appareil est bloqué pendant dix minutes ;
- seul un administrateur peut réactiver le compte ;
- le compteur est remis à zéro après une connexion réussie, une réactivation ou une réinitialisation du mot de passe.

## 10.4. Chiffrement des données sensibles

Les champs sensibles sont chiffrés avec AES-256-GCM : adresse des élèves, CIN des enseignants, motif des absences, téléphone des utilisateurs, libellés et modes de paiement, appréciation des bulletins. Le chiffrement est transparent grâce à un convertisseur JPA. La clé est fournie par la variable d'environnement `DOU_SCHOOL_ENCRYPTION_KEY` et doit rester stable. Une procédure de migration chiffre les données existantes de manière idempotente.

## 10.5. Menaces et parades

Le tableau 16 présente les principales menaces et les mesures adoptées.

**Tableau 16 — Menaces et parades**

| Menace | Impact | Parade |
|---|---|---|
| Injection SQL | Fuite ou altération des données | Requêtes paramétrées JPA/Hibernate, validation |
| XSS | Vol de session, exécution de code | Échappement Angular, CSP, validation |
| Force brute | Prise de contrôle de compte | Limitation des tentatives, désactivation, délai |
| Vol de mot de passe | Accès non autorisé | Hachage BCrypt, mot de passe jamais exposé |
| Vol de jeton | Usurpation d'identité | HTTPS, expiration, stockage maîtrisé |
| Divulgation de données | Atteinte à la vie privée | Chiffrement AES-256-GCM, RBAC |
| Accès horizontal | Consultation des données d'autrui | Filtrage par rôle et par propriétaire |

{{PAGEBREAK}}
