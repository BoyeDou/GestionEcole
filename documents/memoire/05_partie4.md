# PARTIE IV — RÉSULTATS, IMPACTS ET PERSPECTIVES

Cette partie évalue la solution réalisée, discute ses apports et ses limites, et présente les perspectives d'évolution.

# CHAPITRE 16 — RÉSULTATS

## 16.1. Rappel des objectifs

Le projet visait à concevoir et à mettre en œuvre une plateforme intégrée de gestion scolaire, en couvrant les processus administratifs, pédagogiques et financiers, avec un niveau de sécurité adapté.

## 16.2. Couverture fonctionnelle

Le tableau 22 met en relation les objectifs et les résultats obtenus.

**Tableau 22 — Résultats par rapport aux objectifs**

| Objectif | Indicateur | Résultat |
|---|---|---|
| Gérer les comptes et les rôles | Comptes, rôles, réactivation | Réalisé |
| Gérer les élèves et les enseignants | CRUD, matricule, compte automatique | Réalisé |
| Gérer les parents | CRUD, téléphone 9 chiffres comme login, liaison élève-parent | Réalisé |
| Gérer les classes et les matières | CRUD, affectations, coefficients | Réalisé |
| Gérer les inscriptions | Date, classe, année scolaire | Réalisé |
| Gérer les notes | Saisie, contrôle 0–20, restrictions | Réalisé |
| Gérer les bulletins | Calculs, rang, appréciation, publication par semestre, impression | Réalisé |
| Gérer les absences | Saisie, consultation, suppression | Réalisé |
| Gérer l'emploi du temps | Grille, cours, salles | Réalisé |
| Gérer les paiements | Factures, statuts, anti-double paiement | Réalisé |
| Sécuriser la plateforme | JWT, BCrypt, AES-256-GCM, RBAC, anti-bruteforce | Réalisé |
| Tester la solution | Tests backend, frontend et fonctionnels | Réalisé |
| Notifications de publication | Notification des élèves et parents à la publication | Réalisé |
| Comptabilité et budgets | — | Non réalisé (perspective) |

## 16.3. Illustration de l'espace Direction

La figure 19 présente l'espace de la direction. On y observe la vue d'ensemble, les actions rapides et le suivi par élève avec les cartes Paiements, Bulletin, Notes et Absences.

![Figure 19 — Mon espace : vue Direction](images/mon-espace-direction.png)

## 16.4. Résultats en matière de sécurité

Les mécanismes suivants ont été mis en œuvre et vérifiés :

- hachage BCrypt des mots de passe et absence d'exposition dans les réponses API ;
- authentification JWT et contrôle des accès par rôle ;
- chiffrement AES-256-GCM des champs sensibles, avec migration des données existantes ;
- désactivation automatique après cinq échecs et réactivation par l'administrateur ;
- restriction des accès de la direction aux fonctions métier, sans administration technique ;
- validation des entrées et requêtes paramétrées.

Ces mesures réduisent les risques de divulgation, d'usurpation et d'accès non autorisé.

## 16.5. Performance et ergonomie

L'application offre des temps de réponse adaptés aux opérations courantes (listes, formulaires, calculs de bulletins). L'interface est responsive et organisée par rôle. Les messages d'erreur ont été améliorés, notamment pour les suppressions et les validations.

## 16.6. Validation par les tests

Les tests backend et frontend ont validé les fonctionnalités prioritaires. Les scénarios fonctionnels ont couvert l'authentification, la saisie des notes, les paiements, les inscriptions et les suppressions. Les anomalies détectées ont été corrigées et des tests de non-régression ont été ajoutés.

# CHAPITRE 17 — DISCUSSION

## 17.1. Obstacles rencontrés

Plusieurs difficultés ont jalonné le projet.

**L'intégrité référentielle.** La suppression d'une entité référencée par d'autres tables provoquait des erreurs. La solution a consisté à encadrer les suppressions par des contrôles, des avertissements et des cascades maîtrisées.

