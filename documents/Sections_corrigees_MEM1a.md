# Mémoire — Sections corrigées et compléments

**Projet :** Dou School — Plateforme numérique de gestion intégrée d'établissements scolaires
**Document de travail :** version alignée sur l'application réellement développée
**Usage :** remplacer les sections correspondantes de `MEM1.pdf` par les textes ci-dessous, puis mettre à jour les figures indiquées.

> Ce document ne remplace pas le plan du mémoire. Il fournit les passages corrigés, les sections à ajouter et les indications précises pour les diagrammes et les Parties III et IV.

---

# 1. Choix technologiques

*(Remplace la page 1 du document.)*

## 1.1. Architecture et technologies retenues

| Élément | Choix retenu | Justification |
|---|---|---|
| Architecture logicielle | Monolithique, avec séparation frontend / backend | Simplicité de déploiement, cohérence des données et maintenance facilitée dans un contexte académique. |
| Frontend | Angular 21, TypeScript, Bootstrap, ngx-translate, Font Awesome | Application web responsive, structurée en composants, adaptée à plusieurs profils d'utilisateurs. |
| Backend | Spring Boot 4, Java 21, Spring MVC, Spring Data JPA, Hibernate | Framework robuste pour exposer une API REST et appliquer les règles métier. |
| Base de données | H2 en développement, PostgreSQL en production | H2 facilite le développement local ; PostgreSQL assure robustesse et intégrité en production. |
| Migrations de base | Liquibase | Versionnement du schéma et des données, reproductibilité des déploiements. |
| Sécurité | Spring Security, JWT, BCrypt, AES-256-GCM | Authentification sans état, hachage des mots de passe et chiffrement des données sensibles. |
| Gestion des dépendances et build | Maven, npm / Angular CLI | Standardisation de la compilation, des tests et du packaging. |
| Tests | JUnit 5, MockMvc, Vitest, Playwright | Tests unitaires et d'intégration côté backend, tests de composants côté frontend et scénarios de bout en bout dans le navigateur. |
| Gestion de version | Git et GitHub | Suivi des versions, travail par branches et traçabilité des évolutions. |
| Outils de conception | StarUML, IDE de développement, JHipster 9 | Modélisation UML, développement et génération de la structure initiale de l'application. |

## 1.2. Justification de l'architecture monolithique

La plateforme adopte une architecture monolithique organisée en couches : présentation (Angular), métier (Spring Boot) et accès aux données (JPA/Hibernate). Le frontend et le backend restent séparés physiquement — le premier est une application monopage (SPA), le second une API REST — mais ils sont déployés comme un ensemble applicatif unique. Ce choix réduit la complexité d'exploitation, facilite la cohérence transactionnelle et convient aux infrastructures locales visées.

---

# 2. Description du projet

*(Remplace la page 2 du document.)*

Ce mémoire porte sur la conception et la mise en œuvre de **Dou School**, une plateforme web intégrée de gestion d'établissements scolaires. L'objectif est de centraliser les activités administratives, pédagogiques et financières dans un outil unique, sécurisé et adapté au contexte sénégalais. La plateforme héberge plusieurs écoles dans une même instance : chaque établissement dispose de ses données, de ses comptes et de son identité visuelle, tandis qu'un super-administrateur pilote l'ensemble.

La plateforme couvre les besoins suivants :

- **Gestion des comptes et des rôles** : administrateur, direction, professeur, élève, parent et super-administrateur, avec des droits distincts.
- **Gestion des élèves et des enseignants** : matricules générés automatiquement, création automatique des comptes, suivi des informations personnelles et scolaires.
- **Gestion des classes et des matières** : affectation des matières aux classes et des enseignants aux couples classe-matière, avec coefficients.
- **Gestion des inscriptions** : rattachement d'un élève à une classe pour une année scolaire donnée.
- **Gestion des notes et des bulletins** : notes de 0 à 20, devoirs et compositions, calcul automatique des moyennes, rang, appréciations et impression des bulletins par semestre.
- **Gestion des absences et de l'emploi du temps**.
- **Gestion des paiements** : factures d'inscription et mensualités, statuts et suivi par élève.
- **Communication interne** : annonces, messagerie et notifications.
- **Gestion multi-établissements** : rattachement des données à une école, connexion par code ou sous-domaine, bascule contrôlée du super-administrateur, QR et réinitialisation de mot de passe par école.
- **Exploitation** : sauvegardes, supervision, métriques et journal d'audit.
- **Espaces personnels filtrés par rôle** : chaque utilisateur accède uniquement aux informations qui le concernent.

