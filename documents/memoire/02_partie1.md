# PARTIE I — ANALYSE ET CADRE THÉORIQUE

Cette première partie pose le cadre du travail. Elle présente le contexte de la gestion scolaire, la problématique, l'état de l'art, la méthodologie retenue, les objectifs et le périmètre du projet.

# CHAPITRE 1 — CONTEXTE ET PROBLÉMATIQUE

## 1.1. Le contexte éducatif sénégalais

Le système éducatif sénégalais connaît une croissance soutenue des effectifs et une diversification des parcours. Les établissements scolaires, qu'ils soient publics ou privés, doivent gérer simultanément des activités administratives, pédagogiques et financières : inscriptions, constitution des classes, affectation des enseignants, emplois du temps, évaluations, bulletins, absences, frais de scolarité et communication avec les familles.

Ces activités mobilisent plusieurs catégories d'acteurs : la direction, le secrétariat, les enseignants, les élèves, les parents et, selon les établissements, un service comptable. Chaque acteur produit et consulte des informations qui doivent rester cohérentes entre elles. Par exemple, une inscription doit être reliée à une classe, à une année scolaire et à un compte élève ; une note doit être rattachée à un élève, une matière, un semestre et un type d'évaluation ; un paiement doit correspondre à une facture identifiable.

## 1.2. Les processus de gestion d'un établissement

Les principaux processus observés sont les suivants :

- **gestion des élèves** : admission, création du dossier, attribution d'un matricule, inscription dans une classe, suivi du parcours ;
- **gestion des enseignants** : constitution du dossier, affectation aux classes et aux matières, suivi des cours ;
- **gestion pédagogique** : définition des classes et des matières, emplois du temps, saisie des notes, calcul des moyennes, production des bulletins ;
- **gestion des absences** : enregistrement, justification, comptabilisation ;
- **gestion financière** : facturation des frais d'inscription et des mensualités, encaissement, suivi des impayés ;
- **communication** : information des élèves et des parents, diffusion des résultats et des échéances.

Dans la pratique, ces processus sont souvent traités séparément, avec des supports différents et peu de contrôles automatiques.

## 1.3. Limites des pratiques actuelles

Les établissements rencontrent plusieurs difficultés récurrentes.

**La dispersion des données.** Les informations sont réparties entre des registres papier, des tableurs et parfois des logiciels métier non connectés. Cette dispersion rend les mises à jour difficiles et favorise les incohérences : un élève peut être inscrit dans une classe sans que son dossier administratif soit complet, ou une note peut être saisie sans que la matière soit correctement rattachée.

**La charge administrative.** La production manuelle des listes, des bulletins et des états financiers mobilise un temps important et augmente le risque d'erreur. Les calculs de moyennes et de rang sont particulièrement sensibles.

**Le manque de traçabilité.** Il est souvent difficile de savoir qui a modifié une note, un paiement ou une inscription, et à quel moment. Cette absence de traçabilité complique les vérifications et la résolution des litiges.

**La sécurité insuffisante.** Les données personnelles et financières sont rarement protégées par des mécanismes adaptés : mots de passe stockés en clair, accès non différenciés selon les rôles, absence de chiffrement, vulnérabilité aux tentatives de connexion répétées.

**La faible exploitation des données.** Faute d'indicateurs consolidés, la direction dispose de peu d'outils pour suivre les effectifs, les résultats, les absences ou les recouvrements.

## 1.4. Problématique

La problématique centrale a été formulée dans l'introduction générale. Elle peut être précisée ainsi : les établissements scolaires ont besoin d'une plateforme unique, sécurisée et adaptée à leurs règles de gestion, qui couvre l'ensemble du cycle de vie de l'élève — de l'inscription à la production du bulletin — tout en intégrant le suivi des absences et des paiements.

Cette problématique se décline en plusieurs sous-questions :