**La migration des données.** Le chiffrement des champs existants et le hachage des anciens mots de passe ont nécessité une procédure idempotente et des tests spécifiques.

**La gestion de la clé de chiffrement.** La clé doit rester stable ; sa perte rendrait les données chiffrées illisibles. Une politique de sauvegarde et de documentation a été recommandée.

**La qualité des données.** Les données de démonstration contenaient des incohérences (élèves sans classe, notes sans matière, libellés artificiels). Des contrôles et des migrations ont été nécessaires.

**L'adaptation de l'interface aux rôles.** La multiplicité des profils a demandé une attention particulière à la navigation et au filtrage des données.

## 17.2. Avantages et inconvénients

Le tableau 23 synthétise les avantages et les limites de la solution.

**Tableau 23 — Avantages et inconvénients**

| Avantages | Inconvénients |
|---|---|
| Centralisation des données scolaires | Absence de messagerie interne |
| Règles métier explicites et calculs automatiques | Absence de comptabilité générale et de budgets |
| Sécurité renforcée (BCrypt, AES, JWT, RBAC) | Dépendance à la clé de chiffrement |
| Séparation claire des rôles | Audit métier et sauvegardes à compléter |
| Architecture monolithique simple à déployer | Montée en charge limitée sans évolution architecturelle |
| Interface adaptée aux profils | Application web uniquement, pas de version mobile native |

## 17.3. Réponses aux questions de recherche