La sécurité constitue une dimension transversale du projet : authentification par identifiant et mot de passe, hachage BCrypt, jetons JWT, contrôle d'accès par rôle, protection contre les tentatives de connexion répétées et chiffrement des données sensibles.

Le mémoire s'articule autour de trois dimensions : l'analyse des besoins, la conception technique et fonctionnelle, puis la mise en œuvre et l'évaluation de la solution.

---

# 3. Partie I — Analyse et cadre théorique : ajustements

## 3.1. Objectifs spécifiques

*(Remplace la liste de la page 8.)*

Pour atteindre l'objectif général, les objectifs spécifiques suivants ont été définis :

- Identifier et analyser les besoins fonctionnels et non fonctionnels des établissements scolaires.
- Formaliser les exigences à l'aide de diagrammes UML : cas d'utilisation, classes, séquences et activités.
- Concevoir une architecture monolithique réunissant une application Angular et une API REST Spring Boot, avec une base de données relationnelle.
- Développer les modules essentiels de la plateforme :
  - gestion des comptes, des rôles et des accès ;
  - gestion des élèves, des enseignants, des classes et des matières ;
  - gestion des inscriptions et des années scolaires ;
  - gestion des notes, des bulletins et des absences ;
  - gestion des emplois du temps ;
  - gestion des frais scolaires et des paiements ;
  - communication interne (annonces, messagerie, notifications) ;
  - hébergement de plusieurs établissements avec isolation des données ;
  - espaces personnels adaptés à chaque rôle.
- Mettre en place une gestion automatique des comptes : matricule comme identifiant, mot de passe initial, procédure de changement de mot de passe.
- Intégrer des mécanismes de sécurité : hachage BCrypt, chiffrement AES-256-GCM des champs sensibles, authentification JWT, contrôle d'accès par rôle et protection contre les tentatives de connexion abusives.
- Garantir l'isolation entre établissements : filtrage automatique par école, unicité des comptes et des e-mails par école, jetons QR signés portant l'école et réinitialisation de mot de passe par établissement.
- Définir et appliquer les règles métier : notes de 0 à 20, coefficients de 1 à 6, calcul des moyennes, factures scolaires, année scolaire d'octobre à juillet.
- Mettre en place une stratégie de tests unitaires, d'intégration et de composants pour garantir la fiabilité de la solution.
- Évaluer la solution en termes de couverture fonctionnelle, de sécurité et d'utilisabilité.

## 3.2. Méthodes d'analyse — complément

*(À ajouter à la section 4 de la page 8.)*

La démarche méthodologique s'appuie sur une approche agile et incrémentale. Chaque module a été développé, testé et intégré progressivement : gestion des référentiels (élèves, enseignants, classes, matières), puis inscriptions, notes et bulletins, absences, paiements, emploi du temps et espaces personnels. Cette progression a permis de valider les règles métier au fur et à mesure et de corriger les problèmes d'intégrité des données avant d'ajouter de nouvelles fonctionnalités.

La validation combine des tests automatisés (JUnit et MockMvc pour le backend, Vitest pour le frontend) et des scénarios fonctionnels réalisés sur l'application : authentification, saisie de notes, calcul des moyennes, paiements, suppression avec contrôle des dépendances.

---

# 4. Partie II — Conception de la plateforme

## 4.1. Besoins fonctionnels

*(Remplace la section 1.1 des pages 10-11.)*

La plateforme doit permettre les fonctionnalités suivantes.

### 4.1.1. Gestion des comptes et des rôles

Le système distingue cinq profils : administrateur, direction, professeur, élève et parent. L'administrateur gère les comptes et les paramètres système. La direction dispose des mêmes droits métier que l'administrateur, à l'exception de la gestion des comptes et de l'administration technique. Les autres profils accèdent uniquement aux données qui les concernent.

La création d'un élève ou d'un enseignant génère automatiquement un compte utilisateur dont l'identifiant est le matricule et le mot de passe initial `Passer123`. L'utilisateur peut ensuite modifier son mot de passe.

### 4.1.2. Gestion des élèves