- Comment modéliser les entités et les relations d'un établissement scolaire de manière cohérente ?
- Comment traduire les règles métier (notes, coefficients, moyennes, factures, années scolaires) en traitements fiables ?
- Comment garantir que chaque acteur n'accède qu'aux données qui le concernent ?
- Comment protéger les données sensibles tout en conservant une utilisation simple ?

## 1.5. Hypothèses et démarche

Les hypothèses de travail sont les suivantes :

1. la centralisation des données et la formalisation des règles métier réduisent les erreurs et améliorent la qualité du service ;
2. une architecture monolithique bien structurée est adaptée à un établissement de taille moyenne et aux contraintes locales ;
3. la sécurité doit être intégrée dès la conception et non ajoutée en fin de projet ;
4. une démarche agile et des tests réguliers permettent de valider progressivement la solution.

La démarche adoptée combine l'analyse des besoins, la modélisation UML, le développement incrémental, la sécurisation et la validation par les tests.

## 1.6. Raison du choix du sujet

Le choix de ce sujet repose sur plusieurs motivations complémentaires.

**Motivation personnelle et académique.** L'intérêt porté aux technologies numériques et à leur rôle dans la transformation des organisations a conduit à s'interroger sur leur application dans le domaine éducatif. Ce sujet permet de mobiliser les connaissances acquises en systèmes d'information, en gestion de projet et en analyse organisationnelle, tout en les confrontant à une problématique réelle. Il constitue également une opportunité de développer des compétences pratiques en conception, en développement et en sécurisation d'une application web.

**Pertinence et actualité du thème.** La digitalisation de l'éducation est aujourd'hui une priorité. Les établissements scolaires cherchent à améliorer la qualité de leurs services en intégrant des outils numériques, alors que les défis liés à la gestion des ressources humaines, matérielles, financières et pédagogiques exigent des solutions intégrées. La crise sanitaire a par ailleurs montré l'importance des plateformes numériques pour assurer la continuité administrative et pédagogique.

**Intérêt pratique et professionnel.** Une plateforme intégrée permet de centraliser les données, d'améliorer la communication interne et de faciliter la prise de décision. Le projet peut servir de modèle reproductible pour d'autres établissements confrontés aux mêmes difficultés de coordination et de suivi. Il répond à un besoin concret : réduire la fragmentation des outils et offrir une solution unique, fiable et évolutive.

**Originalité et apport scientifique.** Peu de travaux universitaires proposent une approche globale et intégrée de la gestion scolaire adaptée au contexte local, couvrant à la fois la scolarité, la pédagogie, les absences, les paiements et la sécurité. Ce mémoire vise à combler ce manque en proposant une analyse des besoins, une démarche de conception et une mise en œuvre concrète.

**Impact social et éducatif.** Au-delà de l'aspect technique, le projet contribue à améliorer la qualité du service éducatif en favorisant la transparence, l'efficacité et la satisfaction des acteurs. Il participe à la modernisation du système éducatif et à l'alignement des établissements sur les standards internationaux de gestion numérique, tout en tenant compte des réalités locales.

En somme, ce sujet combine intérêt personnel, pertinence académique, utilité pratique, originalité et impact social, tout en s'inscrivant dans la dynamique actuelle de digitalisation de l'éducation.

# CHAPITRE 2 — ÉTAT DE L'ART

## 2.1. Les systèmes d'information de gestion scolaire

Un système d'information de gestion scolaire (SIGE) regroupe les applications et les processus qui permettent de gérer les données et les activités d'un établissement. Les solutions existantes varient fortement selon leur périmètre : certaines se concentrent sur la scolarité et les notes, d'autres sur la comptabilité, d'autres encore sur la communication.

Les fonctionnalités attendues d'un SIGE moderne sont généralement les suivantes :

- gestion des dossiers élèves et enseignants ;
- gestion des classes, des matières et des emplois du temps ;
- saisie et consultation des notes ;
- calcul des moyennes et production des bulletins ;
- suivi des absences ;
- gestion des frais de scolarité et des paiements ;
- gestion des comptes et des droits d'accès ;
- tableaux de bord et indicateurs de pilotage.