**Quels modèles de conception sont adaptés ?** UML (cas d'utilisation, classes, séquences, activités, états) a permis de représenter les processus et les données. Une architecture monolithique modulaire s'est révélée adaptée.

**Quelle méthodologie ?** Une démarche agile et incrémentale a permis de prioriser les modules et de valider les fonctionnalités progressivement.

**Comment assurer la sécurité ?** Par la combinaison de JWT, BCrypt, AES-256-GCM, RBAC, validation des entrées et protection contre les tentatives de connexion.

**Comment mesurer l'adéquation ?** Par la traçabilité besoins-modules-tests, les tests automatisés et les scénarios fonctionnels.

## 17.4. Limites

Les limites principales sont l'absence de messagerie, de comptabilité, d'audit métier complet et de sauvegardes automatisées. La validation auprès d'un grand nombre d'utilisateurs reste à réaliser. Les tests de charge et d'intrusion approfondis n'ont pas été menés.

# CHAPITRE 18 — PERSPECTIVES

## 18.1. Messagerie interne

L'ajout d'une messagerie interne permettrait d'informer les élèves et les parents des résultats, des absences et des échéances de paiement, en complément des notifications de publication déjà en place.

## 18.2. Comptabilité et budgets

Un module de comptabilité permettrait de suivre les recettes, les dépenses, les budgets et les états financiers, en complément des paiements scolaires.

## 18.3. Audit et sauvegardes

La mise en place d'une piste d'audit métier, de sauvegardes automatiques et d'une procédure de restauration renforcerait la gouvernance et la continuité de service.

## 18.4. Application mobile et mode hors ligne

Une application mobile ou une progressive web app (PWA) avec cache hors ligne faciliterait l'utilisation dans les zones à connectivité limitée.

## 18.5. Multi-établissements et analytique

L'évolution vers une gestion multi-établissements et des tableaux de bord analytiques avancés ouvrirait la voie à un usage à plus grande échelle.

# CONCLUSION GÉNÉRALE

Ce mémoire a présenté la conception et la mise en œuvre de **Dou School**, une plateforme intégrée de gestion d'établissement scolaire. Le travail a couvert l'analyse des besoins, la modélisation UML, la conception d'une architecture monolithique modulaire, le développement des modules, la sécurisation et la validation.

La plateforme centralise les données des élèves, des enseignants, des classes, des matières, des inscriptions, des notes, des bulletins, des absences, des emplois du temps et des paiements. Elle applique des règles métier explicites : matricules automatiques, année scolaire d'octobre à juillet, notes de 0 à 20, coefficients de 1 à 6, calculs de moyennes, factures scolaires et suppressions encadrées.

La sécurité constitue un apport majeur : authentification JWT, hachage BCrypt, chiffrement AES-256-GCM des champs sensibles, contrôle d'accès par rôle et protection contre les tentatives de connexion abusives. Les tests automatisés et les scénarios fonctionnels ont permis de valider les fonctionnalités prioritaires.

Le projet confirme l'intérêt d'une démarche d'ingénierie structurée pour un système de gestion scolaire. Il ouvre également des perspectives : messagerie, comptabilité, audit, sauvegardes automatisées, application mobile et gestion multi-établissements. Ces évolutions permettraient d'étendre la portée de la plateforme tout en conservant les qualités de cohérence, de simplicité et de sécurité qui caractérisent la solution actuelle.

{{PAGEBREAK}}

# BIBLIOGRAPHIE

- SOMMERVILLE, Ian. *Software Engineering*. 10e édition. Pearson, 2016.
- PRESSMAN, Roger S. et MAXIM, Bruce R. *Software Engineering: A Practitioner's Approach*. 9e édition. McGraw-Hill, 2020.
- FOWLER, Martin. *UML Distilled: A Brief Guide to the Standard Object Modeling Language*. 3e édition. Addison-Wesley, 2003.
- FOWLER, Martin. *Microservices*. martinfowler.com, 2014.
- GAMMA, Erich, HELM, Richard, JOHNSON, Ralph et VLISSIDES, John. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, 1994.
- BECK, Kent et al. *Manifesto for Agile Software Development*. 2001.
- SCHWABER, Ken et SUTHERLAND, Jeff. *The Scrum Guide*. 2020.
- OWASP Foundation. *OWASP Top 10 — The Ten Most Critical Web Application Security Risks*. 2021.
- OWASP Foundation. *Application Security Verification Standard (ASVS)*. 2021.
- NIST. *Digital Identity Guidelines — SP 800-63B*. 2017.
- DWORKIN, Morris. *Recommendation for Block Cipher Modes of Operation: Galois/Counter Mode (GCM) and GMAC — SP 800-38D*. NIST, 2007.
- PROVOS, Niels et MAZIÈRES, David. *A Future-Adaptable Password Scheme*. USENIX, 1999.
- JONES, Michael, BRADLEY, John et SAKIMURA, Nat. *JSON Web Token (JWT) — RFC 7519*. IETF, 2015.
- OBJECT MANAGEMENT GROUP. *Unified Modeling Language (UML), version 2.5.1*. 2017.
- ISO/IEC. *ISO/IEC 25010 — Systems and software Quality Requirements and Evaluation (SQuaRE)*. 2011.
- ANGULAR TEAM. *Angular Documentation*. 2025.
- SPRING TEAM. *Spring Boot Reference Documentation*. 2025.
- POSTGRESQL GLOBAL DEVELOPMENT GROUP. *PostgreSQL Documentation*. 2025.
- LIQUIBASE. *Liquibase Documentation*. 2025.
- JHIPSTER. *JHipster Documentation*. 2025.

{{PAGEBREAK}}

# ANNEXES

## Annexe A — Principaux endpoints de l'API

**Tableau 24 — Endpoints principaux**

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/authenticate | Authentification et obtention du jeton |
| GET | /api/account | Compte courant |
| POST | /api/account/change-password | Changement de mot de passe |
| GET/POST/PUT/DELETE | /api/eleves | Gestion des élèves |
| GET/POST/PUT/DELETE | /api/enseignants | Gestion des enseignants |
| GET/POST/PUT/DELETE | /api/classes | Gestion des classes |
| GET/POST/PUT/DELETE | /api/matieres | Gestion des matières |
| GET/POST/PUT/DELETE | /api/inscriptions | Gestion des inscriptions |
| GET/POST/PUT/DELETE | /api/notes | Gestion des notes |
| GET/POST/PUT/DELETE | /api/bulletins | Gestion des bulletins |
| GET/POST/PUT/DELETE | /api/absences | Gestion des absences |
| GET/POST/PUT/DELETE | /api/emploi-du-temps | Gestion de l'emploi du temps |
| GET/POST/PUT/DELETE | /api/paiements | Gestion des paiements |
| GET | /api/mon-espace | Données de l'espace personnel |
| POST | /api/mon-espace/notes | Saisie d'une note depuis l'espace |
| POST | /api/mon-espace/absences | Saisie d'une absence |
| GET | /api/admin/users | Gestion des comptes (administrateur) |

## Annexe B — Cas de tests détaillés

**Tableau 25 — Cas de tests détaillés**

| ID | Précondition | Action | Résultat attendu |
|---|---|---|---|
| TC01 | Compte actif | Saisir identifiant et mot de passe valides | 200, jeton JWT, redirection |
| TC02 | Compte actif | Saisir un mot de passe erroné | 401, message d'erreur, compteur +1 |
| TC03 | Compte avec 4 échecs | Saisir un mot de passe erroné | Compte désactivé, blocage 10 min |
| TC04 | Compte désactivé | Réactivation par l'administrateur | Compte actif, compteur à 0 |
| TC05 | Aucun élève | Créer un élève | 201, matricule et compte créés |
| TC06 | Élève et classe existants | Créer une inscription avec année | 201, inscription visible |
| TC07 | Professeur autorisé | Saisir une note de 15/20 | 201, note visible, moyennes recalculées |
| TC08 | Professeur autorisé | Saisir une note de 25/20 | 400, note refusée |
| TC09 | Professeur non autorisé | Saisir une note | 403, accès refusé |
| TC10 | Notes existantes | Consulter un bulletin | Moyennes et rang conformes |
| TC11 | Notes existantes | Modifier l'appréciation | Appréciation enregistrée |
| TC12 | Facture non payée | Enregistrer un paiement | 201, statut payé, total mis à jour |
| TC13 | Facture déjà payée | Enregistrer un paiement | 400, paiement refusé |
| TC14 | Classe avec inscriptions | Supprimer la classe | Avertissement, cascade, suppression |
| TC15 | Élève avec notes | Supprimer l'élève | Avertissement, cascade, suppression |
| TC16 | Compte direction | Accéder à /api/admin/users | 403, accès refusé |
| TC17 | Élève avec notes | Consulter Mon espace | Notes et absences filtrées |
| TC18 | Bulletin calculé | Imprimer le semestre 1 | Impression du S1 uniquement |

## Annexe C — Guide d'installation

1. Installer Java 21, Node.js et PostgreSQL.
2. Cloner le dépôt du projet.
3. Configurer la base de données et les variables d'environnement, notamment `DOU_SCHOOL_ENCRYPTION_KEY`.
4. Construire le backend avec Maven et le frontend avec Angular CLI.
5. Démarrer l'application et vérifier les migrations Liquibase.
6. Créer le compte administrateur initial et les paramètres de l'établissement.
7. Former les utilisateurs et vérifier les accès par rôle.

## Annexe D — Glossaire

**Tableau 26 — Glossaire**

| Terme | Définition |
|---|---|
| Année scolaire | Période d'octobre à juillet identifiant une année de scolarité |
| Bulletin | Document récapitulant les moyennes et le rang d'un élève |
| Coefficient | Poids d'une matière dans le calcul de la moyenne |
| Inscription | Rattachement d'un élève à une classe pour une année |
| Matricule | Identifiant unique d'un élève ou d'un enseignant |
| Mon espace | Tableau de bord personnel adapté au rôle |
| RBAC | Contrôle d'accès basé sur les rôles |
| Semestre | Période d'évaluation (1 ou 2) |
| JWT | Jeton d'authentification signé |
| Liquibase | Outil de gestion des migrations de base de données |

---

*Fin du mémoire.*