Le système gère les informations d'état civil, le matricule, la classe et le parcours scolaire. Le matricule est généré automatiquement selon la règle : lettre `E` pour un élève (ou `P` pour un professeur), initiales, puis date au format `jjmmaa`. Un élève peut avoir plusieurs inscriptions au fil des années.

### 4.1.3. Gestion des enseignants

Le système gère les informations des enseignants, leur matricule, leur spécialité et leurs affectations. Un enseignant est rattaché à un ou plusieurs couples classe-matière et ne peut saisir des notes que dans les classes et la matière correspondant à sa spécialité.

### 4.1.4. Gestion des classes et des matières

Une classe regroupe des élèves et un ensemble de matières. L'affectation d'une matière à une classe est représentée par le couple **classe-matière**, auquel est associé un enseignant. Le coefficient est porté par la matière et doit être compris entre 1 et 6.

### 4.1.5. Gestion des inscriptions et de l'année scolaire

Une inscription relie un élève à une classe pour une date et une année scolaire données. L'année scolaire est saisie au format `2025-2026` ; elle commence en octobre et se termine en juillet. Elle est préremplie avec l'année en cours lors de la création d'une inscription et reste modifiable.

### 4.1.6. Gestion des notes

Les notes portent sur une matière, un élève, un semestre (1 ou 2), une date et un type d'évaluation limité à **Devoir** ou **Composition**. La valeur doit être comprise entre 0 et 20. Le professeur saisit les notes de ses classes et de sa matière de spécialité ; l'administrateur et la direction peuvent consulter, corriger ou supprimer les notes par classe et par matière.

### 4.1.7. Gestion des bulletins

Les bulletins sont calculés automatiquement à partir des notes. Pour chaque matière :

- la moyenne des devoirs correspond à la somme des devoirs divisée par leur nombre ;
- la moyenne de la matière correspond à la moyenne entre la moyenne des devoirs et la composition ;
- la moyenne semestrielle correspond à la somme des moyennes de matières pondérées par leurs coefficients, divisée par la somme des coefficients.

Le bulletin affiche les moyennes par matière, la moyenne semestrielle, la moyenne générale, le rang de l'élève dans sa classe et le nombre d'absences. L'administrateur et la direction peuvent modifier l'appréciation et imprimer les bulletins, séparément pour le premier et le second semestre.

### 4.1.8. Gestion des absences

Une absence est caractérisée par une date, un motif et un nombre d'heures. Elle est enregistrée pour un élève donné. Les professeurs peuvent saisir les absences des élèves de leurs classes ; l'administrateur et la direction peuvent les consulter et les supprimer. Les absences sont prises en compte dans le bulletin.

### 4.1.9. Gestion de l'emploi du temps

L'emploi du temps est organisé par classe sous forme de grille : jours de la semaine (lundi à samedi) en colonnes et créneaux horaires en lignes. Chaque cours associe une classe, une matière, un enseignant, une salle et un horaire. L'administrateur et la direction gèrent les créneaux ; les professeurs et les élèves consultent ceux qui les concernent.

### 4.1.10. Gestion des paiements

La recherche d'un élève se fait par matricule. Les frais scolaires comprennent une facture d'inscription de 50 000 F CFA et neuf mensualités de 20 000 F CFA, d'octobre à juin. Le montant, la date et le mode de paiement sont renseignés lors du paiement. Le système empêche le double paiement d'une même facture et affiche le statut de chaque facture ainsi que le total payé.

### 4.1.11. Espaces personnels

Chaque utilisateur dispose d'un espace adapté à son rôle :

- **Administrateur et direction** : vue d'ensemble de l'établissement, actions rapides vers les modules, suivi par élève (paiements, bulletin, notes, absences).
- **Professeur** : classes, élèves, saisie des notes, absences, emploi du temps et bulletins.
- **Élève** : informations personnelles, notes, bulletin et emploi du temps.
- **Parent** : suivi de ses enfants, notes, bulletin et paiements.

## 4.2. Besoins techniques

*(Remplace la section 1.2 de la page 11.)*

Les besoins techniques sont les suivants :