De nombreuses solutions commerciales existent, mais elles sont souvent coûteuses, peu adaptées aux règles locales ou dépendantes d'une connexion permanente. Les solutions artisanales, quant à elles, manquent de sécurité et de maintenabilité.

## 2.2. Architectures logicielles : monolithe et microservices

Deux grandes approches architecturales dominent les applications web.

**L'architecture monolithique** regroupe l'ensemble des fonctionnalités dans une application unique, déployée comme un seul artefact. Elle offre une grande simplicité de développement, de déploiement et de débogage, ainsi qu'une cohérence transactionnelle naturelle. En contrepartie, elle peut devenir difficile à faire évoluer lorsque le code n'est pas correctement modularisé.

**L'architecture microservices** découpe l'application en services autonomes, déployables indépendamment. Elle favorise la scalabilité et l'isolation des pannes, mais introduit une complexité importante : communication réseau, découverte de services, gestion distribuée des transactions, observabilité et exploitation.

Pour un établissement scolaire de taille moyenne, dont les besoins sont bien identifiés et les volumes maîtrisés, une architecture monolithique **modulairement structurée** constitue un compromis pertinent. Elle permet de livrer rapidement une solution cohérente, tout en laissant la possibilité d'extraire ultérieurement certains modules si les besoins évoluent.

Le projet retient donc un monolithe composé de deux applications : une SPA Angular pour la présentation et une API REST Spring Boot pour la logique métier et l'accès aux données.

## 2.3. Sécurité des données scolaires

Les données scolaires comprennent des informations personnelles (identité, adresse, date de naissance, téléphone), des données pédagogiques (notes, appréciations, absences) et des données financières (factures, paiements). Leur protection repose sur plusieurs principes.

**Authentification.** L'utilisateur doit prouver son identité avant d'accéder au système. Les mots de passe doivent être hachés avec un algorithme robuste (BCrypt, Argon2) et jamais stockés en clair.

**Autorisation.** Le contrôle d'accès basé sur les rôles (RBAC) permet de limiter les actions et les données accessibles selon le profil : administrateur, direction, professeur, élève, parent.

**Confidentialité.** Les données sensibles peuvent être chiffrées au repos, notamment les adresses, les numéros d'identité, les motifs d'absence et les informations de paiement.

**Résistance aux attaques.** Les applications doivent se protéger contre les injections SQL, les attaques XSS, les tentatives de force brute et les accès non autorisés. Les bonnes pratiques incluent la validation des entrées, les requêtes paramétrées, l'échappement des contenus, les en-têtes de sécurité et la limitation des tentatives de connexion.

**Traçabilité.** La journalisation des actions sensibles et l'audit des modifications facilitent la détection des anomalies et la résolution des litiges.

## 2.4. Technologies web modernes

Le projet s'appuie sur des technologies matures et largement documentées.

**Angular** est un framework frontend structuré, fondé sur des composants, des services et une injection de dépendances. Il facilite la construction d'interfaces riches, réactives et maintenables. La séparation entre composants, services et modèles favorise la testabilité.

**Spring Boot** est un framework Java qui simplifie la création d'applications autonomes. Il intègre Spring MVC pour les API REST, Spring Data JPA pour l'accès aux données, Spring Security pour l'authentification et l'autorisation, ainsi que de nombreux modules d'observabilité.

**JPA/Hibernate** assure la persistance des objets Java dans une base relationnelle et permet de définir des contraintes, des relations et des convertisseurs de données.

**PostgreSQL** est un système de gestion de base de données relationnelle robuste, adapté aux applications de gestion. **H2** est utilisé en développement pour sa légèreté et sa simplicité.

**Liquibase** versionne les évolutions du schéma et des données, ce qui garantit la reproductibilité des déploiements.

**JWT** permet une authentification sans état, adaptée aux API REST. **BCrypt** et **AES-GCM** couvrent respectivement le hachage des mots de passe et le chiffrement des données sensibles.