- une application web monopage (Angular) communiquant avec une API REST ;
- un backend Spring Boot monolithique, exécuté sur un serveur applicatif embarqué ;
- une base de données relationnelle : H2 en développement, PostgreSQL en production ;
- des migrations de schéma versionnées avec Liquibase ;
- une couche d'accès aux données basée sur JPA/Hibernate ;
- une authentification sans état par jetons JWT et un contrôle d'accès par rôle ;
- le hachage des mots de passe avec BCrypt et le chiffrement des champs sensibles avec AES-256-GCM ;
- un build reproductible avec Maven et npm/Angular CLI ;
- des tests automatisés backend et frontend ;
- une interface responsive adaptée aux différents profils.

## 4.3. Acteurs et rôles

*(Remplace la liste des acteurs de la page 12.)*

| Acteur | Description | Principaux droits |
|---|---|---|
| Administrateur | Responsable technique et fonctionnel | Tous les droits, gestion des comptes, administration, réactivation des comptes désactivés |
| Direction | Responsable pédagogique et administratif | Droits métier identiques à l'administrateur, sans les menus Administration et Entités |
| Professeur | Enseignant | Consultation de ses classes, saisie des notes dans sa spécialité, absences, emploi du temps, bulletins |
| Élève | Apprenant | Consultation de ses informations, notes, bulletin et emploi du temps |
| Parent | Responsable légal | Suivi de ses enfants : notes, bulletin, paiements |

Le rôle « Comptable » mentionné dans la première version du document n'a pas été retenu : la gestion financière est assurée par l'administrateur et la direction.

## 4.4. Cas d'utilisation

*(Remplace la liste de la page 13.)*

Cas d'utilisation principaux :

- S'authentifier et se déconnecter.
- Gérer les comptes utilisateurs (administrateur).
- Réactiver un compte désactivé (administrateur).
- Changer son mot de passe.
- Gérer les élèves.
- Gérer les enseignants.
- Gérer les classes.
- Gérer les matières et les coefficients.
- Affecter les matières aux classes et les enseignants aux couples classe-matière.
- Gérer les inscriptions et l'année scolaire.
- Gérer l'emploi du temps.
- Saisir et consulter les notes.
- Consulter, imprimer les bulletins et modifier l'appréciation.
- Gérer les absences.
- Gérer les paiements et les factures.
- Consulter son espace personnel selon son rôle.

Les cas d'utilisation « Envoyer des notifications », « Gérer la messagerie » et « Gérer les budgets » ne font pas partie du périmètre réalisé ; ils sont reportés dans les perspectives.

## 4.5. Règles de gestion

*(Nouvelle sous-section à insérer après les cas d'utilisation.)*

Les principales règles de gestion implémentées sont les suivantes :

- **Matricule** : `E` ou `P` + initiales + date `jjmmaa`.
- **Comptes automatiques** : identifiant = matricule, mot de passe initial `Passer123`.
- **Année scolaire** : format `AAAA-AAAA`, d'octobre à juillet ; valeur par défaut calculée selon la date courante.
- **Notes** : valeur comprise entre 0 et 20 ; types autorisés : Devoir et Composition ; semestres 1 et 2.
- **Coefficients** : entiers de 1 à 6.
- **Moyenne matière** : `(moyenne des devoirs + composition) / 2`.
- **Moyenne semestrielle** : `Σ(moyenne matière × coefficient) / Σ(coefficient)`.
- **Bulletins** : calcul automatique, rang par classe, absences comptabilisées, appréciation modifiable, impression par semestre.
- **Paiements** : une inscription de 50 000 F et neuf mensualités de 20 000 F d'octobre à juin ; pas de double paiement pour une même facture.
- **Suppressions** : suppression en cascade avec avertissement préalable pour les classes, les élèves et les matières.
- **Sécurité** : cinq échecs de connexion consécutifs désactivent le compte ; seul l'administrateur peut le réactiver ; blocage temporaire de dix minutes.

## 4.6. Sécurité et gestion des accès

*(Remplace la section 4 des pages 22-23.)*

### 4.6.1. Authentification

L'accès à la plateforme est protégé par une authentification par identifiant et mot de passe. L'identifiant correspond au nom d'utilisateur ou, pour les élèves et les enseignants, au matricule généré automatiquement. Les mots de passe sont hachés avec **BCrypt** et ne sont jamais renvoyés par l'API. Après authentification, le serveur délivre un **jeton JWT** signé, utilisé pour les requêtes suivantes ; l'utilisateur est redirigé vers l'espace correspondant à son rôle.

### 4.6.2. Protection contre les tentatives de connexion abusives

Le système limite les attaques par force brute :

- cinq échecs consécutifs entraînent la désactivation du compte ;
- des messages d'avertissement sont affichés à trois, deux et une tentative restante ;
- après désactivation, l'appareil est bloqué pendant dix minutes ;
- seul un administrateur peut réactiver le compte ;
- le compteur est remis à zéro après une connexion réussie, une réactivation ou une réinitialisation du mot de passe.

### 4.6.3. Autorisation et contrôle d'accès

Le contrôle d'accès repose sur un modèle RBAC (Role-Based Access Control). Les routes et les services sont protégés selon le rôle : l'administration est réservée à l'administrateur, tandis que la direction partage les droits métier sans accéder à l'administration technique. Les professeurs sont limités à leurs classes et à leur spécialité. Les élèves et les parents n'accèdent qu'à leurs propres données.

### 4.6.4. Chiffrement des données sensibles

Les données sensibles stockées en base sont chiffrées avec **AES-256-GCM** : adresse des élèves, CIN des enseignants, motif des absences, téléphone des utilisateurs, libellés et modes de paiement, appréciation des bulletins. Le chiffrement et le déchiffrement sont assurés de manière transparente par un convertisseur JPA. La clé est fournie par la variable d'environnement `DOU_SCHOOL_ENCRYPTION_KEY` et doit rester stable ; une procédure de migration chiffre les données existantes de façon idempotente.

### 4.6.5. Autres mesures

- Validation des entrées avec Bean Validation.
- Requêtes paramétrées via JPA/Hibernate contre les injections SQL.
- Échappement des contenus et protection XSS côté Angular.
- En-têtes de sécurité HTTP (CSP, X-Frame-Options, etc.).
- Contrôle des accès aux endpoints selon le rôle.

### 4.6.6. Limites et recommandations

La journalisation technique existe via SLF4J et l'audit JPA des utilisateurs, mais une piste d'audit métier complète n'est pas encore implémentée. Les sauvegardes automatiques et la supervision relèvent de l'exploitation et sont recommandées pour un déploiement en production.

## 4.7. Fiches de séquence corrigées

### 4.7.1. Authentification

**Titre :** Authentification
**Objectif :** permettre à un utilisateur de se connecter et d'accéder à son espace selon son rôle.
**Acteurs :** utilisateur, système.

**Scénario nominal :**

1. L'utilisateur saisit son identifiant (ou son matricule) et son mot de passe.
2. Le système vérifie les informations et l'état du compte.
3. En cas de succès, le système délivre un jeton JWT et redirige l'utilisateur vers son espace.
4. Le compteur d'échecs est remis à zéro.

**Scénarios alternatifs :**

- Identifiants incorrects : message d'erreur et incrémentation du compteur.
- Trois, deux ou une tentative restante : affichage d'un avertissement.
- Cinquième échec : désactivation du compte et blocage temporaire de l'appareil.
- Compte désactivé : message indiquant qu'un administrateur doit réactiver le compte.

### 4.7.2. Saisie des notes

**Titre :** Saisie des notes
**Objectif :** permettre à un professeur d'enregistrer les notes de ses élèves.
**Acteurs :** professeur, système.

**Scénario nominal :**

1. Le professeur s'authentifie.
2. Le système affiche ses classes.
3. Le professeur sélectionne une classe, sa matière de spécialité, le semestre, le type (Devoir ou Composition) et la date.
4. Le système affiche les élèves de la classe.
5. Le professeur saisit une note pour chaque élève.
6. Le système vérifie que la note est comprise entre 0 et 20 et que le professeur est autorisé pour cette classe et cette matière.
7. Le système enregistre les notes et met à jour les moyennes et le bulletin.

**Exceptions :**

- Note invalide : message d'erreur.
- Professeur non autorisé : accès refusé.
- Élève absent de la classe : note refusée.

### 4.7.3. Paiement d'une facture

**Titre :** Paiement d'une facture
**Acteurs :** administrateur ou direction, système.

1. L'utilisateur recherche un élève par son matricule.
2. Le système affiche les dix factures et leur statut.
3. L'utilisateur sélectionne une facture non payée.
4. Le système propose le montant, la date et le mode de paiement.
5. L'utilisateur confirme.
6. Le système enregistre le paiement, met à jour le statut de la facture et le total payé.

**Exception :** facture déjà payée → paiement refusé.

## 4.8. Diagrammes à mettre à jour

- **Figure 1 — Cas d'utilisation global** : retirer le rôle Comptable et le cas « Envoyer des notifications » ; ajouter les inscriptions, l'emploi du temps, les absences, la consultation et l'impression des bulletins, la réactivation des comptes, la gestion du mot de passe, la messagerie, les annonces et les cas du super-administrateur (lister les écoles, choisir l'école active).
- **Figure 2 — Cas d'utilisation de la direction** : distinguer clairement les droits métier de la direction de ceux de l'administrateur.
- **Figure 3 — Diagramme de classes** : intégrer les entités `Utilisateur`/`User`, `Role`, `Eleve`, `Enseignant`, `Classe`, `Matiere`, `ClasseMatiere`, `Inscription`, `Note`, `Bulletin`, `Absence`, `Paiement` et `EmploiDuTemps`. Supprimer le lien direct entre `Classe` et `Matiere` au profit de `ClasseMatiere` ; porter l'année scolaire sur `Inscription` ; supprimer les relations obsolètes avec `AnneeScolaire`.
- **Figure 4 — Authentification** : identifiant/matricule, contrôle des tentatives, JWT, redirection par rôle.
- **Figure 5 — Saisie des notes** : Devoir/Composition, semestre, contrôle 0–20, restriction aux classes et à la spécialité.
- **Ajouter** : diagramme de séquence du paiement et, si possible, de la consultation/impression d'un bulletin.