## 2.5. Synthèse et positionnement

L'état de l'art montre qu'il existe de nombreuses solutions de gestion scolaire, mais que leur adéquation au contexte local, leur coût et leur niveau de sécurité sont variables. Le projet se positionne comme une réponse intégrée, open source dans son esprit, modulaire et sécurisée, couvrant les processus essentiels d'un établissement.

Le tableau de synthèse suivant récapitule les choix retenus.

**Tableau 1 — Positionnement technologique du projet**

| Dimension | Choix du projet | Justification |
|---|---|---|
| Architecture | Monolithe modulaire (SPA + API REST) | Simplicité, cohérence, adapté aux ressources locales |
| Frontend | Angular 21 | Composants, réactivité, testabilité |
| Backend | Spring Boot 4 / Java 21 | Maturité, écosystème, sécurité |
| Base de données | PostgreSQL (prod) / H2 (dev) | Robustesse et simplicité de développement |
| Migrations | Liquibase | Reproductibilité |
| Sécurité | JWT, BCrypt, AES-256-GCM, RBAC | Authentification, confidentialité, contrôle d'accès |
| Tests | JUnit 5, MockMvc, Vitest | Couverture backend et frontend |

# CHAPITRE 3 — MÉTHODOLOGIE

## 3.1. Démarche agile et cadre Scrum

Le projet a été conduit selon une démarche agile inspirée de Scrum. Ce choix se justifie par la nature évolutive des besoins, la nécessité de livrer rapidement des fonctionnalités utilisables et l'importance des retours des utilisateurs.

Scrum repose sur des itérations courtes, appelées sprints, au cours desquelles une partie priorisée du produit est développée, testée et présentée. Les rôles comprennent le product owner, le Scrum master et l'équipe de développement. Les artefacts principaux sont le product backlog, le sprint backlog et l'incrément.

Dans le cadre de ce mémoire, le processus a été adapté à un travail individuel : le rôle de product owner a été tenu en lien avec les besoins de l'établissement, et les revues de sprint ont pris la forme de démonstrations et de validations fonctionnelles.

## 3.2. Phases du projet

Le projet s'est déroulé en cinq phases.

**Phase 1 — Analyse des besoins.** Recueil des besoins auprès des acteurs, identification des processus, formalisation des exigences fonctionnelles et non fonctionnelles.

**Phase 2 — Conception.** Modélisation UML, définition de l'architecture, conception de la base de données, spécification des règles de sécurité.

**Phase 3 — Développement.** Mise en place de l'environnement, développement des modules par ordre de priorité, intégration continue des fonctionnalités.

**Phase 4 — Tests et validation.** Tests unitaires, tests d'intégration, tests de composants, scénarios fonctionnels et vérifications de sécurité.

**Phase 5 — Déploiement et documentation.** Préparation des environnements, rédaction du guide d'utilisation et du mémoire.

## 3.3. Modélisation UML

La modélisation UML a été utilisée pour représenter le système sous ses aspects statiques et dynamiques :

- **diagrammes de cas d'utilisation** pour identifier les acteurs et les fonctionnalités ;
- **diagramme de classes** pour décrire la structure des données et les relations ;
- **diagrammes de séquence** pour illustrer les interactions entre les composants lors des processus clés ;
- **diagrammes d'activité** pour représenter les enchaînements de décisions ;
- **diagramme d'états** pour décrire le cycle de vie d'un compte utilisateur ;
- **diagrammes de composants et de déploiement** pour représenter l'architecture physique et logicielle.

## 3.4. Méthodes de validation

La validation combine plusieurs niveaux :

- **tests unitaires** : vérification des règles métier isolées ;
- **tests d'intégration** : vérification des contrôleurs, des repositories et de la persistance ;
- **tests de composants frontend** : vérification du rendu et des interactions ;
- **tests fonctionnels** : exécution de scénarios de bout en bout ;
- **tests de sécurité** : vérification du hachage, du chiffrement, du contrôle d'accès et de la protection contre les tentatives de connexion.