---

# 5. Partie III — Développement et mise en œuvre : proposition de contenu

*(À rédiger à partir des éléments ci-dessous.)*

## 5.1. Sélections technologiques

Reprendre la section 1 du présent document : Angular 21, Spring Boot 4, Java 21, PostgreSQL/H2, Liquibase, JWT, BCrypt, AES-256-GCM, Maven, npm, JUnit, MockMvc, Vitest, Git/GitHub.

## 5.2. Création des modules

Décrire successivement :

1. **Module comptes et rôles** : utilisateurs, rôles, création automatique des comptes, changement de mot de passe, réactivation.
2. **Module référentiels** : élèves, enseignants, classes, matières, coefficients, affectations classe-matière-enseignant.
3. **Module inscriptions** : date, classe, année scolaire, génération automatique du compte élève.
4. **Module notes** : saisie, contrôle 0–20, types Devoir/Composition, semestres, restrictions du professeur.
5. **Module bulletins** : calculs, moyennes, rang, absences, appréciation, impression S1/S2.
6. **Module absences** : saisie, consultation, suppression.
7. **Module emploi du temps** : grille jours/heures, cours, salles.
8. **Module paiements** : factures, montants, statuts, anti-double paiement.
9. **Module Mon espace** : tableaux de bord et données filtrées par rôle.
10. **Module communication** : annonces, messagerie interne, notifications et flux temps réel.
11. **Module multi-établissements** : entité `Etablissement`, rattachement des données par `etablissement_id`, filtrage Hibernate `@TenantId`, connexion par code ou sous-domaine, sélecteur et écran d'administration du super-administrateur (création, modification, activation/désactivation), unicité des comptes par école, QR et réinitialisation par école.
12. **Module exploitation** : sauvegardes PostgreSQL, supervision, métriques Prometheus et journal d'audit.

## 5.3. Sécurité implémentée

Décrire les mécanismes de la section 4.6 : JWT, BCrypt, AES-256-GCM, anti-bruteforce, RBAC, validation des entrées, séparation ADMIN/DIRECTION.

Ajouter l'isolation multi-établissements :

- claim `etablissementId` dans le jeton JWT et contexte de requête nettoyé systématiquement ;
- filtrage automatique des entités par école et clés d'unicité composites ;
- en-tête de bascule `X-Etablissement-Id` réservé au super-administrateur ;
- jetons QR signés portant l'école, avec compatibilité des anciens jetons ;
- liens publics d'activation et de réinitialisation résolus par clé globale puis replacés dans l'école du compte.

## 5.4. Tests et validation

- Tests unitaires et d'intégration backend avec JUnit 5 et MockMvc.
- Tests de composants frontend avec Vitest.
- Scénarios de bout en bout avec Playwright : authentification, saisie de notes, paiements et reçus, vérification publique des QR, recherche globale, messagerie et sélection d'école par le super-administrateur.
- Scénarios fonctionnels : authentification, création de comptes, saisie de notes, calcul des moyennes, paiements, suppressions avec dépendances, contrôle des accès.
- Vérification de l'isolation multi-établissements : même login dans deux écoles, lecture d'un QR d'une autre école, refus de la bascule pour un utilisateur ordinaire, réinitialisation et activation d'un compte d'une autre école.
- Vérification de la sécurité : compte désactivé après cinq échecs, réactivation par l'administrateur, champs chiffrés en base, absence de mot de passe dans les réponses API.

État de la suite à la date de rédaction : **102 tests unitaires et 393 tests d'intégration** côté backend, **853 tests de composants** côté frontend et **19 scénarios de bout en bout** avec Playwright, tous au vert.

## 5.5. Déploiement et formation

- Build backend avec Maven et frontend avec Angular CLI.
- Base H2 en développement et PostgreSQL en production.
- Migrations Liquibase au démarrage.
- Configuration de la clé de chiffrement via `DOU_SCHOOL_ENCRYPTION_KEY`.
- Configuration multi-écoles : code d'établissement, école par défaut `DOUSCHOOL`, sous-domaines et certificat wildcard.
- Guide utilisateur par rôle et présentation des écrans principaux.

---

# 6. Partie IV — Résultats, impacts et perspectives : proposition de contenu

## 6.1. Évaluation des résultats

Présenter la couverture fonctionnelle : gestion des élèves et enseignants, inscriptions avec année scolaire, classes et matières, notes et bulletins, absences, emploi du temps, paiements, espaces personnels et sécurité. Ajouter des captures d'écran et un tableau de correspondance entre besoins et fonctionnalités livrées.

## 6.2. Obstacles rencontrés

- Gestion de l'intégrité référentielle et des suppressions en cascade.
- Migration des données existantes et chiffrement des champs sensibles.
- Gestion de la clé de chiffrement et de sa stabilité.
- Qualité et cohérence des données scolaires.
- Adaptation de l'interface aux différents rôles.

## 6.3. Avantages et inconvénients

**Avantages :** centralisation, cohérence des données, sécurité renforcée, séparation des rôles, messagerie et annonces intégrées, hébergement de plusieurs écoles dans une seule instance, supervision et sauvegardes outillées, simplicité du déploiement monolithique.

**Inconvénients :** absence de comptabilité générale, dépendance à une clé de chiffrement unique, sauvegardes encore globales (pas de restauration sélective par école), isolation applicative plutôt que physique entre établissements.

## 6.4. Perspectives

- Comptabilité et gestion budgétaire.
- Sauvegardes et restauration par établissement.
- Application mobile ou mode hors ligne.
- Schéma PostgreSQL dédié par école si l'isolation devient une exigence réglementaire.
- Unicité des téléphones parents par établissement.
- Configuration Caddy en wildcard pour le login par sous-domaine réel.
- Tableaux de bord statistiques avancés.

---

# 7. Tableau récapitulatif des corrections

| Section | Correction |
|---|---|
| p. 1 | MySQL → H2 (dev) / PostgreSQL (prod) ; corriger « Sring » ; ajouter Liquibase, Vitest, versions. |
| p. 2 | Ajouter les modules réellement livrés et la sécurité. |
| p. 8 | Supprimer messagerie/notifications et budgets/comptabilité ; ajouter inscriptions, notes, bulletins, absences, emploi du temps, sécurité. |
| p. 10 | Remplacer la communication interne par les modules réels ; ajouter la direction et Mon espace. |
| p. 12 | Supprimer le rôle Comptable ; préciser les droits de la Direction. |
| p. 13 | Retirer les notifications ; reformuler « générer les bulletins ». |
| p. 18 | Remplacer email par identifiant/matricule ; ajouter JWT et anti-bruteforce. |
| p. 20 | Remplacer « examen » par Devoir/Composition ; ajouter semestre, 0–20 et restrictions. |
| p. 22-23 | Remplacer la sécurité générique par BCrypt, AES-256-GCM, JWT, RBAC et anti-bruteforce. |
| Figures | Mettre à jour les cas d'utilisation, le diagramme de classes et les séquences. |
| Parties III-IV | Ajouter les modules, tests, déploiement, résultats et perspectives. |