## 3.5. Planning du projet

Le planning prévisionnel est présenté à la figure 1. Il couvre les phases d'analyse, de conception, de développement, de tests et de rédaction.

![Figure 1 — Planning prévisionnel du projet](diagrams/gantt.png)

## 3.6. Gestion des risques

Les principaux risques identifiés et les mesures prises sont présentés dans le tableau 2.

**Tableau 2 — Risques du projet et mesures de maîtrise**

| Risque | Probabilité | Impact | Mesure de maîtrise |
|---|---|---|---|
| Évolution des besoins en cours de projet | Moyenne | Moyen | Démarche agile et validations régulières |
| Mauvaise qualité des données existantes | Élevée | Élevé | Migration contrôlée, contrôles d'intégrité, tests |
| Problème d'intégrité référentielle | Moyenne | Élevé | Contraintes de clés étrangères, suppressions encadrées |
| Perte de la clé de chiffrement | Faible | Critique | Variable d'environnement stable, sauvegarde sécurisée |
| Manque de temps | Moyenne | Moyen | Priorisation du backlog, livraisons incrémentales |
| Faible adoption par les utilisateurs | Moyenne | Moyen | Interface simple, formation, documentation |

# CHAPITRE 4 — OBJECTIFS ET PÉRIMÈTRE

## 4.1. Objectif général

L'objectif général est de concevoir et de mettre en œuvre une plateforme web intégrée de gestion d'établissement scolaire, en appliquant les principes de l'ingénierie logicielle et en garantissant la sécurité et la cohérence des données.

## 4.2. Objectifs spécifiques

Les objectifs spécifiques sont les suivants :

- analyser les besoins fonctionnels et non fonctionnels de l'établissement ;
- modéliser le système avec UML ;
- concevoir une architecture monolithique modulaire ;
- développer les modules de gestion des comptes, des élèves, des enseignants, des classes, des matières, des inscriptions, des notes, des bulletins, des absences, de l'emploi du temps et des paiements ;
- mettre en place une gestion automatique des comptes et des matricules ;
- intégrer la sécurité : authentification JWT, hachage BCrypt, chiffrement AES-256-GCM, contrôle d'accès RBAC et protection contre les tentatives de connexion abusives ;
- définir et implémenter les règles métier : notes de 0 à 20, coefficients de 1 à 6, calcul des moyennes, année scolaire d'octobre à juillet, factures scolaires ;
- mettre en place une stratégie de tests et valider la solution ;
- documenter l'installation, l'utilisation et les perspectives.

## 4.3. Périmètre fonctionnel

Le périmètre retenu comprend :

- gestion des comptes et des rôles ;
- gestion des élèves et des enseignants ;
- gestion des classes, des matières et des affectations ;
- gestion des inscriptions et de l'année scolaire ;
- gestion des notes et des bulletins ;
- gestion des absences ;
- gestion de l'emploi du temps ;
- gestion des paiements et des factures ;
- espaces personnels filtrés par rôle ;
- sécurité et contrôle d'accès.

## 4.4. Hors périmètre

Certaines fonctionnalités ne font pas partie de la version réalisée et sont reportées dans les perspectives :

- messagerie interne ;
- comptabilité générale et gestion budgétaire ;
- gestion documentaire avancée ;
- application mobile native ;
- gestion multi-établissements.

## 4.5. Contraintes

Le projet est soumis à plusieurs contraintes :

- **contraintes techniques** : ressources matérielles limitées, environnement local, nécessité d'une solution légère ;
- **contraintes organisationnelles** : diversité des profils et des habitudes de travail ;
- **contraintes de sécurité** : protection des données personnelles et financières ;
- **contraintes de temps** : délai académique fixé pour la réalisation et la rédaction ;
- **contraintes de qualité** : maintenabilité, lisibilité et testabilité du code.

{{PAGEBREAK}}
