::: center
**RÉPUBLIQUE DU SÉNÉGAL**

*Un Peuple — Un But — Une Foi*

**MINISTÈRE DE L’ENSEIGNEMENT SUPÉRIEUR, DE LA RECHERCHE ET DE L’INNOVATION**

**UNIVERSITÉ NUMÉRIQUE CHEIKH HAMIDOU KANE**

**PÔLE STN**

**MASTER MATHÉMATIQUES APPLIQUÉES ET INFORMATIQUE**

**Parcours : Ingénierie Logicielle**

&nbsp;

**MÉMOIRE DE MASTER**

# PLATEFORME NUMÉRIQUE POUR LA GESTION INTÉGRÉE D’UN ÉTABLISSEMENT SCOLAIRE : DE L’ANALYSE À LA MISE EN ŒUVRE

**Cas de la plateforme Dou School**

&nbsp;

**Présenté par :** Boye Mamadou

**INE :** ET045223

**Sous la direction de :** [Nom et grade du directeur de mémoire]

**Année académique :** 2023/2024
:::

{{PAGEBREAK}}

# DÉCLARATION ANTI-PLAGIAT ET ANTI-FRAUDE

**Je soussigné :**

- **Nom, Prénom :** Boye Mamadou ;
- **INE :** ET045223 ;
- **Date et lieu de naissance :** 12/12/1994 ;

déclare que mon mémoire de master est un document original fruit d’un travail personnel ;

déclare être informé que les lois en vigueur ainsi que le Règlement des Études et des Évaluations de l’Université Numérique Cheikh Hamidou Kane (approuvé par le Conseil académique en sa session du 4 juillet 2018) sanctionnent sévèrement la pratique qui consiste à prétendre être l’auteur d’un travail écrit par une autre personne ;

atteste que les citations d’auteurs apparaissent entre guillemets dans le corps du mémoire ;

atteste que les sources ayant servi à élaborer mon travail de réflexion et de rédaction sont référencées de manière exhaustive et claire dans la bibliographie figurant à la fin du mémoire ;

déclare avoir obtenu les autorisations nécessaires pour la reproduction d’images, d’extraits, figures ou tableaux empruntés à d’autres œuvres ;

déclare savoir que tous les cas de plagiat et de fraude sont passibles de sanctions, allant de l’avertissement jusqu’à l’exclusion de l’UNCHK.

**Fait à Rufisque le …………………………………………**

**Signature :**

{{PAGEBREAK}}

# Remerciements

Je remercie d’abord mon directeur de mémoire pour ses orientations, sa disponibilité et l’attention portée à la cohérence scientifique de ce travail. Ses remarques m’ont aidé à mieux articuler la démarche d’ingénierie logicielle et les choix techniques présentés dans ce mémoire.

J’adresse également mes remerciements aux enseignants du Master Mathématiques Appliquées et Informatique, parcours Ingénierie Logicielle, de l’Université Numérique Cheikh Hamidou Kane. Les connaissances acquises en analyse, en modélisation UML, en architecture et en qualité logicielle ont constitué le socle méthodologique de ce projet.

Je remercie les personnes qui ont contribué à l’examen des besoins de gestion scolaire et à la vérification des scénarios présentés. Leurs observations ont permis de privilégier des règles métier explicites, une présentation lisible des résultats et un cloisonnement strict des informations selon les profils.

Enfin, je remercie ma famille et mes proches pour leur patience et leurs encouragements pendant la réalisation du projet et la rédaction de ce mémoire.

{{PAGEBREAK}}

# Dédicace

À ma famille, pour son soutien constant et la valeur accordée à l’éducation.

À mes enseignants, pour leur exigence et leur accompagnement.

À tous ceux qui contribuent à une utilisation responsable du numérique au service de la qualité de l’enseignement.

{{PAGEBREAK}}

# Résumé

Le présent mémoire décrit l’analyse, la conception, la réalisation et l’évaluation de **Dou School**, une plateforme web destinée à centraliser la gestion d’un établissement scolaire. La problématique de départ concerne la dispersion des données administratives, pédagogiques et financières, les risques d’erreur liés aux traitements manuels et l’absence d’un accès différencié pour les familles.

La démarche repose sur une approche incrémentale et sur une modélisation UML des acteurs, des cas d’utilisation, des interactions et des données. La solution adopte une architecture monolithique organisée autour d’une application Angular et d’une API REST Spring Boot. Elle gère les comptes, les élèves, les enseignants, les parents, les classes, les matières, les inscriptions, les notes, les bulletins, les absences, l’emploi du temps et les paiements. Les bulletins sont publiés par semestre ; leur publication déclenche des notifications internes destinées aux élèves et aux parents. Le parent se connecte au moyen d’un numéro de téléphone de neuf chiffres et consulte uniquement les informations de ses enfants.

Les comptes sont administrés par l’administrateur et la direction : leur création est réservée à ces deux profils, l’identifiant correspond au matricule (ou au téléphone pour un parent) et le mot de passe initial est `Passer123`. La direction dispose des mêmes droits métier que l’administrateur, à l’exception des menus « Entités » et « Administration » et de la gestion des comptes administrateur, ce qui évite toute élévation de privilèges.

La sécurité combine l’authentification JWT, le hachage BCrypt, le chiffrement AES-256-GCM de champs sensibles, un contrôle d’accès par rôle et une protection contre les tentatives répétées de connexion. Le mot de passe initial doit être changé à la première connexion, avec saisie d’une adresse de récupération utilisée pour la réinitialisation par SMTP. Après cinq échecs, le compte est bloqué temporairement pendant quinze minutes, puis se débloque automatiquement : la désactivation définitive est réservée à une décision d’administration. Le jeton est conservé dans le `sessionStorage` du navigateur et les données de mineurs sont traitées selon les principes de la loi sénégalaise n° 2008-12. Les élèves sont archivés plutôt que supprimés, afin de préserver la traçabilité des notes et des paiements ; les paiements sont annulés avec un motif et les actions sensibles sont consignées dans un journal d’audit. Le tableau de bord propose des indicateurs et des graphiques, une recherche globale retrouve élèves, parents, classes et enseignants, et les reçus de paiement comme les bulletins sont générés en PDF avec QR code et vérifiables publiquement. Les familles sont informées par notification, e-mail et SMS, peuvent justifier les absences depuis leur espace, et une messagerie interne permet les échanges directs ou de groupe, avec contacts, demandes, blocage et pièces jointes. Les sauvegardes et leur restauration sont outillées et testées. Le bilan compte 1 313 tests automatisés (475 backend, 838 frontend) avec un taux de réussite de 100 % et une couverture combinée de 74,8 % des lignes backend ; les temps de réponse des listes restent inférieurs à 200 ms. Les principales limites concernent l’absence de notifications push, de comptabilité complète et d’application mobile native.

**Mots-clés :** gestion scolaire, ingénierie logicielle, UML, StarUML, Angular, Spring Boot, sécurité, JWT, chiffrement, récupération de mot de passe.

{{PAGEBREAK}}

# Abstract

This master’s thesis presents the analysis, design, implementation and assessment of **Dou School**, a web platform that centralises school management. The initial problem concerns scattered administrative, academic and financial data, errors caused by manual processing, and the lack of controlled access for families.

The approach follows an incremental process and uses UML to model actors, use cases, interactions and data. The solution adopts a monolithic architecture built around an Angular application and a Spring Boot REST API. It manages accounts, students, teachers, parents, classes, subjects, enrolments, grades, report cards, absences, timetables and payments. Report cards are published by semester; publication generates internal notifications for students and parents. A parent signs in with a nine-digit phone number and can only view information about their own children.

Accounts are administered by the administrator and the management team: only these two profiles may create accounts, the identifier is the registration number (or the phone number for a parent) and the initial password is `Passer123`. The management team has the same business permissions as the administrator, except for the “Entities” and “Administration” menus and the management of administrator accounts, which prevents privilege escalation.

Security combines JWT authentication, BCrypt password hashing, AES-256-GCM encryption of sensitive fields, role-based access control and protection against repeated login attempts. The initial password must be changed at first login, together with a recovery email address used for SMTP-based reset. After five failures, the account is temporarily locked for fifteen minutes and then unlocks automatically; permanent deactivation is reserved for an administrative decision. The token is kept in the browser `sessionStorage`, and minors’ data are processed according to the principles of Senegalese law No. 2008-12. Students are archived rather than deleted, so that grades and payments remain traceable; payments are cancelled with a reason and sensitive actions are recorded in an audit log. The dashboard provides indicators and charts, a global search finds students, parents, classes and teachers, and payment receipts as well as report cards are generated as PDF files with QR codes and can be verified publicly. Families are informed by notification, email and SMS, can justify absences from their personal space, and an internal messaging system supports direct and group conversations, with contacts, requests, blocking and attachments. Backup and restore procedures are tooled and tested. The assessment includes 1,313 automated tests (475 backend, 838 frontend) with a 100% pass rate and 74.8% combined backend line coverage; list response times remain below 200 ms. The main limitations concern the absence of push notifications, full accounting and a native mobile application.

**Keywords:** school management, software engineering, UML, StarUML, Angular, Spring Boot, security, JWT, encryption, password recovery.

{{PAGEBREAK}}

# Avant-propos

Ce mémoire est présenté en vue de l’obtention du Master Mathématiques Appliquées et Informatique, parcours Ingénierie Logicielle. Il rend compte d’un travail de conception et de réalisation logicielle appliqué à la gestion d’un établissement scolaire.

Le document ne se limite pas à l’exposition des technologies employées. Il présente la démarche qui relie le diagnostic initial, l’analyse des besoins, la modélisation UML, les choix d’architecture, l’implémentation et l’évaluation. La plateforme Dou School sert de support concret à cette démarche et les exemples retenus correspondent aux modules effectivement développés.

Les choix décrits ont été guidés par quatre exigences : cohérence des données, séparation des responsabilités, protection des informations personnelles et possibilité de faire évoluer l’application par incréments. Les fonctionnalités non réalisées sont signalées comme des perspectives et non comme des acquis.

La rédaction s'appuie sur une analyse personnelle du contexte et des besoins de l'établissement, ainsi que sur des choix techniques explicités et justifiés. Les références théoriques et documentaires sont indiquées entre crochets dans le corps du texte et reprises dans la bibliographie. Les modèles UML sont fournis sous forme de projets StarUML afin de permettre leur examen et leur réutilisation.

{{PAGEBREAK}}

# Sigles et abréviations

| Abréviation | Signification |
|---|---|
| AES | Advanced Encryption Standard |
| API | Application Programming Interface |
| BCrypt | Algorithme adaptatif de hachage de mots de passe |
| CRUD | Create, Read, Update, Delete |
| GCM | Galois/Counter Mode |
| HTTP | HyperText Transfer Protocol |
| IDE | Integrated Development Environment |
| JPA | Java Persistence API |
| JSON | JavaScript Object Notation |
| JWT | JSON Web Token |
| RBAC | Role-Based Access Control |
| REST | Representational State Transfer |
| SGBD | Système de gestion de base de données |
| SMTP | Simple Mail Transfer Protocol |
| SPA | Single Page Application |
| SQL | Structured Query Language |
| UML | Unified Modeling Language |
| XSS | Cross-Site Scripting |

{{PAGEBREAK}}

# Table des matières

{{SOMMAIRE}}

{{PAGEBREAK}}

# Liste des figures

{{LISTE_FIGURES}}

{{PAGEBREAK}}

# Liste des tableaux

{{LISTE_TABLEAUX}}

{{PAGEBREAK}}

# INTRODUCTION GÉNÉRALE

La gestion d’un établissement scolaire mobilise des informations nombreuses et interdépendantes : identité des élèves et des enseignants, organisation des classes, évaluations, présences, paiements et communication avec les familles. Lorsque ces informations sont dispersées entre des registres, des tableurs et des échanges informels, leur mise à jour devient lente et leur fiabilité difficile à démontrer. Cette dispersion pénalise aussi la confidentialité, car il devient complexe de déterminer qui consulte ou modifie une donnée.

L’ingénierie logicielle fournit un cadre pour traiter ce type de problème de manière structurée. Elle ne se réduit pas à la production d’un programme : elle exige l’analyse explicite des besoins, la définition de règles de gestion vérifiables, la maîtrise de l’architecture, la validation et la maintenance [SOM16] [PRE20]. Appliquée à la gestion scolaire, cette démarche permet de passer d’une juxtaposition de fichiers à un système cohérent dans lequel chaque information possède une source identifiable et chaque utilisateur un périmètre d’accès défini.

Le projet **Dou School** s’inscrit dans ce cadre. Il vise à proposer une plateforme web intégrée pour les activités administratives, pédagogiques et financières d’un établissement. L’application rassemble les référentiels scolaires, les inscriptions, les notes, les bulletins, les absences, l’emploi du temps et les paiements. Elle distingue les responsabilités de l’administrateur, de la direction, du professeur, de l’élève et du parent, afin que l’accès aux données reste proportionné au rôle exercé.

La problématique centrale est formulée ainsi :

> **Comment concevoir et mettre en œuvre une plateforme numérique intégrée de gestion scolaire qui centralise les données, fiabilise les traitements et protège les informations, tout en restant adaptée aux contraintes d’exploitation d’un établissement ?**

Cette question appelle quatre objectifs complémentaires. Le premier consiste à analyser les processus et à formaliser les besoins. Le deuxième est de concevoir une architecture et des modèles UML cohérents avec ces besoins. Le troisième porte sur la réalisation des modules et l’intégration de la sécurité. Le dernier consiste à évaluer le résultat à l’aide de tests et de scénarios vérifiables, puis à identifier les limites de la solution.

L'étude s'appuie sur une démarche incrémentale. Les modèles stabilisent les concepts et les interactions avant leur traduction en composants logiciels. Les règles sensibles — calcul des moyennes, publication des bulletins, liaison parent-enfant, facturation et archivage des élèves — sont examinées séparément afin d'éviter les fonctions implicites ou contradictoires.

Le mémoire est organisé en **quatre chapitres**, conformément au modèle de rapport retenu. Le premier présente le cadre général, l’état de l’art, la méthodologie et les objectifs. Le deuxième décrit l’analyse et la conception UML de la plateforme. Le troisième expose les technologies, la réalisation, les tests et le déploiement. Le quatrième évalue les résultats, discute les limites et propose des perspectives. Une conclusion générale, un glossaire, une bibliographie et des annexes complètent le document.

{{PAGEBREAK}}

# CHAPITRE 1 — ANALYSE ET CADRE THÉORIQUE

Cette première partie pose le cadre du travail. Elle présente le contexte de la gestion scolaire, la problématique, l'état de l'art, la méthodologie retenue, les objectifs et le périmètre du projet.


## 1.1. Contexte et problématique


### 1.1.1. Le contexte éducatif sénégalais

Le système éducatif sénégalais connaît une croissance soutenue des effectifs et une diversification des parcours. Les établissements scolaires, qu'ils soient publics ou privés, doivent gérer simultanément des activités administratives, pédagogiques et financières : inscriptions, constitution des classes, affectation des enseignants, emplois du temps, évaluations, bulletins, absences, frais de scolarité et communication avec les familles.

Ces activités mobilisent plusieurs catégories d'acteurs : la direction, le secrétariat, les enseignants, les élèves, les parents et, selon les établissements, un service comptable. Chaque acteur produit et consulte des informations qui doivent rester cohérentes entre elles. Par exemple, une inscription doit être reliée à une classe, à une année scolaire et à un compte élève ; une note doit être rattachée à un élève, une matière, un semestre et un type d'évaluation ; un paiement doit correspondre à une facture identifiable.

### 1.1.2. Les processus de gestion d'un établissement

Les principaux processus observés sont les suivants :

- **gestion des élèves** : admission, création du dossier, attribution d'un matricule, inscription dans une classe, suivi du parcours ;
- **gestion des enseignants** : constitution du dossier, affectation aux classes et aux matières, suivi des cours ;
- **gestion pédagogique** : définition des classes et des matières, emplois du temps, saisie des notes, calcul des moyennes, production des bulletins ;
- **gestion des absences** : enregistrement, justification, comptabilisation ;
- **gestion financière** : facturation des frais d'inscription et des mensualités, encaissement, suivi des impayés ;
- **communication** : information des élèves et des parents, diffusion des résultats et des échéances.

Dans la pratique, ces processus sont souvent traités séparément, avec des supports différents et peu de contrôles automatiques.

### 1.1.3. Limites des pratiques actuelles

Les établissements rencontrent plusieurs difficultés récurrentes.

**La dispersion des données.** Les informations sont réparties entre des registres papier, des tableurs et parfois des logiciels métier non connectés. Cette dispersion rend les mises à jour difficiles et favorise les incohérences : un élève peut être inscrit dans une classe sans que son dossier administratif soit complet, ou une note peut être saisie sans que la matière soit correctement rattachée.

**La charge administrative.** La production manuelle des listes, des bulletins et des états financiers mobilise un temps important et augmente le risque d'erreur. Les calculs de moyennes et de rang sont particulièrement sensibles.

**Le manque de traçabilité.** Il est souvent difficile de savoir qui a modifié une note, un paiement ou une inscription, et à quel moment. Cette absence de traçabilité complique les vérifications et la résolution des litiges.

**La sécurité insuffisante.** Les données personnelles et financières sont rarement protégées par des mécanismes adaptés : mots de passe stockés en clair, accès non différenciés selon les rôles, absence de chiffrement, vulnérabilité aux tentatives de connexion répétées.

**La faible exploitation des données.** Faute d'indicateurs consolidés, la direction dispose de peu d'outils pour suivre les effectifs, les résultats, les absences ou les recouvrements.

### 1.1.4. Problématique

La problématique centrale a été formulée dans l'introduction générale. Elle peut être précisée ainsi : les établissements scolaires ont besoin d'une plateforme unique, sécurisée et adaptée à leurs règles de gestion, qui couvre l'ensemble du cycle de vie de l'élève — de l'inscription à la production du bulletin — tout en intégrant le suivi des absences et des paiements.

Cette problématique se décline en plusieurs sous-questions :

- Comment modéliser les entités et les relations d'un établissement scolaire de manière cohérente ?
- Comment traduire les règles métier (notes, coefficients, moyennes, factures, années scolaires) en traitements fiables ?
- Comment garantir que chaque acteur n'accède qu'aux données qui le concernent ?
- Comment protéger les données sensibles tout en conservant une utilisation simple ?

### 1.1.5. Hypothèses et démarche

Cette démarche s’inscrit dans une exigence de qualité logicielle : les caractéristiques retenues — adéquation fonctionnelle, fiabilité, sécurité, maintenabilité et utilisabilité — sont examinées en référence au modèle de qualité ISO/IEC 25010 [ISO11].


Les hypothèses de travail sont les suivantes :

1. la centralisation des données et la formalisation des règles métier réduisent les erreurs et améliorent la qualité du service ;
2. une architecture monolithique bien structurée est adaptée à un établissement de taille moyenne et aux contraintes locales ;
3. la sécurité doit être intégrée dès la conception et non ajoutée en fin de projet ;
4. une démarche agile et des tests réguliers permettent de valider progressivement la solution.

La démarche adoptée combine l'analyse des besoins, la modélisation UML, le développement incrémental, la sécurisation et la validation par les tests.

### 1.1.6. Raison du choix du sujet

Le choix de ce sujet repose sur plusieurs motivations complémentaires.

**Motivation personnelle et académique.** L'intérêt porté aux technologies numériques et à leur rôle dans la transformation des organisations a conduit à s'interroger sur leur application dans le domaine éducatif. Ce sujet permet de mobiliser les connaissances acquises en systèmes d'information, en gestion de projet et en analyse organisationnelle, tout en les confrontant à une problématique réelle. Il constitue également une opportunité de développer des compétences pratiques en conception, en développement et en sécurisation d'une application web.

**Pertinence et actualité du thème.** La digitalisation de l'éducation est aujourd'hui une priorité. Les établissements scolaires cherchent à améliorer la qualité de leurs services en intégrant des outils numériques, alors que les défis liés à la gestion des ressources humaines, matérielles, financières et pédagogiques exigent des solutions intégrées. La crise sanitaire a par ailleurs montré l'importance des plateformes numériques pour assurer la continuité administrative et pédagogique.

**Intérêt pratique et professionnel.** Une plateforme intégrée permet de centraliser les données, d'améliorer la communication interne et de faciliter la prise de décision. Le projet peut servir de modèle reproductible pour d'autres établissements confrontés aux mêmes difficultés de coordination et de suivi. Il répond à un besoin concret : réduire la fragmentation des outils et offrir une solution unique, fiable et évolutive.

**Originalité et apport scientifique.** Les synthèses disponibles sur les SIGE [ABD14] [FOR19] [UNS20] montrent que les travaux se concentrent surtout sur l'adoption, la qualité des données et le pilotage national, et que peu d'entre eux documentent la conception complète d'une plateforme d'établissement intégrant scolarité, pédagogie, paiements et sécurité dans un contexte ouest-africain. Ce mémoire vise à combler ce manque en proposant une analyse des besoins, une démarche de conception et une mise en œuvre concrète, évaluée par des tests et des mesures.

**Impact social et éducatif.** Au-delà de l'aspect technique, le projet contribue à améliorer la qualité du service éducatif en favorisant la transparence, l'efficacité et la satisfaction des acteurs. Il participe à la modernisation du système éducatif et à l'alignement des établissements sur les standards internationaux de gestion numérique, tout en tenant compte des réalités locales.

En somme, ce sujet combine intérêt personnel, pertinence académique, utilité pratique, originalité et impact social, tout en s'inscrivant dans la dynamique actuelle de digitalisation de l'éducation.


## 1.2. État de l’art et positionnement


### 1.2.1. Les systèmes d'information de gestion scolaire

Un système d'information de gestion scolaire (SIGE), souvent désigné par l'expression anglaise *Education Management Information System* (EMIS), regroupe les applications, les données et les processus qui permettent de collecter, d'intégrer, de traiter et de diffuser l'information scolaire pour appuyer la décision et la gestion [ABD14] [UNS20]. La Banque mondiale observe que peu de systèmes éducatifs disposent d'un EMIS réellement complet et opérationnel [ABD14]. Les travaux universitaires disponibles portent davantage sur les facteurs d'adoption, la qualité des données, les usages décisionnels ou l'accompagnement du changement que sur la conception d'une plateforme intégrée propre à un établissement [FOR19] [UNS20]. C'est précisément dans cet espace que se situe Dou School : non pas un système national, mais une plateforme locale, maîtrisable et adaptée aux règles d'un établissement.

Les fonctionnalités attendues d'un SIGE moderne sont généralement les suivantes :

- gestion des dossiers élèves et enseignants ;
- gestion des classes, des matières et des emplois du temps ;
- saisie et consultation des notes ;
- calcul des moyennes et production des bulletins ;
- suivi des absences ;
- gestion des frais de scolarité et des paiements ;
- gestion des comptes et des droits d'accès ;
- tableaux de bord et indicateurs de pilotage.

Quatre solutions permettent de situer le projet : PRONOTE, OpenEduCat, SIMEN et Planète 3.

#### 1.2.1.1. PRONOTE (Index Education)

PRONOTE est un logiciel de vie scolaire édité par la société française Index Education, destiné aux collèges et aux lycées. Il regroupe les notes et les appréciations, les absences et les retards, les punitions, les bulletins, le cahier de textes, l'emploi du temps et la communication avec les familles [IND26]. C'est une solution propriétaire, commercialisée sous licence par établissement, avec un hébergement assuré par l'éditeur ou installé dans l'établissement. Sa force réside dans la couverture très complète de la vie scolaire et dans sa maturité. En revanche, son paramétrage est fortement lié au système éducatif français (compétences, livret scolaire) ; son coût, sa fermeture et la dépendance à l'éditeur limitent son adaptation à des règles locales spécifiques, notamment la facturation, les matricules ou l'année scolaire sénégalaise.

#### 1.2.1.2. OpenEduCat

OpenEduCat est un ERP éducatif open source construit sur le framework Odoo. Son édition communautaire est distribuée sous licence LGPL-3.0 ; elle propose plus de soixante-dix modules couvrant la gestion des étudiants, les admissions, les cours, les notes, les examens, les présences, l'emploi du temps, les frais de scolarité, la bibliothèque, le LMS et la relation avec les familles [OPE26]. Il peut être installé dans le cloud ou sur site. Sa modularité et l'ouverture du code constituent des atouts. En contrepartie, la plateforme est volumineuse, son installation et son paramétrage exigent une compétence Odoo, et l'adaptation fine aux règles d'un établissement donné reste un travail de développement.

#### 1.2.1.3. SIMEN (Sénégal)

Le SIMEN (Système d'Information et de Management de l'Éducation Nationale) est le service du ministère de l'Éducation nationale du Sénégal chargé de concevoir et d'exploiter le système d'information éducatif national [MEN26]. Il repose sur un identifiant unique (IEN) attribué aux élèves, aux enseignants et aux parents, et sur un portail unifié donnant accès aux services numériques. Il vise le pilotage national : gestion des carrières, affectations, parcours des élèves, examens, communication et ressources numériques. Il s'agit donc d'un dispositif public, centralisé et destiné à l'ensemble du système éducatif. Son périmètre dépasse celui d'un établissement, mais sa standardisation nationale laisse peu de place à des règles locales spécifiques ; son déploiement dépend par ailleurs des orientations publiques et de l'infrastructure disponible.

#### 1.2.1.4. Planète 3 (Sénégal)

Planète 3 est la plateforme numérique de gestion scolaire lancée par le ministère de l'Éducation nationale en octobre 2025. Présentée comme un « Paquet de logiciels académiques normalisés pour les établissements et écoles » (PLANETE), elle réunit un espace élève (notes, progrès), un module enseignant (absences, bulletins), un espace parent, un module chef d'établissement et un module de management pour les inspections et le niveau central [MEN25]. Elle intègre la digitalisation des paiements, une application mobile et des tableaux de bord, du préscolaire au secondaire. Sa force est l'intégration à l'échelle nationale et la couverture de tous les cycles. Ses limites, pour un établissement privé ou doté de règles propres, sont la standardisation nationale, la dépendance à la connectivité et une marge de personnalisation réduite.

#### 1.2.1.5. Comparaison et positionnement de Dou School

Le tableau 1 compare les quatre solutions selon six critères : l'origine et le modèle de distribution, le périmètre fonctionnel, l'adaptabilité aux règles locales, la sécurité, le coût d'accès et le contexte d'usage.

**Tableau 1 — Comparaison des solutions de gestion scolaire**

| Critère | PRONOTE | OpenEduCat | SIMEN | Planète 3 | Dou School |
|---|---|---|---|---|---|
| Origine et modèle | Éditeur privé français ; propriétaire | Open source (LGPL-3.0), sur Odoo | Service public sénégalais | Plateforme publique sénégalaise | Projet académique, open source, auto-hébergé |
| Périmètre | Vie scolaire complète : notes, absences, bulletins, emploi du temps, communication | ERP large : SIS, notes, examens, frais, LMS, RH | Pilotage national, identité numérique, parcours, examens | Notes, absences, bulletins, paiements, tableaux de bord | Scolarité, notes, bulletins, absences, emploi du temps, paiements, parents, notifications |
| Adaptabilité | Faible (paramétrage français) | Moyenne (modules à configurer ou développer) | Faible (standard national) | Faible à moyenne (standard national) | Forte (règles locales : matricule, année, coefficients, factures) |
| Sécurité | Mature, conformité RGPD | RBAC et audit selon le déploiement | Cadre public, identifiant unique | Cadre public, authentification Microsoft Education | BCrypt, AES-256-GCM, JWT, RBAC, blocage temporaire, changement obligatoire |
| Coût | Licence par établissement | Édition libre ; services payants | Service public | Service public | Coût d'infrastructure uniquement |
| Contexte visé | Collèges et lycées français | Établissements de taille moyenne à grande | Système éducatif national | Établissements publics sénégalais | Un établissement, public ou privé, à règles propres |

Dou School ne prétend pas remplacer un système national ni un ERP complet. Il se positionne comme une plateforme **locale**, **intégrable** et **maîtrisable**, destinée à un établissement qui souhaite centraliser ses processus sans acquérir une solution propriétaire lourde. Sa valeur ajoutée tient à quatre éléments : des règles de gestion explicites et adaptées au terrain (matricule, année scolaire d'octobre à juillet, coefficients de 1 à 6, dix factures) ; un cloisonnement par rôle vérifié côté serveur ; une sécurité proportionnée aux données de mineurs (chiffrement, changement de mot de passe obligatoire, blocage temporaire, traçabilité) ; un déploiement simple (monolithe, Docker, PostgreSQL). Ses limites sont assumées : pas de gestion multi-établissements, pas de LMS, pas de comptabilité générale.

### 1.2.2. Architectures logicielles : monolithe et microservices

Deux grandes approches architecturales dominent les applications web.

**L'architecture monolithique** regroupe l'ensemble des fonctionnalités dans une application unique, déployée comme un seul artefact. Elle offre une grande simplicité de développement, de déploiement et de débogage, ainsi qu'une cohérence transactionnelle naturelle. En contrepartie, elle peut devenir difficile à faire évoluer lorsque le code n'est pas correctement modularisé.

**L'architecture microservices** découpe l'application en services autonomes, déployables indépendamment. Elle favorise la scalabilité et l'isolation des pannes, mais introduit une complexité importante : communication réseau, découverte de services, gestion distribuée des transactions, observabilité et exploitation.

Pour un établissement scolaire de taille moyenne, dont les besoins sont bien identifiés et les volumes maîtrisés, une architecture monolithique **modulairement structurée** constitue un compromis pertinent. Elle permet de livrer rapidement une solution cohérente, tout en laissant la possibilité d'extraire ultérieurement certains modules si les besoins évoluent.

Le projet retient donc un monolithe composé de deux applications : une SPA Angular pour la présentation et une API REST Spring Boot pour la logique métier et l'accès aux données.

### 1.2.3. Sécurité des données scolaires

L’analyse des menaces prend appui sur les catégories de risques web recensées par l’OWASP [OWA21], notamment les défaillances de contrôle d’accès, les erreurs d’identification et l’exposition de données sensibles.


Les données scolaires comprennent des informations personnelles (identité, adresse, date de naissance, téléphone), des données pédagogiques (notes, appréciations, absences) et des données financières (factures, paiements). Leur protection repose sur plusieurs principes.

**Authentification.** L'utilisateur doit prouver son identité avant d'accéder au système. Les mots de passe doivent être hachés avec un algorithme robuste (BCrypt, Argon2) et jamais stockés en clair.

**Autorisation.** Le contrôle d'accès basé sur les rôles (RBAC) permet de limiter les actions et les données accessibles selon le profil : administrateur, direction, professeur, élève, parent.

**Confidentialité.** Les données sensibles peuvent être chiffrées au repos, notamment les adresses, les numéros d'identité, les motifs d'absence et les informations de paiement.

**Résistance aux attaques.** Les applications doivent se protéger contre les injections SQL, les attaques XSS, les tentatives de force brute et les accès non autorisés. Les bonnes pratiques incluent la validation des entrées, les requêtes paramétrées, l'échappement des contenus, les en-têtes de sécurité et la limitation des tentatives de connexion.

**Traçabilité.** La journalisation des actions sensibles et l'audit des modifications facilitent la détection des anomalies et la résolution des litiges.

**Cadre juridique.** Au Sénégal, la protection des données personnelles est encadrée par la loi n° 2008-12 du 25 janvier 2008 [SEN08]. Elle impose des finalités légitimes, la proportionnalité de la collecte, des mesures de sécurité et le respect des droits des personnes. Le traitement de données de mineurs renforce ces exigences et justifie un cloisonnement strict des accès.

### 1.2.4. Technologies web modernes

Le projet s'appuie sur des technologies matures et largement documentées.

**Angular** est un framework frontend structuré, fondé sur des composants, des services et une injection de dépendances. Il facilite la construction d'interfaces riches, réactives et maintenables. La séparation entre composants, services et modèles favorise la testabilité.

**Spring Boot** est un framework Java qui simplifie la création d'applications autonomes. Il intègre Spring MVC pour les API REST, Spring Data JPA pour l'accès aux données, Spring Security pour l'authentification et l'autorisation, ainsi que de nombreux modules d'observabilité.

**JPA/Hibernate** assure la persistance des objets Java dans une base relationnelle et permet de définir des contraintes, des relations et des convertisseurs de données.

**PostgreSQL** est un système de gestion de base de données relationnelle robuste, adapté aux applications de gestion. **H2** est utilisé en développement pour sa légèreté et sa simplicité.

**Liquibase** versionne les évolutions du schéma et des données, ce qui garantit la reproductibilité des déploiements.

**JWT** permet une authentification sans état, adaptée aux API REST. **BCrypt** et **AES-GCM** couvrent respectivement le hachage des mots de passe et le chiffrement des données sensibles.

### 1.2.5. Synthèse et positionnement

L'état de l'art met en évidence quatre familles de solutions. PRONOTE couvre très complètement la vie scolaire mais reste propriétaire, coûteux et calibré sur le système français [IND26]. OpenEduCat offre une base open source riche, mais sa complexité et son socle Odoo alourdissent son adoption par un petit établissement [OPE26]. SIMEN et Planète 3 répondent à une logique nationale de pilotage et de standardisation, qui laisse peu de place aux règles propres d'un établissement [MEN25] [MEN26]. Dou School se positionne entre ces extrêmes : une plateforme locale, open source dans son esprit, modulaire et sécurisée, qui couvre les processus essentiels d'un établissement et reste paramétrable.

Le tableau 1 récapitule cette comparaison. Le tableau 2 récapitule, quant à lui, les choix technologiques retenus.

**Tableau 2 — Positionnement technologique du projet**

| Dimension | Choix du projet | Justification |
|---|---|---|
| Architecture | Monolithe modulaire (SPA + API REST) | Simplicité, cohérence, adapté aux ressources locales |
| Frontend | Angular 21 | Composants, réactivité, testabilité |
| Backend | Spring Boot 4 / Java 21 | Maturité, écosystème, sécurité |
| Base de données | PostgreSQL (prod) / H2 (dev) | Robustesse et simplicité de développement |
| Migrations | Liquibase | Reproductibilité |
| Sécurité | JWT, BCrypt, AES-256-GCM, RBAC | Authentification, confidentialité, contrôle d'accès |
| Tests | JUnit 5, MockMvc, Vitest | Couverture backend et frontend |


## 1.3. Méthodologie de conduite du projet


### 1.3.1. Démarche agile et cadre Scrum

Le choix d’une conduite incrémentale s’appuie sur le principe de livraison fréquente de logiciels utilisables et sur la collaboration continue avec les utilisateurs [BEC01] [SCH20].


Le projet a été conduit selon une démarche agile inspirée de Scrum. Ce choix se justifie par la nature évolutive des besoins, la nécessité de livrer rapidement des fonctionnalités utilisables et l'importance des retours des utilisateurs.

Scrum repose sur des itérations courtes, appelées sprints, au cours desquelles une partie priorisée du produit est développée, testée et présentée. Les rôles comprennent le product owner, le Scrum master et l'équipe de développement. Les artefacts principaux sont le product backlog, le sprint backlog et l'incrément.

Dans le cadre de ce mémoire, le processus a été adapté à un travail individuel : le rôle de product owner a été tenu en lien avec les besoins de l'établissement, et les revues de sprint ont pris la forme de démonstrations et de validations fonctionnelles.

### 1.3.2. Phases du projet

Le projet s'est déroulé en cinq phases.

**Phase 1 — Analyse des besoins.** Recueil des besoins auprès des acteurs, identification des processus, formalisation des exigences fonctionnelles et non fonctionnelles.

**Phase 2 — Conception.** Modélisation UML, définition de l'architecture, conception de la base de données, spécification des règles de sécurité.

**Phase 3 — Développement.** Mise en place de l'environnement, développement des modules par ordre de priorité, intégration continue des fonctionnalités.

**Phase 4 — Tests et validation.** Tests unitaires, tests d'intégration, tests de composants, scénarios fonctionnels et vérifications de sécurité.

**Phase 5 — Déploiement et documentation.** Préparation des environnements, rédaction du guide d'utilisation et du mémoire.

### 1.3.3. Modélisation UML

La notation retenue suit les concepts normalisés d’UML 2.5.1 [OMG17]. Les diagrammes sont construits avec **StarUML** et conservés dans un projet `.mdj` modifiable ; les illustrations du document sont produites à partir de ces mêmes modèles. UML est utilisé comme un langage de communication entre l’analyse et la réalisation, et non comme une documentation détachée du code [FOW03].


La modélisation UML a été utilisée pour représenter le système sous ses aspects statiques et dynamiques :

- **diagrammes de cas d'utilisation** pour identifier les acteurs et les fonctionnalités ;
- **diagramme de classes** pour décrire la structure des données et les relations ;
- **diagrammes de séquence** pour illustrer les interactions entre les composants lors des processus clés ;
- **diagrammes d'activité** pour représenter les enchaînements de décisions ;
- **diagramme d'états** pour décrire le cycle de vie d'un compte utilisateur ;
- **diagrammes de composants et de déploiement** pour représenter l'architecture physique et logicielle.

### 1.3.4. Méthodes de validation

La validation combine plusieurs niveaux :

- **tests unitaires** : vérification des règles métier isolées ;
- **tests d'intégration** : vérification des contrôleurs, des repositories et de la persistance ;
- **tests de composants frontend** : vérification du rendu et des interactions ;
- **tests fonctionnels** : exécution de scénarios de bout en bout ;
- **tests de sécurité** : vérification du hachage, du chiffrement, du contrôle d'accès et de la protection contre les tentatives de connexion.

### 1.3.5. Planning du projet

Le planning prévisionnel est présenté à la figure 1. Il couvre les phases d'analyse, de conception, de développement, de tests et de rédaction.

![Figure 1 — Planning prévisionnel du projet](diagrams/gantt.png)

### 1.3.6. Gestion des risques

Les principaux risques identifiés et les mesures prises sont présentés dans le tableau 3.

**Tableau 3 — Risques du projet et mesures de maîtrise**

| Risque | Probabilité | Impact | Mesure de maîtrise |
|---|---|---|---|
| Évolution des besoins en cours de projet | Moyenne | Moyen | Démarche agile et validations régulières |
| Mauvaise qualité des données existantes | Élevée | Élevé | Migration contrôlée, contrôles d'intégrité, tests |
| Problème d'intégrité référentielle | Moyenne | Élevé | Contraintes de clés étrangères, archivages encadrés |
| Perte de la clé de chiffrement | Faible | Critique | Variable d'environnement stable, sauvegarde sécurisée |
| Manque de temps | Moyenne | Moyen | Priorisation du backlog, livraisons incrémentales |
| Faible adoption par les utilisateurs | Moyenne | Moyen | Interface simple, formation, documentation |


## 1.4. Objectifs, périmètre et contraintes


### 1.4.1. Objectif général

L'objectif général est de concevoir et de mettre en œuvre une plateforme web intégrée de gestion d'établissement scolaire, en appliquant les principes de l'ingénierie logicielle et en garantissant la sécurité et la cohérence des données.

### 1.4.2. Objectifs spécifiques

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

### 1.4.3. Périmètre fonctionnel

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

### 1.4.4. Hors périmètre

Certaines fonctionnalités ne font pas partie de la version réalisée et sont reportées dans les perspectives :

- messagerie instantanée interne ;
- envoi généralisé de notifications par e-mail (seule la réinitialisation de mot de passe utilise SMTP) ;
- comptabilité générale et gestion budgétaire ;
- gestion documentaire avancée ;
- application mobile native ;
- gestion multi-établissements.

### 1.4.5. Contraintes

Le projet est soumis à plusieurs contraintes :

- **contraintes techniques** : ressources matérielles limitées, environnement local, nécessité d'une solution légère ;
- **contraintes organisationnelles** : diversité des profils et des habitudes de travail ;
- **contraintes de sécurité** : protection des données personnelles et financières ;
- **contraintes de temps** : délai académique fixé pour la réalisation et la rédaction ;
- **contraintes de qualité** : maintenabilité, lisibilité et testabilité du code.

{{PAGEBREAK}}

# CHAPITRE 2 — CONCEPTION DE LA PLATEFORME

Cette partie traduit les besoins en une solution logicielle structurée. Elle présente les besoins, les acteurs, les cas d'utilisation, les modèles dynamiques et statiques, l'architecture et les mécanismes de sécurité.


## 2.1. Analyse des besoins


### 2.1.1. Démarche d'analyse

L'analyse des besoins s'est appuyée sur l'observation des processus de l'établissement, des entretiens avec les acteurs et l'étude des documents utilisés (listes d'élèves, emplois du temps, bulletins, reçus de paiement). Les besoins ont été classés en besoins fonctionnels, besoins non fonctionnels et règles de gestion.

### 2.1.2. Besoins fonctionnels

Les besoins fonctionnels sont présentés dans le tableau 4.

**Tableau 4 — Besoins fonctionnels**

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
| BF08 | Notes | Saisir, consulter, corriger et archiver les notes | Professeur, Admin, Direction | Haute |
| BF09 | Bulletins | Calculer, consulter, apprécier et imprimer les bulletins | Admin, Direction, Professeur, Élève, Parent | Haute |
| BF10 | Absences | Enregistrer, consulter et archiver les absences | Professeur, Admin, Direction | Moyenne |
| BF11 | Emploi du temps | Gérer la grille des cours par classe | Admin, Direction | Moyenne |
| BF12 | Paiements | Gérer les factures et les paiements | Admin, Direction | Haute |
| BF13 | Mon espace | Afficher un tableau de bord adapté au rôle | Tous | Haute |
| BF14 | Sécurité | Authentifier, contrôler les accès et protéger les données | Tous | Critique |
| BF15 | Comptes et rôles | Créer, modifier, désactiver et réactiver les comptes ; attribuer les rôles | Admin, Direction (hors comptes administrateur) | Critique |
| BF16 | Administration technique | Gérer les paramètres système, la supervision et les journaux | Administrateur | Moyenne |

#### 2.1.2.1. Gestion des comptes et des rôles

Le système distingue cinq profils : administrateur, direction, professeur, élève et parent. L'administrateur dispose de l'ensemble des droits, y compris l'administration technique et la gestion de tous les comptes. La direction exerce les mêmes responsabilités métier que l'administrateur — gestion scolaire et des comptes — mais reste exclue des menus « Entités » et « Administration ». Cette exclusion se traduit par un accès refusé aux écrans de rôles, d'utilisateurs génériques, de supervision, de configuration et de journalisation. Les professeurs, élèves et parents accèdent à un espace filtré selon leur rôle.

La création d'un compte est réservée à l'administrateur et à la direction. La direction ne peut ni attribuer le rôle administrateur, ni modifier ou supprimer un compte administrateur : cette restriction empêche toute élévation de privilèges et préserve le cloisonnement de l'administration technique. La création d'un élève, d'un enseignant ou d'un parent génère automatiquement un compte activé : l'identifiant est le matricule, ou le numéro de téléphone pour un parent, et le mot de passe initial est `Passer123`. Ce mot de passe doit être changé à la première connexion, avec la saisie d'une adresse de récupération.

Lorsqu'un utilisateur change son mot de passe, il doit renseigner une adresse de récupération. Cette adresse est distincte de l'identifiant de connexion et sert uniquement à recevoir le lien de réinitialisation en cas d'oubli. La réinitialisation s'effectue par un lien à usage unique, transmis par un serveur SMTP et valable vingt-quatre heures.

#### 2.1.2.2. Gestion des élèves

Le dossier élève comprend le matricule, le nom, le prénom, le sexe, la date de naissance, l'adresse et les identifiants de connexion. Le matricule est généré automatiquement selon la règle : `E` pour un élève, initiales, puis date au format `jjmmaa`. Un élève peut avoir plusieurs inscriptions au fil des années.

#### 2.1.2.3. Gestion des enseignants

Le dossier enseignant comprend le matricule, le nom, le prénom, la spécialité, le CIN et la date de naissance. Les enseignants sont affectés aux couples classe-matière. Cette affectation détermine les classes dans lesquelles ils peuvent saisir des notes.

#### 2.1.2.4. Gestion des classes et des matières

Une classe possède un nom et regroupe des élèves. Une matière possède un nom et un coefficient compris entre 1 et 6. L'affectation d'une matière à une classe est matérialisée par l'entité `ClasseMatiere`, qui précise également l'enseignant responsable. Une même matière peut être enseignée dans plusieurs classes par des enseignants différents.

#### 2.1.2.5. Gestion des inscriptions

Une inscription relie un élève à une classe pour une date et une année scolaire. L'année scolaire est saisie au format `AAAA-AAAA` et couvre la période d'octobre à juillet. Elle est préremplie avec l'année en cours lors de la création et peut être ajustée. L'inscription constitue le point d'entrée du parcours de l'élève dans une classe.

#### 2.1.2.6. Gestion des notes

Les notes sont rattachées à un élève, une matière, un semestre, une date et un type d'évaluation. Les types autorisés sont **Devoir** et **Composition**. La valeur est comprise entre 0 et 20. Le professeur ne peut saisir des notes que dans les classes où il enseigne et pour sa matière de spécialité. L'administrateur et la direction peuvent consulter les notes par classe et par matière, les corriger ou les archiver.

#### 2.1.2.7. Gestion des bulletins

Le bulletin est calculé automatiquement à partir des notes. Il présente, pour chaque matière, la moyenne des devoirs, la composition, la moyenne de la matière et le coefficient. Il affiche également la moyenne semestrielle, la moyenne générale, le rang dans la classe et le nombre d'absences. L'administrateur et la direction peuvent modifier l'appréciation et imprimer les bulletins, séparément pour chaque semestre.

La publication des bulletins est gérée par semestre. Tant qu'un semestre n'est pas publié, les élèves et les parents ne voient pas les bulletins correspondants : l'interface affiche « Bulletin pas encore disponible ». L'administrateur et la direction disposent en temps réel de l'ensemble des bulletins et d'un bouton de publication pour chaque semestre. Les professeurs ne consultent pas les bulletins.

#### 2.1.2.8. Gestion des absences

Une absence est caractérisée par une date, un motif et un nombre d'heures. Elle est enregistrée pour un élève. Les professeurs peuvent saisir les absences des élèves de leurs classes ; l'administrateur et la direction peuvent les consulter et les archiver. Les absences sont comptabilisées dans le bulletin.

#### 2.1.2.9. Gestion de l'emploi du temps

L'emploi du temps est organisé par classe. Il se présente sous forme de grille : jours de la semaine (lundi à samedi) et créneaux horaires. Chaque cours associe une classe, une matière, un enseignant, une salle et un horaire. Les créneaux sont déduits des cours enregistrés et triés chronologiquement.

#### 2.1.2.10. Gestion des paiements

La recherche d'un élève s'effectue par matricule. Les frais scolaires comprennent une facture d'inscription de 50 000 F CFA et neuf mensualités de 20 000 F CFA, d'octobre à juin. Le montant, la date et le mode de paiement sont renseignés lors de l'encaissement. Le système empêche le double paiement d'une même facture et affiche le statut de chaque facture ainsi que le total payé.

#### 2.1.2.11. Espaces personnels

Chaque profil dispose d'un espace adapté :

- **administrateur et direction** : vue d'ensemble, actions rapides, suivi par élève et gestion des comptes (la direction ne gère pas les comptes administrateur) ;
- **professeur** : classes, élèves, saisie des notes, absences et emploi du temps ;
- **élève** : informations personnelles, notes, bulletin (uniquement après publication du semestre), notifications et emploi du temps ;
- **parent** : suivi de ses enfants, notes, bulletin (uniquement après publication du semestre), notifications et paiements.

#### 2.1.2.12. Gestion des parents

L'administrateur et la direction peuvent créer, modifier et archiver un parent. Le dossier parent comprend le prénom, le nom et le numéro de téléphone. Ce numéro doit contenir exactement neuf chiffres : il sert d'identifiant de connexion et un compte est créé automatiquement avec le mot de passe initial `Passer123`, dont le changement est obligatoire à la première connexion. Le numéro doit être unique. Lorsqu'un numéro change, l'identifiant de connexion est renommé et les élèves rattachés sont mis à jour. La suppression d'un parent détache ses enfants et supprime son compte de connexion, sans effacer les données scolaires des enfants.

Le formulaire de création ou de modification d'un élève propose une liste déroulante permettant de sélectionner un parent. L'élève conserve son propre compte et son matricule, tandis que le parent peut consulter, dans son espace, les informations, les notes, le bulletin publié et les paiements de ses enfants.

#### 2.1.2.13. Notifications

Lorsqu'un semestre est publié par l'administrateur ou la direction, chaque élève et chaque parent concerné reçoit une notification interne. Celle-ci est enregistrée dans la base, affichée dans Mon espace avec un indicateur « non lu » et peut être marquée comme lue individuellement ou en totalité. Les notifications sont également consultables via l'API `/api/notifications`.

### 2.1.3. Besoins non fonctionnels

Les besoins non fonctionnels sont présentés dans le tableau 5.

**Tableau 5 — Besoins non fonctionnels**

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

### 2.1.4. Règles de gestion

Les règles de gestion structurant l'application sont présentées dans le tableau 6.

**Tableau 6 — Règles de gestion**

| ID | Règle |
|---|---|
| RG01 | Le matricule d'un élève commence par `E`, celui d'un enseignant par `P`, suivi des initiales et de la date `jjmmaa`. |
| RG02 | La création d'un élève ou d'un enseignant crée un compte dont l'identifiant est le matricule et le mot de passe initial `Passer123` ; le changement de ce mot de passe est obligatoire à la première connexion. |
| RG03 | L'année scolaire est au format `AAAA-AAAA` et couvre octobre à juillet. |
| RG04 | Une note est comprise entre 0 et 20. |
| RG05 | Les types de notes autorisés sont Devoir et Composition. |
| RG06 | Le coefficient d'une matière est un entier compris entre 1 et 6. |
| RG07 | La moyenne d'une matière est égale à `(moyenne des devoirs + composition) / 2`. |
| RG08 | La moyenne semestrielle est égale à `Σ(moyenne matière × coefficient) / Σ(coefficient)`. |
| RG09 | Le bulletin présente les moyennes, le rang dans la classe et le nombre d'absences ; l'appréciation est modifiable. |
| RG10 | Les frais comprennent une inscription de 50 000 F et neuf mensualités de 20 000 F d'octobre à juin ; un paiement ne peut être enregistré deux fois pour la même facture. |
| RG11 | L'archivage d'une classe ou d'une matière entraîne l'archivage de ses dépendances (inscriptions, cours, notes) ; aucun enregistrement n'est supprimé physiquement. |
| RG12 | Cinq échecs de connexion consécutifs bloquent temporairement le compte pendant quinze minutes ; le déblocage est automatique et l'administrateur peut le lever par anticipation. |
| RG13 | Les bulletins d'un semestre ne sont visibles par les élèves et les parents qu'après publication du semestre par l'administrateur ou la direction ; les professeurs ne consultent pas les bulletins. |
| RG14 | Seuls l'administrateur et la direction créent des comptes ; la direction ne peut ni attribuer `ROLE_ADMIN`, ni modifier ou supprimer un compte administrateur. |
| RG15 | Le changement de mot de passe est obligatoire à la première connexion et exige une adresse de récupération valide, distincte de l'identifiant de connexion. |
| RG16 | La réinitialisation d'un mot de passe s'effectue par un lien à usage unique envoyé à l'adresse de récupération et valable vingt-quatre heures. |
| RG17 | L'archivage d'un élève conserve ses inscriptions, notes, bulletins, absences et paiements, désactive son compte et le masque des listes ; une restauration est possible. |
| RG18 | Un paiement n'est jamais supprimé : il peut être annulé avec un motif, reste dans l'historique et n'est plus compté dans les totaux ; une facture annulée redevient payable. |
| RG19 | Les actions sensibles (création, modification, archivage, restauration, annulation de paiement, gestion des notes et des comptes) sont consignées dans un journal d'audit consultable par l'administrateur et la direction. |
| RG20 | Aucune entité métier n'est supprimée physiquement : toute suppression est un archivage logique, la ligne restant en base pour la traçabilité. |

### 2.1.5. Traçabilité des besoins

Le tableau 7 met en relation les besoins, les modules et les tests.

**Tableau 7 — Traçabilité besoins — modules — tests**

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
| BF15 | Comptes et rôles | Création, attribution des rôles, restrictions de la direction |
| BF16 | Administration technique | Contrôle des accès aux endpoints d'administration |


## 2.2. Modélisation des cas d’utilisation


### 2.2.1. Acteurs et responsabilités

Les acteurs et leurs responsabilités sont présentés dans le tableau 8.

**Tableau 8 — Acteurs et responsabilités**

| Acteur | Description | Responsabilités principales |
|---|---|---|
| Administrateur | Responsable technique et fonctionnel | Comptes, rôles, administration technique, supervision |
| Direction | Responsable pédagogique et administratif | Élèves, enseignants, classes, matières, inscriptions, notes, bulletins, publication, absences, emploi du temps, paiements et gestion des comptes (hors comptes administrateur) |
| Professeur | Enseignant | Consultation de ses classes, saisie des notes, absences, emploi du temps |
| Élève | Apprenant | Consultation de ses informations, notes, bulletins publiés, emploi du temps |
| Parent | Responsable légal | Suivi de ses enfants, notes, bulletins publiés, paiements |

Le rôle « Comptable » n'a pas été retenu : la gestion financière est assurée par l'administrateur et la direction.

### 2.2.2. Diagrammes de cas d'utilisation

Le diagramme de la figure 2 présente les cas d'utilisation de l'administration et de la direction. Le diagramme de la figure 3 présente ceux des professeurs, des élèves et des parents.

![Figure 2 — Diagramme de cas d'utilisation : administration et direction](staruml/png/cas_utilisation_administration_et_direction.png)

![Figure 3 — Diagramme de cas d'utilisation : professeurs, élèves et parents](staruml/png/cas_utilisation_professeur_eleve_parent.png)

### 2.2.3. Descriptions des cas d'utilisation

Les cas d'utilisation les plus importants sont décrits dans les tableaux 8 à 12.

**Tableau 9 — Cas d'utilisation : s'authentifier**

| Élément | Description |
|---|---|
| Acteur | Tout utilisateur |
| Objectif | Accéder à la plateforme et à son espace |
| Préconditions | Compte existant et non désactivé |
| Postconditions | Jeton JWT délivré, redirection vers l'espace du rôle |
| Scénario nominal | Saisie de l'identifiant et du mot de passe ; vérification ; génération du jeton ; redirection |
| Exceptions | Identifiants incorrects ; compte désactivé ; tentatives excessives |

**Tableau 10 — Cas d'utilisation : gérer une inscription**

| Élément | Description |
|---|---|
| Acteur | Administrateur ou direction |
| Objectif | Inscrire un élève dans une classe pour une année scolaire |
| Préconditions | Élève et classe existants ; année scolaire valide |
| Postconditions | Inscription enregistrée ; compte élève créé si nécessaire |
| Scénario nominal | Sélection de l'élève, de la classe, de la date et de l'année ; validation ; enregistrement |
| Exceptions | Élève déjà inscrit ; année invalide ; données manquantes |

**Tableau 11 — Cas d'utilisation : saisir une note**

| Élément | Description |
|---|---|
| Acteur | Professeur |
| Objectif | Enregistrer une note pour un élève |
| Préconditions | Professeur authentifié ; classe et matière autorisées ; semestre et type choisis |
| Postconditions | Note enregistrée ; moyennes et bulletin mis à jour |
| Scénario nominal | Sélection de la classe, de la matière, du semestre et du type ; saisie de la note ; validation ; enregistrement |
| Exceptions | Note hors de l'intervalle 0–20 ; professeur non autorisé ; élève absent de la classe |

**Tableau 12 — Cas d'utilisation : enregistrer un paiement**

| Élément | Description |
|---|---|
| Acteur | Administrateur ou direction |
| Objectif | Encaisser une facture scolaire |
| Préconditions | Élève identifié ; facture non payée |
| Postconditions | Paiement enregistré ; statut de la facture mis à jour ; total recalculé |
| Scénario nominal | Recherche par matricule ; sélection de la facture ; confirmation du montant, de la date et du mode ; enregistrement |
| Exceptions | Facture déjà payée ; montant invalide ; élève introuvable |

**Tableau 13 — Cas d'utilisation : consulter et imprimer un bulletin**

| Élément | Description |
|---|---|
| Acteur | Administrateur, direction, élève ou parent |
| Objectif | Consulter les résultats et imprimer le bulletin |
| Préconditions | Notes disponibles ; droits d'accès ; semestre publié pour un élève ou un parent |
| Postconditions | Bulletin affiché ou imprimé ; appréciation enregistrée si modifiée ; publication prise en compte |
| Scénario nominal | Sélection de l'élève ou de la classe ; calcul des moyennes et du rang ; affichage ; impression du semestre |
| Exceptions | Aucune note disponible ; semestre non publié (« Bulletin pas encore disponible ») ; accès non autorisé |

Deux cas d'utilisation complètent ce panorama. **Gérer les comptes** est ouvert à l'administrateur et à la direction : le scénario nominal couvre la création, la modification, l'activation et la désactivation d'un compte, ainsi que l'attribution de rôles. Les exceptions portent sur la tentative d'attribution de `ROLE_ADMIN` ou de gestion d'un compte administrateur par la direction, refusée par le serveur. **Réinitialiser son mot de passe** est ouvert à tout utilisateur : après saisie de son adresse de récupération, il reçoit un lien à usage unique qui lui permet de définir un nouveau mot de passe.


## 2.3. Modélisation dynamique


### 2.3.1. Diagrammes de séquence

#### 2.3.1.1. Authentification

La figure 4 décrit le processus d'authentification. Le frontend transmet les identifiants à l'API, qui charge l'utilisateur, vérifie le mot de passe haché, contrôle l'état du compte et délivre un jeton JWT en cas de succès. En cas d'échec, le compteur de tentatives est incrémenté ; au cinquième échec, le compte est bloqué temporairement pendant quinze minutes.

![Figure 4 — Diagramme de séquence : authentification](staruml/png/authentification.png)

#### 2.3.1.2. Création d'un élève et liaison parent

La figure 5 illustre la création d'un élève par l'administrateur ou la direction. Le système charge le parent sélectionné, crée le compte de l'élève avec le mot de passe initial, génère son matricule, synchronise l'identifiant de connexion du parent, puis enregistre le dossier élève avec la référence du parent.

![Figure 5 — Diagramme de séquence : création d'un élève et liaison parent](staruml/png/creation_eleve_et_liaison_parent.png)

#### 2.3.1.3. Saisie des notes

La figure 6 présente la saisie d'une note. Le contrôle d'accès vérifie que le professeur intervient bien dans la classe et pour la matière concernée. La note est validée, enregistrée, puis les moyennes et le bulletin sont recalculés.

![Figure 6 — Diagramme de séquence : saisie des notes](staruml/png/saisie_des_notes.png)

#### 2.3.1.4. Paiement d'une facture

La figure 7 décrit l'encaissement d'une facture. Le système charge les dix factures de l'élève, vérifie le statut de la facture sélectionnée, recalcule le montant et le libellé côté serveur, puis enregistre le paiement.

![Figure 7 — Diagramme de séquence : paiement d'une facture](staruml/png/paiement_d_une_facture.png)

#### 2.3.1.5. Publication des bulletins et notifications

La figure 8 montre la publication d'un semestre. Le système vérifie la transition non publié vers publié, charge les élèves, leurs comptes et leurs parents, déduplique les destinataires, puis crée une notification par destinataire avant de confirmer la publication. L'élève et le parent ne consultent ensuite que les bulletins des semestres publiés.

![Figure 8 — Diagramme de séquence : publication des bulletins et notifications](staruml/png/publication_bulletins_et_notifications.png)

### 2.3.2. Diagrammes d'activité

La figure 9 décrit le processus de saisie des notes, avec les contrôles de validité et d'autorisation. La figure 10 décrit le processus d'inscription, avec la vérification des doublons et la création éventuelle du compte.

![Figure 9 — Diagramme d'activité : saisie des notes](staruml/png/activite_saisie_des_notes.png)

![Figure 10 — Diagramme d'activité : inscription d'un élève](staruml/png/activite_inscription_d_un_eleve.png)

### 2.3.3. Cycle de vie d'un compte

La figure 11 présente les états d'un compte utilisateur : actif, avertissement, désactivé et bloqué temporairement.

![Figure 11 — Diagramme d'états : cycle de vie d'un compte](staruml/png/etats_cycle_de_vie_d_un_compte.png)


## 2.4. Modélisation statique et modèle de données


### 2.4.1. Diagramme de classes

Le diagramme de classes est présenté en deux vues complémentaires. La figure 12 décrit le noyau scolaire (élèves, classes, matières, inscriptions, notes et bulletins). La figure 13 complète la vue avec les entités de sécurité, de paiement, d'absence et d'emploi du temps.

![Figure 12 — Diagramme de classes : noyau scolaire](staruml/png/classes_noyau_scolaire.png)

![Figure 13 — Diagramme de classes : sécurité, parents et suivi](staruml/png/classes_securite_parents_et_suivi.png)

Les principales relations sont les suivantes :

- un élève peut avoir plusieurs inscriptions ; une inscription concerne une classe et une année scolaire ;
- une classe propose plusieurs matières via `ClasseMatiere` ; une matière peut être affectée à plusieurs classes ;
- un enseignant est associé à plusieurs couples classe-matière ;
- un élève obtient plusieurs notes ; une note concerne une matière ;
- un élève possède des bulletins, des absences et des paiements ;
- un cours de l'emploi du temps associe une classe, une matière et un enseignant ;
- un utilisateur possède un ou plusieurs rôles.

### 2.4.2. Modèle relationnel

Le modèle relationnel est présenté en deux vues. La figure 14 couvre la scolarité et l'évaluation ; la figure 15 couvre les absences, les paiements et l'emploi du temps.

![Figure 14 — Modèle relationnel : scolarité et évaluation](staruml/png/modele_relationnel_scolarite_et_evaluation.png)

![Figure 15 — Modèle relationnel : suivi et configuration](staruml/png/modele_relationnel_suivi_et_configuration.png)

### 2.4.3. Dictionnaire de données

Le dictionnaire de données synthétise les principales tables et leurs champs clés (tableau 14).

**Tableau 14 — Dictionnaire de données**

| Table | Description | Champs principaux |
|---|---|---|
| jhi_user | Comptes utilisateurs | id, login, password, first_name, last_name, activated, failed_login_attempts |
| jhi_authority | Rôles | name |
| jhi_user_authority | Association utilisateur-rôle | user_id, authority_name |
| bulletin_publication | État de publication des bulletins | id, semestre, publie, date_publication |
| notification | Notifications internes | id, destinataire_login, titre, message, type, date_creation, lue, lien |
| conversation | Conversations directes et de groupe | id, type, nom, cle, cree_par_login, date_creation |
| conversation_participant | Participants d'une conversation | id, conversation_id, login, date_ajout, last_read_at, masquee |
| contact | Contacts, demandes et blocages | id, proprietaire_login, contact_login, statut, date_demande, date_reponse |
| message | Messages internes | id, conversation_id, expediteur_login, destinataire_login, contenu, date_envoi, lu |
| message_attachment | Pièces jointes de la messagerie | id, conversation_id, message_id, uploader_login, nom_original, nom_stockage, type_mime, taille, date_upload |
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

### 2.4.4. Contraintes d'intégrité

Les contraintes d'intégrité garantissent la cohérence des données (tableau 15).

**Tableau 15 — Contraintes d'intégrité**

| Contrainte | Description |
|---|---|
| Clés primaires | Chaque table possède un identifiant unique ; `classe_matiere` utilise une clé composite. |
| Clés étrangères | Les relations élève-classe, note-élève, note-matière, paiement-élève, etc. sont protégées. |
| Unicité | Le matricule et le login sont uniques. |
| Domaine | La note est comprise entre 0 et 20 ; le coefficient entre 1 et 6 ; le semestre vaut 1 ou 2. |
| Archivage généralisé | Toutes les entités métier sont archivées au lieu d'être supprimées ; les lignes restent en base pour la traçabilité. |
| Chiffrement | Les champs sensibles sont stockés sous forme chiffrée avec le préfixe `ENC:`. |


## 2.5. Architecture de la solution


### 2.5.1. Architecture en couches

La plateforme est organisée en couches (figure 16) : présentation, sécurité, REST, métier et accès aux données. Cette séparation favorise la maintenabilité et la testabilité.

![Figure 16 — Architecture en couches](staruml/png/architecture_en_couches.png)

### 2.5.2. Diagramme de composants

La figure 17 présente les composants principaux : la SPA Angular, le filtre de sécurité JWT, les contrôleurs REST, les services métier, les repositories JPA, le convertisseur de chiffrement et Liquibase.

![Figure 17 — Diagramme de composants](staruml/png/composants_de_la_plateforme.png)

### 2.5.3. Diagramme de déploiement

Le déploiement cible est présenté à la figure 18 : un navigateur web accède à l'application Angular, qui communique avec l'API Spring Boot ; celle-ci accède à PostgreSQL.

![Figure 18 — Diagramme de déploiement](staruml/png/deploiement_de_dou_school.png)

### 2.5.4. Justification de l'architecture

Le choix du monolithe modulaire se justifie par :

- la simplicité de déploiement sur une infrastructure locale ;
- la cohérence transactionnelle des opérations scolaires ;
- la réduction des coûts d'exploitation ;
- la possibilité de faire évoluer le système par modules ;
- l'adéquation avec la taille et les besoins de l'établissement.

Les modules restent séparés logiquement (contrôleurs, services, repositories), ce qui limite le couplage et prépare une éventuelle extraction future.

### 2.5.5. Organisation du code

Le backend est organisé en packages : `domain`, `repository`, `service`, `web.rest`, `security`, `config`. Le frontend est organisé en modules fonctionnels : `entities`, `mon-espace`, `layouts`, `core`, `shared`. Cette organisation facilite la localisation des responsabilités.


## 2.6. Sécurité et gestion des accès


### 2.6.1. Authentification

Le jeton transmis au client suit la structure normalisée par la RFC 7519 [RFC15]. L’authentification sans session côté serveur facilite le fonctionnement de l’API dans une architecture monolithique tout en imposant une vérification systématique du jeton.


L'authentification repose sur un identifiant et un mot de passe. Les mots de passe sont hachés avec BCrypt et ne sont jamais renvoyés par l'API. Après vérification, le serveur délivre un jeton JWT signé, utilisé pour les requêtes suivantes. Le jeton a une durée de validité limitée et l'utilisateur est redirigé vers l'espace correspondant à son rôle.

### 2.6.2. Contrôle d'accès

Le contrôle d'accès est basé sur les rôles. La matrice du tableau 16 précise les droits par module.

**Tableau 16 — Matrice des droits d'accès (C : créer, L : lire, M : modifier, S : archiver)**

| Module | Administrateur | Direction | Professeur | Élève | Parent |
|---|---|---|---|---|---|
| Comptes et rôles | C/L/M/S | C/L/M/S (hors comptes administrateur) | — | — | — |
| Profil et mot de passe | L/M (soi) | L/M (soi) | L/M (soi) | L/M (soi) | L/M (soi) |
| Récupération du mot de passe | M (soi, par e-mail) | M (soi, par e-mail) | M (soi, par e-mail) | M (soi, par e-mail) | M (soi, par e-mail) |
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

> Pour la ligne « Élèves », l'action S correspond à un archivage : l'élève est masqué et son compte désactivé, mais ses notes, paiements et inscriptions sont conservés.

### 2.6.3. Protection contre les tentatives de connexion abusives

Le mécanisme retenu privilégie un **blocage temporaire** plutôt qu'une désactivation définitive, afin qu'un tiers ne puisse pas bloquer durablement le compte d'un utilisateur :

- cinq échecs consécutifs déclenchent un blocage temporaire de quinze minutes ;
- des avertissements sont affichés à trois, deux et une tentative restante ;
- pendant le blocage, toute tentative est refusée, même avec le bon mot de passe ;
- à l'expiration, le compte se débloque automatiquement et le compteur repart à zéro ;
- l'administrateur ou la direction peut lever le blocage par anticipation, sans que cette intervention soit nécessaire ;
- le compteur est remis à zéro après une connexion réussie ou une réinitialisation du mot de passe ;
- les comptes administrateur sont exemptés de ce mécanisme pour éviter un déni de service sur l'administration.

La désactivation manuelle reste possible, mais elle relève d'une décision d'administration et non d'un automatisme lié aux échecs.

### 2.6.4. Chiffrement des données sensibles

Le mode GCM associe chiffrement et vérification d’intégrité ; son emploi s’accompagne d’une exigence d’unicité du vecteur d’initialisation pour une même clé [DWO07]. Le hachage BCrypt conserve par ailleurs un coût de calcul adaptatif destiné à ralentir les attaques par dictionnaire [PRO99].


Les champs sensibles sont chiffrés avec AES-256-GCM : adresse des élèves, CIN des enseignants, motif des absences, téléphone des utilisateurs, libellés et modes de paiement, appréciation des bulletins. Le chiffrement est transparent grâce à un convertisseur JPA. La clé est fournie par la variable d'environnement `DOU_SCHOOL_ENCRYPTION_KEY` et doit rester stable. Une procédure de migration chiffre les données existantes de manière idempotente.

### 2.6.5. Menaces et parades

Les menaces recensées par l'OWASP [OWA21] et les exigences de l'ASVS [OWA21b] ont guidé l'analyse. Le tableau 17 présente les principales menaces et les mesures adoptées.

**Tableau 17 — Menaces et parades**

| Menace | Impact | Parade |
|---|---|---|
| Injection SQL | Fuite ou altération des données | Requêtes paramétrées JPA/Hibernate, validation |
| XSS | Vol de session, exécution de code | Échappement Angular, CSP, validation |
| Force brute | Prise de contrôle de compte | Blocage temporaire de 15 minutes après 5 échecs, avertissements, délai |
| Vol de mot de passe | Accès non autorisé | Hachage BCrypt, mot de passe jamais exposé, changement obligatoire |
| Vol de jeton | Usurpation d'identité | HTTPS, expiration courte, stockage `sessionStorage`, CSP |
| Divulgation de données | Atteinte à la vie privée | Chiffrement AES-256-GCM, RBAC |
| Accès horizontal | Consultation des données d'autrui | Filtrage par rôle et par propriétaire |
| Élévation de privilèges | Obtention de droits d'administration | Contrôle des rôles attribuables, comptes administrateur protégés |
| Interception du lien de réinitialisation | Prise de contrôle d'un compte | Clé aléatoire à durée limitée, envoi à l'adresse de récupération, réponse neutre |

### 2.6.6. Politique de mot de passe et récupération

Le mot de passe initial attribué lors de la création d'un compte est `Passer123`. Il est stocké sous forme de hachage BCrypt et n'est jamais renvoyé par l'API. Pour éviter qu'un identifiant prévisible ne donne un accès durable, le changement de ce mot de passe est **obligatoire à la première connexion** : tant qu'il n'a pas été effectué, le serveur refuse tous les appels métier et ne laisse accessibles que la consultation du compte, le changement de mot de passe et la réinitialisation. Un indicateur `mustChangePassword` est porté par le compte, propagé au client et contrôlé par un filtre côté serveur sur chaque requête authentifiée par JWT, ce qui empêche de contourner l'obligation en modifiant l'interface. Une migration applique cette obligation aux comptes existants qui n'ont jamais défini d'adresse de récupération, à l'exception du compte administrateur initial conservé comme accès de secours. Le changement impose également la saisie d'une **adresse de récupération** valide, distincte de l'identifiant de connexion.

La politique s'inspire des recommandations de la NIST [NIS17] : longueur minimale contrôlée, absence d'exposition du mot de passe, limitation des tentatives et procédure de récupération distincte de l'identifiant. Les règles appliquées sont concrètes : au moins **douze caractères**, au moins une lettre et un chiffre, refus des mots de passe courants et de toute référence à l'identifiant, au prénom ou au nom. Les trois derniers mots de passe sont conservés sous forme de hachages et ne peuvent pas être réutilisés. Une génération aléatoire du mot de passe initial aurait constitué une alternative ; elle a été écartée au profit du changement obligatoire, plus simple à distribuer dans un établissement où les comptes sont créés en nombre et où les utilisateurs n'ont pas toujours une boîte e-mail personnelle.

Lors du changement de mot de passe, le formulaire impose la saisie d'une **adresse de récupération** valide, distincte de l'identifiant de connexion. Cette adresse est enregistrée sur le compte et peut être modifiée à chaque changement de mot de passe ; elle est préremplie lorsqu'elle existe déjà.

En cas d'oubli, l'utilisateur saisit son adresse de récupération sur la page prévue. Le serveur recherche le compte correspondant, génère une clé aléatoire, l'associe à une échéance de vingt-quatre heures et envoie un lien de réinitialisation à l'adresse de récupération par l'intermédiaire d'un serveur SMTP [KLE08]. La réponse de l'API reste identique, que le compte existe ou non, afin d'éviter la divulgation d'informations. Le lien reçu permet de définir un nouveau mot de passe ; la clé est ensuite invalidée et l'obligation de changement est levée. Les accès sont journalisés et l'envoi d'e-mails est paramétré hors du code source, par variables d'environnement.

### 2.6.7. Protection des données personnelles et des mineurs

La plateforme traite des données personnelles d'élèves, pour beaucoup mineurs : identité, date de naissance, adresse, téléphone du parent, notes, absences et paiements. Ce traitement relève de la **loi sénégalaise n° 2008-12 du 25 janvier 2008 portant sur la protection des données à caractère personnel** [SEN08]. Cette loi soumet la collecte et le traitement à des finalités déterminées, explicites et légitimes, au principe de proportionnalité, à des obligations de sécurité et de confidentialité, et reconnaît des droits d'accès, de rectification et d'opposition. Elle prévoit également une autorisation préalable de la Commission des Données Personnelles (CDP) pour certains traitements.

Dou School applique ces principes de la manière suivante :

- **finalité et minimisation** : seules les données nécessaires à la gestion scolaire sont collectées ; les champs facultatifs sont limités ;
- **sécurité** : hachage BCrypt, chiffrement AES-256-GCM des champs sensibles, contrôle d'accès par rôle, blocage temporaire et journalisation ;
- **maîtrise des accès** : l'élève ne voit que ses données, le parent que celles de ses enfants, le professeur que ses classes et sa spécialité ;
- **conservation et traçabilité** : les données scolaires et financières ne sont pas effacées lors de la sortie d'un élève ; elles sont archivées pour répondre aux obligations de suivi et aux litiges ;
- **information et droits** : l'adresse de récupération permet à l'utilisateur de reprendre la main sur son compte ; les procédures de rectification passent par l'administration.

Les données de mineurs appellent une vigilance supplémentaire : le consentement du titulaire de l'autorité parentale, la limitation de la diffusion des résultats aux seuls responsables légaux et la protection renforcée des coordonnées sont prises en compte dans le cloisonnement par rôle. Une déclaration auprès de la CDP et la désignation d'un responsable de traitement restent à formaliser lors d'un déploiement réel.

{{PAGEBREAK}}

# CHAPITRE 3 — DÉVELOPPEMENT ET MISE EN ŒUVRE

Cette partie décrit l'environnement technique, la réalisation des modules, la mise en œuvre de la sécurité, les tests et le déploiement de la plateforme.


## 3.1. Environnement et technologies


### 3.1.1. Stack technologique

Le tableau 18 récapitule les technologies utilisées.

**Tableau 18 — Technologies du projet**

| Couche | Technologie | Version / rôle |
|---|---|---|
| Frontend | Angular | 21.x — SPA, composants, services |
| Langage frontend | TypeScript | Typage statique |
| UI | Bootstrap, SCSS, Font Awesome | Mise en page, styles, icônes |
| Internationalisation | ngx-translate | Français et anglais |
| Backend | Spring Boot | 4.x — API REST, serveur embarqué |
| Langage backend | Java | 21 |
| Persistance | Spring Data JPA, Hibernate | Mapping objet-relationnel |
| Base de développement | H2 | Légère, fichier local |
| Base de production | PostgreSQL | Robustesse, intégrité |
| Migrations | Liquibase | Versionnement du schéma et des données |
| Sécurité | Spring Security, JWT | Authentification et autorisation |
| Hachage | BCrypt | Mots de passe |
| Chiffrement | AES-256-GCM | Champs sensibles |
| Messagerie | Spring Mail, SMTP | Envoi des e-mails de réinitialisation |
| Build | Maven, npm/Angular CLI | Compilation et packaging |
| Tests | JUnit 5, MockMvc, Vitest | Backend et frontend |
| Versioning | Git, GitHub | Traçabilité |
| Générateur | JHipster 9 | Structure initiale du projet |

Les choix techniques s'appuient sur la documentation officielle d'Angular [ANG26], de Spring Boot [SPR26], de JHipster [JHI26], de Liquibase [LIQ26] et de PostgreSQL [PGS26] ; la modélisation UML a été réalisée avec StarUML [STA26].

### 3.1.2. Outils de développement

Le développement a utilisé un IDE Java/TypeScript, un terminal, un navigateur web, Git et GitHub, ainsi que les outils de build Maven et npm. Les diagrammes ont été réalisés avec un outil UML. Les tests ont été exécutés en local et intégrés au cycle de build.

### 3.1.3. Organisation du code

Le backend est structuré en packages :

- `domain` : entités JPA et règles de structure ;
- `repository` : interfaces d'accès aux données ;
- `service` : logique métier et services transverses ;
- `web.rest` : contrôleurs REST et DTO ;
- `security` : configuration de sécurité, JWT, chiffrement ;
- `config` : configuration applicative, Liquibase, audit.

Le frontend est organisé en :

- `entities` : écrans de gestion des entités ;
- `mon-espace` : espaces personnels par rôle ;
- `layouts` : navigation, pied de page, mise en page ;
- `core` : authentification, intercepteurs, utilitaires ;
- `shared` : composants réutilisables, alertes, internationalisation.

### 3.1.4. Part du générateur JHipster et apport personnel

Le projet a été initialisé avec **JHipster 9**, qui fournit une base d'application Spring Boot et Angular. Cette base a été conservée, adaptée ou remplacée selon les besoins. La distinction entre ce qui vient du générateur et ce qui a été développé est explicite afin de ne pas surestimer l'apport personnel.

**Éléments fournis par JHipster et conservés (avec adaptations) :**

- squelette Maven/Spring Boot, profils de configuration, serveur embarqué, Actuator et documentation OpenAPI ;
- socle Angular : espace de travail, internationalisation, Bootstrap, services d'authentification, intercepteurs, gardes de routes et composants d'administration ;
- modèle de sécurité de base : `jhi_user`, `jhi_authority`, `jhi_user_authority`, hachage BCrypt, configuration JWT ;
- endpoints `/api/authenticate` et `/api/account`, ainsi que la réinitialisation de mot de passe (`/api/account/reset-password/init` et `/finish`) ;
- services `UserService`, `AccountResource`, `AuthenticateController`, `DomainUserDetailsService` et `SecurityConfiguration` ;
- génération initiale des ressources REST, repositories et écrans CRUD à partir du fichier JDL.

**Éléments développés ou profondément modifiés dans le cadre du mémoire :**

- modèle métier complet : `Eleve`, `Enseignant`, `Parent`, `Classe`, `Matiere`, `Inscription`, `Note`, `Bulletin`, `Paiement`, `Absence`, `EmploiDuTemps`, `Notification`, avec leurs contraintes et leur dictionnaire de données ;
- règles de gestion : génération des matricules, année scolaire d'octobre à juillet, notes de 0 à 20, coefficients de 1 à 6, calcul des moyennes et du rang, codes de facture, dix factures par élève, contrôle du double paiement ;
- rôle `ROLE_DIRECTION` et restrictions associées : seuls l'administrateur et la direction créent les comptes ; la direction ne peut ni attribuer `ROLE_ADMIN`, ni modifier ou supprimer un compte administrateur ;
- sécurité ajoutée : chiffrement AES-256-GCM des champs sensibles avec convertisseur JPA et migration, `LoginAttemptService` avec blocage temporaire, indicateur `mustChangePassword` et filtre serveur, adresse de récupération et réinitialisation SMTP, journalisation ;
- archivage généralisé de toutes les entités métier à la place des suppressions physiques, avec conservation des notes, paiements, bulletins, absences et inscriptions ;
- modules parents, notifications de publication, espaces personnels par rôle, tableaux de bord et pages de suivi ;
- industrialisation : image Docker multi-étapes, `docker-compose` avec PostgreSQL et Mailpit, scripts de lancement, documentation de déploiement ;
- modélisation UML (17 diagrammes StarUML), jeu de tests automatisés et mesures de performance.

En résumé, JHipster a fourni un **socle technique et un modèle de compte**, tandis que la valeur du travail réside dans la **modélisation métier**, les **règles de gestion**, le **cloisonnement des rôles**, la **sécurité appliquée aux données de mineurs**, l'**archivage** et l'**évaluation** de la plateforme.


## 3.2. Réalisation des modules


### 3.2.1. Module comptes et rôles

Le module s'appuie sur les entités `User`, `Authority` et sur la table d'association des rôles. Il permet à l'administrateur et à la direction de créer, modifier, désactiver et réactiver les comptes, ainsi que d'attribuer les rôles. Les rôles disponibles sont `ROLE_ADMIN`, `ROLE_DIRECTION`, `ROLE_PROFESSEUR`, `ROLE_ELEVE` et `ROLE_PARENT`, complétés par `ROLE_USER`.

Le contrôle serveur applique deux restrictions. D'une part, seuls les profils administrateur et direction peuvent appeler les endpoints de gestion des comptes ; les autres profils reçoivent une réponse 403. D'autre part, la direction ne peut ni attribuer `ROLE_ADMIN`, ni modifier ou supprimer un compte administrateur : le serveur vérifie le rôle de la cible avant toute opération. Dans l'interface, les actions correspondantes sont désactivées et le rôle administrateur n'est pas proposé à la direction.

La création d'un élève, d'un enseignant ou d'un parent déclenche la génération d'un compte activé. L'identifiant est le matricule — le numéro de téléphone pour un parent — et le mot de passe initial `Passer123` est haché avant enregistrement. Le changement de ce mot de passe est **obligatoire à la première connexion** : le serveur bloque les appels métier tant que l'utilisateur ne l'a pas remplacé et n'a pas renseigné une adresse de récupération. Celle-ci est stockée sur le compte et utilisée pour l'envoi du lien de réinitialisation par SMTP.

### 3.2.2. Module élèves et enseignants

Le module élèves gère les informations d'état civil, le matricule, l'adresse et les identifiants de connexion. Le module enseignants gère le matricule, la spécialité, le CIN et les affectations.

La génération du matricule suit la règle définie : lettre `E` ou `P`, initiales, date `jjmmaa`. Un contrôle d'unicité est assuré par la base et par le service de génération.

### 3.2.3. Module classes et matières

Les classes et les matières constituent les référentiels pédagogiques. L'affectation d'une matière à une classe est représentée par `ClasseMatiere`, qui porte l'enseignant responsable. Le coefficient est porté par la matière et contrôlé entre 1 et 6.

L'interface de gestion des classes permet d'ajouter ou de retirer des matières, de choisir l'enseignant et de visualiser l'effectif.

### 3.2.4. Module inscriptions

L'inscription associe un élève, une classe, une date et une année scolaire. L'année scolaire est obligatoire, préremplie avec l'année en cours et affichée dans la liste et le détail. Un contrôle empêche les inscriptions incohérentes.

L'archivage d'une classe archive ses inscriptions et son emploi du temps, après un avertissement explicite. De façon générale, aucune entité métier n'est supprimée physiquement : l'action d'archivage conserve les lignes en base. L'élève disparaît des listes courantes, son compte de connexion est désactivé, mais ses inscriptions, notes, bulletins, absences et paiements sont conservés pour la traçabilité, notamment financière. L'écran élèves comporte une case « Afficher les archivés » et une action de restauration qui réactive le compte.

### 3.2.5. Module notes

La saisie des notes est accessible aux professeurs, à l'administrateur et à la direction. Le professeur sélectionne une classe, sa matière de spécialité, le semestre, le type (Devoir ou Composition) et la date. Le système vérifie la plage 0–20 et l'autorisation d'accès.

L'administrateur et la direction disposent d'une vue par classe et par matière, avec des statistiques et des actions de correction ou d'archivage.

### 3.2.6. Module bulletins

Le calcul des bulletins applique les règles suivantes :

- moyenne des devoirs : somme des devoirs divisée par leur nombre ;
- moyenne de la matière : moyenne entre la moyenne des devoirs et la composition ;
- moyenne semestrielle : somme des moyennes de matières pondérées par les coefficients, divisée par la somme des coefficients.

Le bulletin affiche les moyennes, le rang dans la classe, le nombre d'absences et l'appréciation. L'administrateur et la direction peuvent modifier l'appréciation et imprimer le bulletin par semestre.

La publication est gérée par semestre depuis l'écran d'administration des bulletins. Un bouton permet de publier ou de dépublier le semestre 1 ou le semestre 2. Les élèves et les parents ne reçoivent que les semestres publiés ; dans le cas contraire, l'interface affiche « Bulletin pas encore disponible ». Les professeurs n'ont pas accès aux bulletins.

### 3.2.7. Module absences

Les absences sont saisies par les professeurs pour les élèves de leurs classes et par l'administrateur ou la direction. Chaque absence comporte une date, un motif et un nombre d'heures. Les absences sont consultables dans l'espace de l'élève, dans celui du parent et dans le suivi de l'administrateur.

### 3.2.8. Module emploi du temps

L'emploi du temps est présenté sous forme de grille : jours de la semaine en colonnes et créneaux horaires en lignes. Les créneaux sont déduits des cours enregistrés, triés et affichés de manière lisible. L'administrateur et la direction gèrent les cours ; les professeurs et les élèves consultent les cours qui les concernent.

### 3.2.9. Module paiements

La recherche s'effectue par matricule. Le système affiche les dix factures : inscription et neuf mensualités d'octobre à juin. Le montant et le libellé sont recalculés côté serveur à partir du code de facture, ce qui évite les incohérences. Le paiement est enregistré avec la date et le mode choisis. Un contrôle empêche le double paiement. Un paiement erroné n'est plus supprimé : il est **annulé avec un motif**, conservé dans l'historique avec le statut « Annulé » et exclu des totaux ; la facture redevient alors payable. L'écran de liste affiche le statut de chaque paiement et permet l'annulation via une boîte de dialogue dédiée.

### 3.2.10. Module Mon espace

Mon espace adapte l'affichage au rôle :

- **administrateur et direction** : statistiques, actions rapides, suivi par élève avec paiements, bulletin, notes et absences ;
- **professeur** : classes, élèves, saisie des notes, absences et emploi du temps ;
- **élève** : informations personnelles, notes, bulletins publiés, emploi du temps ;
- **parent** : enfants, notes, bulletins publiés, paiements.

### 3.2.11. Module notifications

Lorsqu'un semestre est publié, le service de publication crée une notification pour chaque élève et chaque parent disposant d'un compte. Les notifications sont stockées dans la table `notification`, associées au login du destinataire. L'API `/api/notifications` permet de lister les notifications, de compter les non-lues et de les marquer comme lues. Mon espace affiche les notifications avec un indicateur visuel et un bouton de lecture.

### 3.2.12. Module parents

L'écran Parents, réservé à l'administrateur et à la direction, permet de lister, créer, modifier et archiver les parents. Le numéro de téléphone est validé sur exactement neuf chiffres et fait office de login. À la création, un compte `ROLE_PARENT` est généré avec le mot de passe `Passer123`, dont le changement est obligatoire à la première connexion ; un changement de numéro renomme le compte et met à jour les élèves rattachés. La suppression détache les enfants et supprime le compte, sans effacer leurs données scolaires. Le formulaire élève comporte une liste déroulante de parents, et l'espace du parent s'appuie sur la relation `Eleve.parent` (avec repli sur `parent_login`) pour afficher les informations, notes, bulletins publiés et paiements de ses enfants.

### 3.2.13. Synthèse des modules

Le tableau 19 récapitule les modules et leurs fonctions.

**Tableau 19 — Modules et fonctions**

| Module | Fonctions principales | Écrans associés |
|---|---|---|
| Comptes et rôles | Création, modification, désactivation, réactivation, rôles, changement obligatoire, adresse de récupération | Comptes, administration |
| Mot de passe | Changement avec adresse de récupération, demande et finalisation de réinitialisation | Profil, mot de passe oublié |
| Élèves | CRUD, matricule, compte, inscription, rattachement à un parent, archivage, restauration | Liste, détail, édition |
| Parents | CRUD, validation du téléphone, compte, liaison aux élèves | Liste, édition |
| Enseignants | CRUD, matricule, spécialité, compte | Liste, détail, édition |
| Classes | CRUD, matières, enseignants, effectif | Liste, détail, édition |
| Matières | CRUD, coefficients | Liste, détail, édition |
| Inscriptions | CRUD, année scolaire, classe, élève | Liste, détail, édition |
| Notes | Saisie, consultation, correction, archivage | Liste, édition |
| Bulletins | Calcul, appréciation, impression | Liste, bulletin |
| Notifications | Création à la publication, lecture, compteur | Mon espace |
| Absences | Saisie, consultation, archivage | Mon espace, liste |
| Emploi du temps | CRUD, grille | Gestion, consultation |
| Paiements | Factures, paiements, statuts, annulation motivée | Liste, paiement |
| Journal d'audit | Consultation paginée et filtrée des actions sensibles | Audit |
| Mon espace | Tableau de bord par rôle | Espaces |


## 3.3. Sécurité implémentée


### 3.3.1. Hachage des mots de passe

Les mots de passe sont hachés avec BCrypt avant stockage. Le champ correspondant est en écriture seule : il n'est jamais renvoyé par l'API. Lors d'une modification, un champ vide conserve l'ancien hachage.

### 3.3.2. Authentification JWT

Après authentification, l'API délivre un jeton JWT signé. Le frontend l'ajoute aux requêtes via un intercepteur. Les endpoints sont protégés par Spring Security et les autorisations sont vérifiées par rôle.

Côté navigateur, le jeton est stocké dans le **`sessionStorage`**, sous la clé `jhi-authenticationToken`, sous forme de chaîne JSON. Ce choix limite la persistance : le jeton disparaît à la fermeture de l'onglet. Si l'utilisateur coche « Garder la session ouverte », il est conservé dans le **`localStorage`** afin de survivre à la fermeture du navigateur ; ce mode est donc plus exposé et doit être réservé aux postes de confiance. Dans les deux cas, la déconnexion supprime les deux entrées. Le jeton ne contient ni mot de passe ni donnée sensible : seulement le login, les rôles, la date d'émission, l'expiration et l'identifiant technique. La protection contre le vol repose sur HTTPS, une durée de validité limitée, l'échappement Angular et la politique de sécurité du contenu (CSP).

### 3.3.3. Chiffrement des données sensibles

Un convertisseur JPA applique AES-256-GCM aux champs sensibles. Les valeurs stockées sont préfixées par `ENC:`. La clé est lue dans la variable d'environnement `DOU_SCHOOL_ENCRYPTION_KEY`. Une procédure de migration chiffre les données existantes et hache les anciens mots de passe en clair.

### 3.3.4. Protection contre les tentatives de connexion

Le service de gestion des tentatives compte les échecs et pose un **blocage temporaire de quinze minutes** au cinquième échec. Le compte reste activé : aucune intervention de l'administrateur n'est nécessaire pour le débloquer. Pendant la période de blocage, l'API répond avec le code 423 et indique le délai restant ; le client affiche un compte à rebours. L'administrateur ou la direction peut lever le blocage par anticipation. Les messages d'avertissement sont affichés à trois, deux et une tentative restante. Les comptes administrateur sont exemptés.

### 3.3.5. Contrôle des accès aux endpoints

Les endpoints d'administration technique (métriques, configuration, journalisation, documentation de l'API) sont réservés à l'administrateur. Les endpoints métier et la gestion des comptes sont accessibles à l'administrateur et à la direction ; sur les comptes, la direction ne peut ni attribuer `ROLE_ADMIN`, ni modifier ou supprimer un compte administrateur. Les endpoints de l'espace personnel sont filtrés par rôle et par propriétaire des données. Les professeurs sont limités à leurs classes et à leur spécialité.

### 3.3.6. Bonnes pratiques complémentaires

- validation des entrées avec Bean Validation ;
- requêtes paramétrées via JPA ;
- échappement des contenus dans Angular ;
- en-têtes de sécurité HTTP et CSP ;
- séparation des responsabilités entre contrôleurs, services et repositories ;
- configuration de la clé de chiffrement hors du code source ;
- archivage des données scolaires et financières au lieu de leur suppression ;
- conformité aux principes de la loi n° 2008-12 sur la protection des données personnelles [SEN08].

### 3.3.7. Réinitialisation du mot de passe et envoi d'e-mails

Le changement de mot de passe exige une adresse de récupération, contrôlée par validation syntaxique et enregistrée avec le compte ; il lève l'obligation de changement initial. La demande de réinitialisation recherche le compte par adresse de récupération, puis par adresse de compte, puis par identifiant ; elle génère une clé aléatoire valable vingt-quatre heures et envoie un lien à l'adresse de récupération.

L'envoi repose sur un serveur SMTP configuré par variables d'environnement : hôte, port, identifiants, chiffrement TLS et adresse d'expédition. Le service de messagerie est asynchrone afin de ne pas ralentir la réponse HTTP. En environnement de développement dépourvu de serveur SMTP, le lien est tracé dans les journaux techniques pour permettre la vérification du parcours ; ce repli n'est pas activé en production. La réponse à une demande de réinitialisation est volontairement neutre, qu'un compte corresponde ou non, afin de limiter la divulgation d'informations.

### 3.3.8. Journal d'audit

Les actions sensibles sont enregistrées dans la table `audit_event` : date, utilisateur, action, type d'entité, identifiant, détails et adresse IP. Les actions couvertes sont la création, la modification, l'archivage et la restauration d'un élève ; la création, la modification et l'annulation d'un paiement ; la création, la modification et l'archivage d'une note ; la gestion des comptes. Le journal est consultable par l'administrateur et la direction via `GET /api/audit-events`, avec pagination et filtres par utilisateur, action et type d'entité. L'écran « Journal d'audit », accessible depuis l'espace Direction, présente ces événements dans un tableau. Il complète les champs d'audit techniques (`createdBy`, `lastModifiedBy`) en conservant l'historique des opérations, ce qui répond au besoin de traçabilité exprimé au chapitre 1.

### 3.3.9. Archivage généralisé

Toutes les entités métier — classes, matières, enseignants, parents, inscriptions, notes, absences, bulletins, emploi du temps et années scolaires — disposent d'un indicateur `archive`. Les endpoints de suppression positionnent cet indicateur au lieu de supprimer la ligne. Les entités transactionnelles (notes, absences, bulletins, emploi du temps) sont en outre filtrées automatiquement par Hibernate, ce qui les exclut des calculs et des listes courantes. Les entités de référence (classes, matières, enseignants, parents, inscriptions) restent visibles dans les relations historiques mais sont masquées des listes. Les comptes de connexion sont désactivés, jamais supprimés. Cette approche garantit la traçabilité et évite toute perte de données pédagogiques ou financières.

### 3.3.10. Politique de mot de passe renforcée

La politique est centralisée dans `PasswordPolicyService`. Tout mot de passe défini par un utilisateur doit contenir au moins douze caractères, au moins une lettre et au moins un chiffre ; les mots de passe courants (`password`, `passer123`, `azertyuiop`, etc.) sont refusés, de même que toute valeur contenant l'identifiant, le prénom ou le nom du compte. L'historique `password_history` conserve les trois derniers hachages : un mot de passe déjà utilisé récemment est rejeté. Le mot de passe initial `Passer123` reste distribué aux comptes créés en nombre, mais il ne peut plus être conservé au-delà de la première connexion, ce qui concilie simplicité de déploiement et sécurité. Les erreurs sont exposées avec les clés `error.weakpassword` et `error.passwordalreadyused`, traduites dans les deux langues de l'interface.

### 3.3.11. Pagination et index de base de données

Les listes d'élèves et de paiements acceptent désormais les paramètres `page`, `size` et `sort`. Sans paramètre, l'API renvoie la liste complète afin de rester compatible avec les usages existants ; avec pagination, elle renvoie la page demandée et expose le total dans l'en-tête `X-Total-Count`. Une fabrique commune, `PageRequestFactory`, plafonne la taille à cent éléments et filtre les propriétés de tri par une liste blanche. L'interface charge les élèves et les paiements par pages de vingt, avec des boutons « Précédent » et « Suivant ». Une migration Liquibase ajoute les index sur les clés étrangères et les colonnes de recherche : matricule, identifiant de connexion, téléphone, facture, date de note, date d'absence, date de paiement et année scolaire. Ces index réduisent le coût des jointures et des recherches sur les volumes de production.

### 3.3.12. Tableau de bord de pilotage

Un endpoint `GET /api/pilotage`, réservé à l'administrateur et à la direction, agrège les indicateurs de l'établissement : effectif actif, nombre d'enseignants et de classes, recettes encaissées et annulées, impayés estimés à partir du tarif annuel, taux de recouvrement, paiements du mois, absences du mois et moyenne générale. Il renvoie également les effectifs par classe et les cinq derniers paiements. L'écran « Pilotage », accessible depuis la barre de navigation, présente ces données sous forme de cartes et de tableaux. Les calculs sont réalisés côté serveur afin de ne pas exposer l'ensemble des données brutes et de garantir la cohérence des totaux.

### 3.3.13. Exports CSV

Les listes d'élèves et de paiements proposent un bouton « Exporter CSV ». Le serveur génère un fichier UTF-8 avec en-tête et séparateur point-virgule, compatible avec un tableur configuré en français. L'export des élèves peut inclure les archivés ; l'export des paiements peut inclure ou exclure les annulés. Chaque export est journalisé dans l'audit avec l'action `EXPORT`, le type d'entité et le nombre de lignes produites, afin de conserver la trace d'une extraction de données personnelles.

### 3.3.14. Notifications internes et e-mails transactionnels

Le service `NotificationService` centralise la création des notifications internes et l'envoi facultatif d'un e-mail. Une absence enregistrée notifie l'élève et son parent ; un paiement enregistré notifie le payeur et sa famille ; la publication d'un bulletin notifie tous les élèves et parents concernés. Les notifications apparaissent dans Mon espace avec un compteur de non-lues et une action de lecture. L'e-mail n'est envoyé que si le destinataire possède une adresse connue ; une erreur SMTP est journalisée sans remettre en cause l'opération métier. Ce dispositif transforme la messagerie transactionnelle initialement réservée aux mots de passe en un canal d'information général.

### 3.3.15. Filtre des élèves par classe

La liste des élèves accepte un paramètre `classeId`. Lorsqu'il est fourni, le serveur restreint la liste aux élèves ayant une inscription non archivée dans cette classe, tout en conservant les options de pagination et d'affichage des archivés. L'écran Élèves propose un sélecteur « Classe » avec l'option « Toutes les classes » ; le choix d'une classe recharge immédiatement la liste et réinitialise la pagination. Le filtre repose sur une sous-requête JPQL, ce qui évite de charger inutilement les inscriptions côté navigateur.

### 3.3.16. Graphiques du tableau de bord

Le tableau de bord complète les cartes d'indicateurs par deux visualisations : un histogramme des recettes encaissées sur les six derniers mois et un graphique horizontal des absences par classe. Les données sont agrégées côté serveur et renvoyées avec les autres indicateurs de pilotage. Les barres sont générées en CSS, sans dépendance graphique supplémentaire, et s'adaptent aux valeurs maximales de la période.

### 3.3.17. Recherche globale

Une barre de recherche est intégrée à la navigation pour l'administrateur et la direction. L'endpoint `GET /api/search?q=` recherche simultanément dans les élèves (nom, prénom, matricule), les parents (nom, prénom, téléphone), les classes et les enseignants. Les résultats sont limités à cinq par catégorie, étiquetés par type et reliés directement à la fiche correspondante. Une page de résultats dédiée permet de raffiner la recherche et de naviguer vers les dossiers.

### 3.3.18. Contrôle des conflits d'emploi du temps

Lors de la création ou de la modification d'un créneau, le serveur vérifie qu'aucun autre cours du même jour ne chevauche le créneau pour la même classe, le même enseignant ou la même salle. Les horaires sont comparés après conversion en heures, et le créneau en cours de modification est exclu du contrôle. Un conflit renvoie une erreur 400 avec la clé `error.conflitemploi`, traduite dans l'interface. Cette validation empêche les doubles réservations et fiabilise l'emploi du temps affiché aux élèves et aux professeurs.

### 3.3.19. Reçus de paiement et bulletins PDF

Deux documents PDF sont générés côté serveur avec OpenPDF. Le reçu de paiement reprend l'en-tête de l'établissement, le logo, l'identité de l'élève, le détail du paiement, le montant, le statut et un QR code de contrôle. Le bulletin PDF reprend le format officiel : Matière, Coeff., Devoir 1, Devoir 2, Moy. Devoir, Compo et Moyenne. La moyenne de la matière est calculée à partir de la moyenne des devoirs et de la composition ; la moyenne générale est pondérée par les coefficients. Le document ajoute le rang, l'appréciation, les zones de signature et un QR code. La bibliothèque ZXing produit les QR codes ; le logo est chargé depuis les ressources de l'application. Les téléchargements sont proposés depuis la liste des paiements et l'écran des bulletins, et les exports sont journalisés dans l'audit.

### 3.3.20. Relances des impayés

Un bouton « Relancer les impayés » permet à l'administrateur ou à la direction d'envoyer une notification aux élèves et parents ayant au moins une facture non réglée. Le serveur compare les factures attendues, définies par `FactureService`, aux paiements non annulés de chaque élève, regroupe les manquants et crée une notification par famille. L'opération est journalisée avec l'action `RELANCE` et renvoie le nombre d'élèves notifiés et de factures concernées. La même logique est exposée par `RelanceService` et peut être planifiée par `RelanceScheduler` via `application.relances.cron`.

### 3.3.21. Pagination étendue des notes et absences

Les endpoints des notes et des absences acceptent également les paramètres `page`, `size` et `sort`, avec le même plafonnement et la même liste blanche de colonnes que les élèves et les paiements. L'interface conserve toutefois le chargement complet de ces deux listes, car les moyennes, les filtres par classe et par matière et les statistiques sont calculés sur l'ensemble des notes. Cette capacité reste disponible pour les intégrations futures ou les volumes plus importants.

### 3.3.22. Notifications SMS aux familles

Un service `SmsService` complète les notifications internes et les e-mails. Il est désactivé par défaut et s'active par `application.sms.enabled`. Deux passerelles sont disponibles : `LoggingSmsProvider` trace les messages dans les journaux pour le développement, et `HttpSmsProvider` envoie un JSON `{ to, message, sender }` à une passerelle HTTP configurable par `SMS_API_URL` et `SMS_API_TOKEN`. Les numéros sénégalais à neuf chiffres sont normalisés en `+221...`. Les notifications d'absence, de paiement, de bulletin et de relance utilisent ce canal lorsque le destinataire est un numéro de téléphone ou lorsqu'un parent possède un téléphone connu.

### 3.3.23. Justification des absences

Les absences portent désormais un statut `justifiee`, un motif de justification, une date et l'auteur de la justification. Un élève ou son parent peut justifier une absence depuis Mon espace via `PUT /api/mon-espace/absences/{id}/justifier`. Le serveur vérifie que le compte connecté correspond bien à l'élève, à son parent ou au téléphone du parent, puis enregistre le motif et notifie la famille. L'interface affiche les absences justifiées et non justifiées, avec un formulaire de justification en ligne. Les administrateurs et professeurs conservent la possibilité d'archiver une absence saisie par erreur.

### 3.3.24. Relances automatiques des impayés

La logique de relance est extraite dans `RelanceService`, utilisée à la fois par le bouton manuel et par `RelanceScheduler`. Le planificateur est désactivé par défaut ; lorsqu'il est activé, il exécute la relance selon l'expression cron `application.relances.cron` (par défaut le lundi à 8 h). Les familles concernées reçoivent une notification interne, un e-mail et, si configuré, un SMS. Chaque exécution est journalisée dans l'audit avec l'action `RELANCE`.

### 3.3.25. Messagerie interne

Une messagerie interne permet aux utilisateurs d'échanger des messages directs ou de groupe. Le modèle s'organise autour de quatre entités : `Conversation` (type `DIRECT` ou `GROUP`, nom éventuel et clé unique), `ConversationParticipant` (login, date d'ajout, date de dernière lecture et indicateur `masquee`), `Message` (expéditeur, contenu, date d'envoi et rattachement à une conversation) et `MessageAttachment` (fichier, type MIME, taille et nom d'origine). Une conversation directe est identifiée par une clé déterministe `DIRECT:a|b`, ce qui garantit l'unicité du fil entre deux utilisateurs quel que soit celui qui l'ouvre. Les anciens messages, qui ne possédaient qu'un expéditeur et un destinataire, sont rattachés automatiquement à une conversation au démarrage par `MessagingMigrationRunner`, de façon idempotente.

Les endpoints `/api/messages` couvrent les conversations (`/conversations`, création directe ou de groupe, fil, envoi, marquage comme lu, suppression), le compteur de non-lus, la recherche de destinataires, ainsi que les contacts (`/contacts`, demandes entrantes et envoyées, acceptation, refus, blocage et retrait). Un contact peut être en attente, accepté, refusé, bloqué ou retiré ; le blocage est symétrique et empêche l'ouverture d'une conversation comme l'envoi d'un message. La suppression d'une discussion n'efface aucune donnée : elle positionne `masquee` à vrai pour le seul utilisateur concerné, conformément à la politique d'archivage de la plateforme ; le fil réapparaît si un nouveau message est échangé.

L'écran « Messagerie » présente à gauche la recherche d'utilisateurs, les demandes de contact, la liste des contacts et les conversations, et à droite le fil de discussion. La recherche n'affiche que le nom de la personne, jamais son matricule, son identifiant de connexion ou son téléphone ; le rôle (élève, enseignant, direction, parent ou administrateur) est affiché sous le nom. Les conversations de groupe affichent le nom du groupe, la liste de ses membres et l'auteur de chaque message. L'utilisateur peut créer un groupe à partir de ses contacts, accepter ou refuser une demande, bloquer ou retirer un contact et supprimer une discussion. Le temps réel repose sur un flux SSE (`GET /api/messages/stream`) authentifié par le jeton JWT dans l'en-tête, ce qui évite de placer le jeton dans l'URL. Chaque onglet ouvre sa connexion ; le serveur conserve les abonnements par login, diffuse les événements `MESSAGE`, `CONVERSATION` et `CONTACTS` après le commit de la transaction et envoie un battement de cœur toutes les vingt secondes. Le client Angular analyse les trames, met à jour le fil et les compteurs sans rechargement, et se reconnecte automatiquement avec un délai croissant en cas de coupure ; un rafraîchissement de secours toutes les trente secondes couvre les proxys qui interrompraient le flux.

Les pièces jointes sont prises en charge : l'utilisateur joint un fichier (5 Mo maximum) avant l'envoi, avec ou sans texte. Les formats autorisés sont les images (PNG, JPEG, GIF, WebP), le PDF, le texte et les documents Word ou Excel. Le fichier est stocké sur disque sous un nom aléatoire (`MessageAttachment`) et le nom d'origine est conservé pour l'affichage. Le téléchargement est réservé aux participants de la conversation et s'effectue avec un en-tête `Content-Disposition` adapté ; l'interface affiche un aperçu des images et un bouton de téléchargement pour les autres formats. Les pièces jointes déposées mais non rattachées à un message sont supprimées automatiquement au bout de vingt-quatre heures.

Le fil de discussion est chargé par pages de trente messages selon un curseur `before` (identifiant du plus ancien message affiché) ; l'interface propose un bouton pour charger les messages précédents, et les événements temps réel continuent d'alimenter la page courante. La recherche de destinataires est déléguée à une requête JPQL côté base qui filtre les comptes actifs par prénom, nom, nom complet ou identifiant, trie et limite à cinquante résultats, au lieu d'un filtrage en mémoire. Un index composite `(conversation_id, id)` accélère le parcours du fil.

### 3.3.26. Notes par classe au format bulletin

L'écran « Notes par classe » présente désormais les notes comme le tableau du bulletin : Matière, Devoir 1, Devoir 2 et Composition, sans coefficient ni moyenne. Un sélecteur de semestre permet de basculer entre le semestre 1 et le semestre 2. Lorsqu'une matière est choisie, les lignes sont regroupées par élève et par matière ; les devoirs sont classés par identifiant pour distinguer le premier et le deuxième devoir. Le même format est utilisé par l'enseignant pour la saisie : chaque élève dispose de trois champs (Devoir 1, Devoir 2, Composition). Un seul bouton « Enregistrer toutes les notes » remplace les enregistrements ligne par ligne : il valide l'ensemble des valeurs de la classe, puis met à jour ou crée toutes les notes en une seule requête via `POST /api/mon-espace/notes/bulk`. L'enseignant choisit la matière, la date et le semestre ; les notes existantes sont préremplies et peuvent être corrigées.

### 3.3.27. Sauvegarde et restauration

La continuité de service repose sur une procédure de sauvegarde PostgreSQL outillée. Le script `backup-postgres.sh` et son équivalent PowerShell produisent une archive `pg_dump` au format custom compressé, les rôles (`pg_dumpall --globals-only`), une archive des pièces jointes de la messagerie et une empreinte SHA-256 ; la lisibilité de l'archive est vérifiée par `pg_restore -l` avant validation, et une rétention configurable (quatorze jours par défaut) supprime les fichiers expirés. L'archive peut être chiffrée avec GPG et copiée hors site. La restauration (`restore-postgres.sh`) commence par une sauvegarde de sécurité préfixée `pre-restore-`, arrête l'application, exécute `pg_restore --clean --if-exists --no-owner --no-privileges --exit-on-error`, contrôle les tables `jhi_user` et `databasechangelog`, restaure les pièces jointes depuis l'archive correspondante, puis redémarre l'application et attend `/management/health`. La clé `DOU_SCHOOL_ENCRYPTION_KEY` est conservée séparément : sans elle, les champs chiffrés resteraient illisibles après restauration. Un test de bout en bout (`smoke-test.sh`) crée une base jetable, sauvegarde cent lignes, les supprime, restaure et vérifie leur présence ; il est exécuté dans la CI. Les commandes, la planification cron ou Planificateur de tâches et la procédure de retour arrière sont documentées dans `docs/EXPLOITATION.md`.

### 3.3.28. Vérification publique par QR code

Les reçus de paiement et les bulletins portent un QR code qui encode une URL de vérification signée. Le jeton contient le type de document et ses identifiants (paiement, ou élève, semestre et moyenne) et il est signé par HMAC-SHA256 avec une clé dédiée (`douschool.verification.secret`). L'endpoint public `GET /api/public/verification/{token}` ne requiert aucune authentification : il vérifie la signature, recharge le paiement ou l'élève et renvoie les métadonnées du document (nom, matricule, libellé, montant ou moyenne, date, statut). Un paiement annulé reste authentique mais est signalé comme annulé. La page Angular `/verifier/:token` affiche le résultat en français et en anglais, avec un état explicite pour un jeton invalide ou un service indisponible. L'URL publique (`PUBLIC_BASE_URL`) et la clé (`VERIFICATION_SECRET`) sont configurables ; la valeur par défaut de la clé est réservée au développement. Le filtre SPA autorise explicitement le préfixe `/verifier` afin que les jetons contenant un point soient servis par l'application Angular.


### 3.3.29. Limitation de débit et audit des vérifications QR

Les endpoints publics sensibles sont protégés par une fenêtre glissante en mémoire : trente vérifications QR par minute et par adresse IP, trente tentatives d'authentification par minute et cinq demandes de réinitialisation par heure. Le filtre s'exécute avant Spring Security et renvoie un code 429 accompagné de l'en-tête `Retry-After` lorsque la limite est atteinte. Les seuils sont configurables par `RATE_LIMIT_VERIFICATION_PER_MINUTE`, `RATE_LIMIT_AUTH_PER_MINUTE` et `RATE_LIMIT_RESET_PER_HOUR`. Chaque vérification, valide ou non, est consignée dans le journal d'audit avec l'action `QR_VERIFICATION`, le type de document, la référence, le résultat, l'adresse IP, l'empreinte SHA-256 du jeton et le User-Agent ; le jeton brut n'est jamais stocké. Le journal est consultable via `/api/audit-events?action=QR_VERIFICATION` et directement dans la page Audit, qui propose le filtre « Vérification QR ». Le stockage en mémoire convient à une instance unique ; un déploiement multi-instances utiliserait Redis ou la limitation du reverse proxy.

### 3.3.30. Annonces et tableau d'affichage

Le module Annonces permet à l'administrateur et à la direction de publier des informations sur un tableau d'affichage. Une annonce comporte un titre, un contenu, un auteur, une date de création, une date d'expiration facultative, un indicateur d'épinglage et une cible composée de rôles et/ou de classes. Une annonce sans cible est visible par tous. Sinon, elle est visible par les utilisateurs dont le rôle est ciblé ou dont la classe actuelle est ciblée : la classe d'un élève est déduite de sa dernière inscription, celle d'un parent de la dernière inscription de ses enfants. Les annonces sont consultables par tous les profils via `/annonces` ; seuls l'administrateur et la direction peuvent créer, modifier ou archiver. L'archivage est logique et audité. Les annonces sont triées par épinglage puis par date décroissante, et les annonces expirées ou archivées sont masquées du tableau.


## 3.4. Tests et validation


### 3.4.1. Stratégie de tests

La stratégie de tests est présentée dans le tableau 20.

**Tableau 20 — Stratégie de tests**

| Niveau | Outils | Objet | Exemples |
|---|---|---|---|
| Unitaire | JUnit 5 | Règles métier isolées | Calculs de moyennes, utilitaires |
| Intégration | MockMvc, Spring Boot Test | Contrôleurs, repositories, sécurité | CRUD, authentification, archivage |
| Composants | Vitest | Composants et services Angular | Formulaires, listes, espaces |
| Fonctionnel | Playwright | Scénarios de bout en bout | Connexion, changement obligatoire, audit, archivage, pilotage, filtre par classe, messagerie, annonces, reçus et bulletins PDF, vérification QR |
| Sécurité | Tests dédiés | Hachage, chiffrement, accès | Compte bloqué, champs chiffrés, changement obligatoire |

### 3.4.2. Tests backend

Les tests backend couvrent les entités principales (élèves, enseignants, classes, matières, inscriptions, notes, bulletins, absences, paiements, utilisateurs). Ils vérifient les opérations CRUD, les contraintes de validation, les règles de calcul et les mécanismes d'archivage.

Les comptes et la sécurité font l'objet de tests dédiés : création réservée à l'administrateur et à la direction, refus de création par un professeur, refus d'attribution de `ROLE_ADMIN` par la direction, protection des comptes administrateur, changement de mot de passe avec adresse de récupération, réinitialisation par clé, blocage temporaire après cinq échecs et refus des appels métier tant que le mot de passe initial n'a pas été changé.

Les indicateurs de pilotage, les exports CSV et les notifications font également l'objet de tests d'intégration : accès réservé à l'administrateur et à la direction, contenu des fichiers exportés, création des notifications pour l'élève et le parent lors d'une absence ou d'un paiement, et journalisation des exports.

Le bilan est le suivant : **475 tests backend**, répartis en **99 tests unitaires** (JUnit 5, Surefire) et **376 tests d'intégration** (Spring Boot Test, MockMvc, Failsafe), soit **475 réussites sur 475, un taux de réussite de 100 %**. La couverture combinée des tests unitaires et d'intégration, mesurée par JaCoCo, est de **74,8 % des lignes** (4 994 lignes couvertes sur 6 681), 71,6 % des instructions, 50,0 % des branches et 78,2 % des méthodes. La couverture est plus élevée sur le cœur métier : **88,2 % des lignes du domaine**, **90,7 % de la sécurité**, **77,6 % des services** et **93,3 % du filtre de changement de mot de passe**. Le taux global est abaissé par le code généré par JHipster (contrôleurs, DTO, configuration) qui n'est pas testé ligne à ligne.

Les tests de sécurité vérifient notamment :

- le hachage des mots de passe ;
- l'absence du mot de passe dans les réponses ;
- le chiffrement et le déchiffrement des champs sensibles ;
- le blocage temporaire après cinq échecs et l'absence de désactivation définitive ;
- l'obligation de changer le mot de passe initial ;
- le blocage des suppressions non autorisées ou des accès interdits ;
- l'archivage d'un élève avec conservation de ses notes et inscriptions ;
- l'annulation d'un paiement avec conservation de la trace et exclusion des totaux ;
- le journal d'audit et ses restrictions d'accès.

### 3.4.3. Tests frontend

Les tests frontend vérifient les composants de liste, de détail et d'édition, les formulaires, les messages d'erreur et les espaces personnels. Ils contrôlent également les gardes de routes et les services HTTP, ainsi que le tableau de bord de pilotage et les méthodes d'export CSV.

Le bilan est le suivant : **838 tests frontend** répartis dans **155 fichiers**, soit **838 réussites sur 838, un taux de réussite de 100 %**. La couverture mesurée par Vitest est de **58,8 % des lignes**, 61,5 % des instructions, 69,9 % des branches et 61,4 % des fonctions. Les tests sont exécutés avec `ng test --coverage` et les rapports sont produits aux formats texte et LCOV.

### 3.4.4. Cas de tests fonctionnels

Le tableau 21 présente un extrait des cas de tests fonctionnels.

**Tableau 21 — Cas de tests fonctionnels**

| ID | Scénario | Résultat attendu | Statut |
|---|---|---|---|
| T01 | Connexion avec un compte valide | Jeton JWT et redirection | Conforme |
| T02 | Connexion avec un mot de passe erroné | Message d'erreur et compteur incrémenté | Conforme |
| T03 | Cinquième échec consécutif | Compte bloqué 15 minutes, non désactivé | Conforme |
| T04 | Expiration du blocage ou levée par l'administrateur | Compte accessible, compteur remis à zéro | Conforme |
| T05 | Création d'un élève | Matricule généré et compte créé | Conforme |
| T06 | Inscription avec année scolaire | Inscription enregistrée et affichée | Conforme |
| T07 | Saisie d'une note valide | Note enregistrée, moyennes recalculées | Conforme |
| T08 | Saisie d'une note supérieure à 20 | Message d'erreur, note refusée | Conforme |
| T09 | Saisie par un professeur non autorisé | Accès refusé | Conforme |
| T10 | Calcul de la moyenne d'une matière | Résultat conforme à la formule | Conforme |
| T11 | Calcul de la moyenne semestrielle | Résultat pondéré par les coefficients | Conforme |
| T12 | Paiement d'une facture | Statut mis à jour, total recalculé | Conforme |
| T13 | Double paiement d'une facture | Paiement refusé | Conforme |
| T14 | Archivage d'une classe utilisée | Classe, inscriptions et emploi du temps archivés | Conforme |
| T15 | Archivage d'un élève utilisé | Élève archivé, compte désactivé, notes et paiements conservés | Conforme |
| T16 | Accès à un endpoint d'administration technique (métriques, journalisation) par la direction | Accès refusé (403) | Conforme |
| T17 | Affichage des notes et absences dans Mon espace | Données filtrées par élève | Conforme |
| T18 | Impression d'un bulletin par semestre | Bulletin du semestre sélectionné | Conforme |
| T19 | Création d'un compte par la direction | Compte créé (201), login = matricule, mot de passe initial `Passer123` | Conforme |
| T20 | Création d'un compte par un professeur | Accès refusé (403) | Conforme |
| T21 | Attribution de `ROLE_ADMIN` par la direction | Refus (403) | Conforme |
| T22 | Modification ou suppression d'un compte administrateur par la direction | Refus (403) | Conforme |
| T23 | Changement de mot de passe sans adresse de récupération | Refus (400), mot de passe inchangé | Conforme |
| T24 | Réinitialisation avec le lien reçu à l'adresse de récupération | Nouveau mot de passe accepté, ancien mot de passe refusé | Conforme |
| T25 | Annulation d'un paiement avec motif | Statut Annulé, paiement conservé, facture redevenue payable | Conforme |
| T26 | Consultation du journal d'audit par la direction | Événements paginés et filtrables | Conforme |
| T27 | Consultation du journal d'audit par un professeur | Accès refusé (403) | Conforme |
| T28 | Consultation du tableau de bord par la direction | Indicateurs affichés ; professeur refusé | Conforme |
| T29 | Export CSV des élèves | Fichier téléchargé, en-tête et lignes présents, audit enregistré | Conforme |
| T30 | Export CSV des paiements | Fichier téléchargé, statuts et montants présents | Conforme |
| T31 | Absence ou paiement enregistré | Notification interne créée pour l'élève et le parent | Conforme |
| T32 | Filtre des élèves par classe | Seuls les élèves inscrits dans la classe choisie sont affichés | Conforme |
| T33 | Graphiques du tableau de bord | Recettes sur six mois et absences par classe affichées | Conforme |
| T34 | Recherche globale depuis la navigation | Résultats groupés et liens vers les fiches | Conforme |
| T35 | Créneau chevauchant un autre cours | Refus (400), message de conflit | Conforme |
| T36 | Téléchargement d'un reçu de paiement | PDF valide avec en-tête, montant et QR code | Conforme |
| T37 | Téléchargement d'un bulletin | PDF valide avec devoirs, composition, moyenne et QR code | Conforme |
| T38 | Relance des impayés | Notifications créées, nombre de familles et de factures renvoyé | Conforme |
| T39 | Envoi SMS en mode journal | Numéro normalisé et message tracé | Conforme |
| T40 | Justification d'une absence par le parent | Absence justifiée, motif conservé, notification créée | Conforme |
| T41 | Justification par un autre parent | Accès refusé (403) | Conforme |
| T42 | Relance automatique des impayés | Notifications créées et audit RELANCE | Conforme |
| T43 | Envoi d'un message interne | Message créé et affiché dans le fil | Conforme |
| T44 | Consultation des messages non lus | Compteur décrémenté après lecture | Conforme |
| T45 | Message à soi-même ou destinataire inconnu | Refus (400) | Conforme |
| T46 | Notes par classe au semestre 1 | Colonnes Devoir 1, Devoir 2 et Composition | Conforme |
| T47 | Saisie groupée des trois notes | Notes créées puis mises à jour sans doublon | Conforme |
| T48 | Enregistrement global des notes de la classe | Toutes les notes saisies enregistrées en un clic | Conforme |
| T49 | Création d'un groupe de discussion | Conversation GROUP avec ses membres | Conforme |
| T50 | Demande de contact acceptée puis refusée | Statut mis à jour et contacts synchronisés | Conforme |
| T51 | Blocage d'un utilisateur | Conversation refusée (400) | Conforme |
| T52 | Suppression d'une discussion | Discussion masquée pour le seul utilisateur | Conforme |
| T53 | Réception d'un message en temps réel | Message affiché sans rechargement dans un second onglet | Conforme |
| T54 | Sauvegarde puis restauration PostgreSQL | Les 100 lignes de la base de test sont restaurées à l'identique | Conforme |
| T55 | Envoi d'une pièce jointe avec un message | Fichier stocké, nom et taille affichés | Conforme |
| T56 | Téléchargement par un non-participant | Accès refusé (403) | Conforme |
| T57 | Dépôt d'un type de fichier interdit | Refus (400) | Conforme |
| T58 | Vérification publique d'un reçu signé | Document authentique et montant affichés | Conforme |
| T59 | Vérification d'un reçu annulé | Document authentique signalé comme annulé | Conforme |
| T60 | Vérification avec un jeton falsifié | Document non reconnu (404) | Conforme |
| T61 | Démarrage en production avec les secrets d'exemple | Refus explicite au démarrage | Conforme |
| T62 | Réponse HTTP de l'application | CSP, X-Frame-Options, Referrer-Policy présents | Conforme |
| T63 | Accès HTTPS via le reverse proxy | Redirection HTTP vers HTTPS, certificat valide, HSTS | Conforme |
| T64 | Rafale de vérifications QR | Réponse 429 et en-tête Retry-After après la limite | Conforme |
| T65 | Vérification d'un QR code | Événement QR_VERIFICATION avec IP et empreinte du jeton | Conforme |
| T66 | Pagination du fil de discussion | Pages de trente messages, curseur before et chargement des précédents | Conforme |
| T67 | Recherche de destinataires | Filtrage et tri côté base, limité à cinquante résultats | Conforme |
| T68 | Annonce ciblée par rôle | Visible par le rôle ciblé, invisible pour les autres | Conforme |
| T69 | Annonce ciblée par classe | Visible par les élèves de la classe | Conforme |
| T70 | Archivage d'une annonce | Annonce masquée du tableau et conservée en base | Conforme |

### 3.4.5. Résultats des tests

Les tests exécutés ont permis de valider les fonctionnalités prioritaires. Les anomalies détectées concernaient principalement l'intégrité référentielle, la migration des données et l'affichage des données filtrées. Elles ont été corrigées par des contrôles, des archivages encadrés et des tests dédiés.

Le bilan consolidé est le suivant :

- **tests backend** : 475 tests (99 unitaires, 376 d'intégration), 475 réussis, 0 échec ;
- **tests frontend** : 838 tests (155 fichiers), 838 réussis, 0 échec ;
- **tests de bout en bout** : 17 scénarios Playwright, 17 réussis, 0 échec ;
- **total** : 1 313 tests automatisés et 17 scénarios E2E, **taux de réussite de 100 %** ;
- **couverture backend** : 74,8 % des lignes, 71,6 % des instructions, 50,0 % des branches, 78,2 % des méthodes ;
- **couverture frontend** : 58,8 % des lignes, 61,5 % des instructions, 69,9 % des branches, 61,4 % des fonctions.

Ces résultats sont obtenus avec `mvn verify` pour le backend (JUnit 5, MockMvc, JaCoCo) et `ng test --coverage` pour le frontend (Vitest). La couverture globale est modérée parce qu'elle inclut le code généré par JHipster ; sur le cœur métier, elle atteint 88,2 % pour le domaine, 90,7 % pour la sécurité et 77,6 % pour les services. Les scénarios de gestion des comptes et de récupération ont également été exécutés : création d'un compte par la direction, refus de création par un professeur, refus d'attribution du rôle administrateur, protection des comptes administrateur, changement de mot de passe avec adresse de récupération, réinitialisation par lien SMTP, blocage temporaire, archivage d'un élève, annulation motivée d'un paiement, consultation du journal d'audit, justification d'une absence, envoi de SMS en mode journal, relance des impayés et envoi d'un message interne.

Les dix-sept scénarios Playwright couvrent la connexion, le changement obligatoire du mot de passe jusqu'à la reconnexion avec le nouveau mot de passe, le journal d'audit, l'archivage, le pilotage, le filtre par classe, la messagerie, les annonces, le téléchargement des reçus et des bulletins PDF et leur vérification publique, y compris le cas d'un reçu annulé.

Un test de charge a été exécuté avec k6 sur une instance locale, avec quarante utilisateurs virtuels répartis entre lectures authentifiées et vérifications QR. La campagne a produit 7 347 requêtes, soit 178,1 requêtes par seconde, avec 0 % d'erreur et un temps de réponse au 95e centile de 196 ms ; les vérifications QR restent sous 88 ms au 95e centile. La première campagne n'atteignait que 2,7 requêtes par seconde avec 14 % d'échecs : la ressource de vérification ouvrait une transaction en lecture pendant que l'audit en ouvrait une seconde, ce qui saturait le pool de connexions et bloquait les requêtes trente secondes. La suppression de la transaction englobante a multiplié le débit par soixante-cinq et ramené le taux d'erreur à zéro. Le même mécanisme a été généralisé aux écritures métier : lorsqu'une transaction est active, l'audit est mis en file et écrit par un thread dédié, ce qui supprime la seconde connexion imbriquée ; un test d'intégration avec un pool de deux connexions et dix transactions concurrentes vérifie ce comportement. Sur les écritures auditées, 2 966 requêtes ont été traitées à 132,3 requêtes par seconde, avec 0 % d'erreur et un temps de réponse au 95e centile de 76 ms ; les 2 925 mises à jour et les 20 archivages ont tous été journalisés. La pile de production complète (Docker, PostgreSQL 16, Caddy et HTTPS) a ensuite été validée sur une instance : 4 692 requêtes ont été traitées à 116,3 requêtes par seconde, avec 0 % d'erreur et un temps de réponse au 95e centile de 293 ms ; la redirection HTTP vers HTTPS, les en-têtes de sécurité, la sauvegarde et la restauration complètes ont été vérifiées, ainsi que la limitation à trente vérifications QR par minute.

### 3.4.6. Limites des tests

Les tests automatisés ne couvrent pas encore l'ensemble des combinaisons de rôles et de données. Les tests d'intrusion approfondis restent à planifier et la messagerie temps réel n'est pas incluse dans le test de charge. La validation auprès d'un panel élargi d'utilisateurs constitue également une étape complémentaire. Enfin, la mesure de performance a été réalisée en local sur H2 puis rejouée sur la pile Docker/PostgreSQL, avec une seule instance et un jeu de données réduit ; elle devra être reproduite à plus grande échelle sur le déploiement cible.


## 3.5. Déploiement et exploitation


### 3.5.1. Environnements

Les environnements sont présentés dans le tableau 22.

**Tableau 22 — Environnements de déploiement**

| Environnement | Base de données | Usage | Particularités |
|---|---|---|---|
| Développement | H2 (fichier local) | Développement et tests locaux | Démarrage rapide, console H2 |
| Test | H2 mémoire | Tests automatisés | Isolation des données |
| Production | PostgreSQL | Exploitation | Sauvegardes, supervision, HTTPS |

### 3.5.2. Construction et packaging

Le backend est compilé avec Maven. Le frontend est construit avec Angular CLI. Les artefacts sont assemblés de manière à servir l'application web et l'API depuis le même déploiement, conformément à l'architecture monolithique retenue.

L'intégration continue est assurée par un workflow GitHub Actions. Quatre jobs valident chaque modification : le backend exécute `mvn verify` (tests unitaires, tests d'intégration et rapports JaCoCo), le frontend exécute le lint, les tests Vitest avec couverture et le build Angular, un job Playwright démarre l'application et rejoue les scénarios de bout en bout, et un job de sauvegarde/restauration démarre PostgreSQL, sauvegarde une base jetable, la restaure et vérifie les données. Ces scénarios couvrent la connexion, le changement obligatoire du mot de passe initial, la consultation du journal d'audit, l'archivage d'une matière depuis l'interface et la réception d'un message en temps réel. Sur la branche `master`, un cinquième job construit l'image Docker avec Jib. Les rapports Playwright et les journaux du backend sont publiés comme artefacts en cas d'échec.

### 3.5.3. Migrations

Liquibase applique les migrations au démarrage. Les changelogs versionnent la création des tables, les contraintes, les index, les données de référence et les évolutions de schéma. Cette approche garantit la reproductibilité et facilite les mises à jour.

### 3.5.4. Configuration

Les paramètres sensibles sont externalisés : URL de la base, identifiants, clé de chiffrement, profil Spring. La clé `DOU_SCHOOL_ENCRYPTION_KEY` doit être conservée de manière stable et sauvegardée séparément de la base. La messagerie est configurée par les variables `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM` et `MAIL_BASE_URL`. Les pièces jointes utilisent `MESSAGING_ATTACHMENTS_DIR` (répertoire de stockage) et `MESSAGING_MAX_ATTACHMENT_SIZE` (5 Mo par défaut) ; en production, le volume Docker `attachments-data` est monté sur `/app/data/attachments`. La vérification des QR codes utilise `VERIFICATION_SECRET` (clé HMAC dédiée) et `PUBLIC_BASE_URL` (URL publique encodée dans les QR codes). Le domaine public et le certificat sont configurés par `DOMAIN` et `ACME_EMAIL`. Les limites de débit sont réglées par `RATE_LIMIT_VERIFICATION_PER_MINUTE`, `RATE_LIMIT_AUTH_PER_MINUTE` et `RATE_LIMIT_RESET_PER_HOUR`. En développement, un serveur SMTP local de test permet de vérifier la réception des messages sans dépendre d'un fournisseur externe.

### 3.5.5. Sauvegarde et supervision

La sauvegarde de la base PostgreSQL et des pièces jointes est outillée : archive compressée, rôles, empreinte SHA-256, vérification de lisibilité, rétention, chiffrement GPG optionnel et restauration avec sauvegarde de sécurité. Un test de sauvegarde puis de restauration est exécuté dans la CI et la procédure est décrite dans `docs/EXPLOITATION.md`. La planification (cron ou Planificateur de tâches) et la copie hors site restent à configurer selon l'infrastructure. La supervision est outillée : métriques Micrometer exposées à Prometheus, tableau de bord Grafana et cinq règles d'alerte (indisponibilité, taux de 5xx, latence p95, saturation du pool de connexions, file d'audit). L'alerte d'indisponibilité a été déclenchée puis résolue en conditions réelles ; les journaux techniques complètent le diagnostic.

### 3.5.6. Sécurité du déploiement

Le profil `prod` refuse de démarrer si les secrets d'exemple sont encore utilisés : mot de passe PostgreSQL, secret JWT, clé AES-256-GCM, secret de vérification des QR codes et URL publique HTTPS sont contrôlés au démarrage (`ProductionSecretsValidator`). Cette barrière évite qu'un déploiement reproduise la configuration de développement. Le déploiement Docker place l'application derrière **Caddy**, qui termine le HTTPS (Let's Encrypt), redirige HTTP vers HTTPS et ajoute une politique de sécurité stricte : HSTS, CSP (`script-src 'self'`, `img-src 'self' data: blob:`), `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy`, `Permissions-Policy` et suppression de l'en-tête `Server`. Le proxy relaie le flux SSE sans mise en tampon et limite le corps des requêtes à 10 Mo. L'application n'écoute que sur `127.0.0.1:8080` ; Spring Security applique également ces en-têtes aux accès directs, y compris à la page HTML servie par le filtre SPA. La CSP a été vérifiée avec les pièces jointes (URL `blob:`) et le temps réel. Le domaine et le certificat sont configurés par `DOMAIN` et `ACME_EMAIL`, et `PUBLIC_BASE_URL` doit pointer vers ce domaine.

### 3.5.7. Formation et documentation

La mise en service suppose une formation des utilisateurs par rôle : administrateur, direction, professeurs, élèves et parents. Un guide utilisateur présente les écrans principaux, les règles de gestion et les bonnes pratiques de sécurité.

{{PAGEBREAK}}

# CHAPITRE 4 — RÉSULTATS, DISCUSSION ET PERSPECTIVES

Cette partie évalue la solution réalisée, discute ses apports et ses limites, et présente les perspectives d'évolution.


## 4.1. Évaluation des résultats


### 4.1.1. Rappel des objectifs

Le projet visait à concevoir et à mettre en œuvre une plateforme intégrée de gestion scolaire, en couvrant les processus administratifs, pédagogiques et financiers, avec un niveau de sécurité adapté.

### 4.1.2. Couverture fonctionnelle

Le tableau 23 met en relation les objectifs et les résultats obtenus.

**Tableau 23 — Résultats par rapport aux objectifs**

| Objectif | Indicateur | Résultat |
|---|---|---|
| Gérer les comptes et les rôles | Création, rôles, réactivation, restrictions de la direction | Réalisé |
| Gérer le mot de passe et sa récupération | Adresse de récupération, envoi SMTP, clé à durée limitée | Réalisé |
| Gérer les élèves et les enseignants | CRUD, matricule, compte automatique, archivage réversible | Réalisé |
| Gérer les parents | CRUD, téléphone 9 chiffres comme login, liaison élève-parent | Réalisé |
| Gérer les classes et les matières | CRUD, affectations, coefficients | Réalisé |
| Gérer les inscriptions | Date, classe, année scolaire | Réalisé |
| Gérer les notes | Saisie, contrôle 0–20, restrictions | Réalisé |
| Gérer les bulletins | Calculs, rang, appréciation, publication par semestre, impression | Réalisé |
| Gérer les absences | Saisie, consultation, archivage | Réalisé |
| Gérer l'emploi du temps | Grille, cours, salles | Réalisé |
| Gérer les paiements | Factures, statuts, anti-double paiement, annulation motivée | Réalisé |
| Tracer les actions sensibles | Journal d'audit paginé et filtrable, accès administrateur et direction | Réalisé |
| Sécuriser la plateforme | JWT, BCrypt, AES-256-GCM, RBAC, changement obligatoire, blocage temporaire | Réalisé |
| Tester la solution | 1 313 tests automatisés et 17 scénarios E2E, 100 % de réussite, couverture mesurée | Réalisé |
| Notifications de publication | Notification des élèves et parents à la publication | Réalisé |
| Piloter l'établissement | Tableau de bord : effectifs, recettes, impayés, absences, moyenne | Réalisé |
| Exporter les données | Exports CSV élèves et paiements, journalisés dans l'audit | Réalisé |
| Filtrer les élèves par classe | Sélection d'une classe et liste des élèves inscrits | Réalisé |
| Visualiser les tendances | Graphiques des recettes sur six mois et des absences par classe | Réalisé |
| Rechercher rapidement une information | Recherche globale élèves, parents, classes, enseignants | Réalisé |
| Fiabiliser l'emploi du temps | Refus des chevauchements de classe, d'enseignant ou de salle | Réalisé |
| Produire des documents officiels | Reçus de paiement et bulletins PDF avec logo et QR code | Réalisé |
| Relancer les familles | Notification des impayés aux élèves et parents | Réalisé |
| Informer les familles par SMS | Absences, paiements, bulletins et relances | Réalisé |
| Justifier les absences | Élève ou parent, motif, statut et traçabilité | Réalisé |
| Automatiser les relances | Planification cron configurable des impayés | Réalisé |
| Communiquer en interne | Messagerie directe et de groupe, contacts, demandes, blocage, non-lus | Réalisé |
| Diffuser des annonces | Tableau d'affichage ciblé par rôle ou classe, archivage | Réalisé |
| Saisir les notes comme au bulletin | Devoir 1, Devoir 2, Composition par classe et semestre | Réalisé |
| Notifier les absences et paiements | Notifications internes et e-mails transactionnels | Réalisé |
| Comptabilité et budgets | — | Non réalisé (perspective) |

### 4.1.3. Illustration de l'espace Direction

La figure 19 présente l'espace de la direction. On y observe la vue d'ensemble, les actions rapides et le suivi par élève avec les cartes Paiements, Bulletin, Notes et Absences.

![Figure 19 — Mon espace : vue Direction](images/mon-espace-direction.png)

### 4.1.4. Résultats en matière de sécurité

Les mécanismes suivants ont été mis en œuvre et vérifiés :

- hachage BCrypt des mots de passe et absence d'exposition dans les réponses API ;
- authentification JWT et contrôle des accès par rôle ;
- stockage du jeton dans `sessionStorage` par défaut, `localStorage` seulement en mode « session ouverte », avec suppression à la déconnexion ;
- chiffrement AES-256-GCM des champs sensibles, avec migration des données existantes ;
- changement obligatoire du mot de passe initial, contrôlé côté serveur par un indicateur et un filtre ;
- blocage temporaire de quinze minutes après cinq échecs, avec déblocage automatique et levée possible par l'administration ;
- restriction des accès de la direction aux fonctions métier et à la gestion des comptes, sans administration technique et sans gestion des comptes administrateur ;
- adresse de récupération obligatoire au changement de mot de passe et réinitialisation par lien SMTP à durée limitée ;
- validation des entrées, requêtes paramétrées et archivage des données financières ;
- journal d'audit des actions sensibles, consultable par l'administrateur et la direction ;
- politique de mot de passe renforcée : douze caractères, complexité minimale, mots courants et historique des trois derniers ;
- exports CSV journalisés et notifications transactionnelles limitées aux destinataires concernés ;
- annulation motivée des paiements avec conservation de l'historique et exclusion des totaux ;
- prise en compte de la loi n° 2008-12 sur la protection des données personnelles, notamment pour les mineurs [SEN08].

Ces mesures réduisent les risques de divulgation, d'usurpation, de blocage abusif et d'accès non autorisé. Elles ne dispensent pas d'un audit de sécurité indépendant ni d'une déclaration à la Commission des Données Personnelles avant un déploiement réel.

### 4.1.5. Performance et ergonomie

Le besoin non fonctionnel BNF02 fixe un temps de réponse inférieur à deux secondes pour les listes. La mesure a été réalisée sur l'application en fonctionnement, avec un jeton administrateur, après une requête de préchauffage, sur quinze requêtes successives par endpoint. L'environnement est local (profil de développement, base H2, jeu de données de démonstration) ; les valeurs incluent le temps réseau local et la sérialisation JSON.

- `GET /api/eleves` : moyenne 117,6 ms ; minimum 95,1 ms ; maximum 185,4 ms ; 95e percentile 185,4 ms ;
- `GET /api/classes` : moyenne 122,3 ms ; minimum 100,3 ms ; maximum 158,3 ms ; 95e percentile 158,3 ms ;
- `GET /api/inscriptions` : moyenne 95,2 ms ; minimum 80,9 ms ; maximum 110,0 ms ; 95e percentile 110,0 ms ;
- `GET /api/notes` : moyenne 101,6 ms ; minimum 75,6 ms ; maximum 157,1 ms ; 95e percentile 157,1 ms ;
- `GET /api/paiements` : moyenne 117,1 ms ; minimum 95,1 ms ; maximum 137,0 ms ; 95e percentile 137,0 ms.

Toutes les mesures restent très en-dessous de la limite de deux secondes, avec un maximum observé de 185,4 ms. Ces résultats valident BNF02 pour un usage mono-établissement. Ils ne constituent pas un test de charge : ils devront être complétés par une mesure sur PostgreSQL, avec plusieurs utilisateurs simultanés et des volumes proches de la réalité.

L'interface est par ailleurs responsive et organisée par rôle. Les messages d'erreur ont été améliorés, notamment pour les archivages, les blocages de compte et les validations.

### 4.1.6. Validation par les tests

Les tests backend et frontend ont validé les fonctionnalités prioritaires. Le bilan est de **1 313 tests automatisés** (475 backend et 838 frontend) et de **17 scénarios de bout en bout**, avec **100 % de réussite**. La couverture atteint 74,8 % des lignes côté backend et 58,8 % côté frontend ; sur le cœur métier, elle est de 88,2 % pour le domaine, 90,7 % pour la sécurité et 77,6 % pour les services. Les scénarios fonctionnels ont couvert l'authentification, le changement obligatoire de mot de passe, le blocage temporaire, la saisie des notes, les notes par classe au format bulletin, l'enregistrement global des notes, les paiements, les inscriptions, l'archivage des élèves, la pagination des listes, le tableau de bord et ses graphiques, la recherche globale, le contrôle des conflits d'emploi du temps, les exports CSV, les reçus et bulletins PDF, leur vérification publique, les annonces, les notifications internes, les SMS, la messagerie interne, la justification des absences et les relances d'impayés manuelles ou automatiques. Les anomalies détectées ont été corrigées et des tests de non-régression ont été ajoutés. Le test de charge k6 a mesuré 178,1 requêtes par seconde avec 0 % d'erreur et un p95 de 196 ms pour quarante utilisateurs virtuels.


## 4.2. Discussion et limites


### 4.2.1. Obstacles rencontrés

Plusieurs difficultés ont jalonné le projet.

**L'intégrité référentielle et la traçabilité.** La suppression d'une entité référencée par d'autres tables provoquait des erreurs, et la suppression en cascade d'un élève effaçait ses notes et ses paiements. La solution a consisté à généraliser l'**archivage** : toutes les entités métier sont conservées, masquées des listes courantes, et leurs dépendances sont archivées sans suppression physique. Seuls les comptes de connexion sont désactivés.

**La conciliation sécurité et simplicité d'usage.** Le mot de passe initial unique et les identifiants prévisibles facilitaient la distribution des comptes, mais affaiblissaient la sécurité. Le changement obligatoire à la première connexion, contrôlé côté serveur, a permis de conserver la simplicité de création tout en supprimant l'accès durable avec un mot de passe connu. Le blocage temporaire a remplacé la désactivation définitive pour éviter qu'un tiers ne bloque un compte.

**La migration des données.** Le chiffrement des champs existants et le hachage des anciens mots de passe ont nécessité une procédure idempotente et des tests spécifiques.

**La gestion de la clé de chiffrement.** La clé doit rester stable ; sa perte rendrait les données chiffrées illisibles. Une politique de sauvegarde et de documentation a été recommandée.

**La qualité des données.** Les données de démonstration contenaient des incohérences (élèves sans classe, notes sans matière, libellés artificiels). Des contrôles et des migrations ont été nécessaires.

**L'adaptation de l'interface aux rôles.** La multiplicité des profils a demandé une attention particulière à la navigation et au filtrage des données.

### 4.2.2. Avantages et inconvénients

Le tableau 24 synthétise les avantages et les limites de la solution.

**Tableau 24 — Avantages et inconvénients**

| Avantages | Inconvénients |
|---|---|
| Centralisation des données scolaires | Absence de notifications push et d'envoi généralisé d'e-mails |
| Règles métier explicites et calculs automatiques | Absence de comptabilité générale et de budgets |
| Sécurité renforcée (BCrypt, AES, JWT, RBAC, changement obligatoire, blocage temporaire) | Dépendance à la clé de chiffrement et au serveur SMTP |
| Séparation claire des rôles | Audit métier à compléter ; sauvegardes outillées |
| Archivage des élèves et conservation des données financières | Volume de données conservé plus important |
| Journal d'audit des actions sensibles | Volume du journal à superviser et à archiver |
| Annulation motivée des paiements avec historique | Les totaux doivent exclure explicitement les paiements annulés |
| Architecture monolithique simple à déployer | Montée en charge limitée sans évolution architecturelle |
| Interface adaptée aux profils | Application web uniquement, pas de version mobile native |

### 4.2.3. Réponses aux questions de recherche

Cette section reprend les quatre sous-questions formulées au point 1.1.4.

**Comment modéliser les entités et les relations d'un établissement scolaire de manière cohérente ?** Le modèle de domaine a été construit autour de treize entités principales (élève, parent, enseignant, classe, matière, inscription, note, bulletin, paiement, absence, emploi du temps, notification, compte) et formalisé par un diagramme de classes, un modèle relationnel, un dictionnaire de données et des contraintes d'intégrité. Les relations porteuses de sens métier — inscription à une classe et à une année, note rattachée à une matière et à un élève, paiement rattaché à une facture — ont été explicitées. Les tests d'intégration ont vérifié les contraintes et les cardinalités. La réponse est donc positive, avec une limite : le modèle couvre un établissement, pas un réseau multi-établissements.

**Comment traduire les règles métier (notes, coefficients, moyennes, factures, années scolaires) en traitements fiables ?** Les règles ont été placées dans la couche service et dans les contrôleurs, et non dans l'interface : génération du matricule, contrôle de la plage 0–20, coefficients de 1 à 6, calcul de la moyenne de matière puis de la moyenne pondérée, rang dans la classe, année scolaire d'octobre à juillet, codes de facture et contrôle du double paiement. Chaque règle est couverte par un test ou un scénario fonctionnel. Les calculs de bulletin et les paiements ont été vérifiés sur des cas nominaux et des cas limites. La fiabilité repose sur la validation serveur et sur l'absence de calcul critique côté navigateur.

**Comment garantir que chaque acteur n'accède qu'aux données qui le concernent ?** Le contrôle combine le rôle et la propriété de la donnée. Les endpoints de gestion sont réservés à l'administrateur et à la direction ; la direction ne peut pas attribuer `ROLE_ADMIN` ni toucher aux comptes administrateur ; les professeurs sont limités à leurs classes et à leur spécialité ; les élèves et les parents passent par `/api/mon-espace`, qui filtre les données par login et par lien de parenté. Les tests d'accès vérifient les réponses 403 et l'absence de fuite horizontale. La limite est l'absence d'un journal d'audit métier complet, qui permettrait de reconstituer toutes les consultations.

**Comment protéger les données sensibles tout en conservant une utilisation simple ?** La protection est multicouche : BCrypt pour les mots de passe, AES-256-GCM pour les champs sensibles, JWT à durée limitée, contrôle d'accès par rôle, changement obligatoire du mot de passe initial, blocage temporaire après cinq échecs, adresse de récupération et réinitialisation par lien SMTP. L'utilisateur n'a qu'un identifiant et un mot de passe à retenir ; le changement initial et l'adresse de récupération sont les seules étapes supplémentaires. Les données de mineurs sont traitées selon les principes de la loi n° 2008-12 [SEN08]. La limite est que la sécurité repose sur une clé de chiffrement et un serveur SMTP dont la disponibilité et la sauvegarde doivent être garanties.

### 4.2.4. Discussion des hypothèses

Les hypothèses formulées au point 1.1.5 peuvent être confrontées aux résultats.

**Hypothèse 1 — la centralisation et la formalisation des règles réduisent les erreurs.** Elle est confirmée sur le plan technique : les calculs de moyennes, de rang et de factures sont automatisés et testés, et les incohérences de données sont bloquées par les contraintes. Elle reste partiellement validée sur le plan organisationnel, faute d'étude d'usage auprès d'un panel élargi.

**Hypothèse 2 — un monolithe bien structuré est adapté à un établissement de taille moyenne.** Elle est confirmée par la simplicité de déploiement (un seul artefact, Docker, PostgreSQL) et par les temps de réponse mesurés. Elle trouve ses limites au-delà d'un établissement ou en cas de forte concurrence, où une extraction de services ou une montée en charge deviendrait nécessaire.

**Hypothèse 3 — la sécurité doit être intégrée dès la conception.** Elle est confirmée par la présence de la sécurité à chaque couche : modèle de compte, hachage, chiffrement, RBAC, filtre de changement obligatoire, blocage temporaire et archivage. La nuance est que la sécurité n'est jamais définitive : elle dépend de la clé, du SMTP, de la configuration HTTPS et d'une surveillance continue.

**Hypothèse 4 - une démarche agile et des tests réguliers valident progressivement la solution.** Elle est confirmée par les 1 313 tests automatisés, les scénarios fonctionnels et les corrections issues des anomalies. La limite est que la couverture reste partielle (74,8 % des lignes backend en combinant tests unitaires et d'intégration), que le test de charge doit être reproduit sur PostgreSQL et que les tests d'intrusion n'ont pas été menés.

### 4.2.5. Limites

Les notifications internes, les e-mails et les SMS, la messagerie interne, les reçus PDF, les bulletins PDF, les notes par classe au format bulletin, la recherche globale, le contrôle des conflits d'emploi du temps, la justification des absences et les relances automatiques sont désormais opérationnels. Les limites principales restent l'absence de notifications push, d'analyse antivirus des pièces jointes, de comptabilité générale, d'audit métier exhaustif, de planification intégrée des sauvegardes (les scripts sont fournis) et de tests de charge à grande échelle. La validation auprès d'un grand nombre d'utilisateurs reste à réaliser. Le test de charge local doit être reproduit à plus grande échelle sur PostgreSQL ; les tests d'intrusion approfondis n'ont pas été menés.


## 4.3. Perspectives d’évolution


### 4.3.1. Notifications par e-mail et messagerie

La messagerie transactionnelle est désormais utilisée pour la réinitialisation des mots de passe, la publication des bulletins, les absences, les paiements et les relances, avec un canal SMS pour les familles. La messagerie interne permet les échanges directs et de groupe, la gestion des contacts, les demandes, le blocage, la suppression d'une discussion et le partage de pièces jointes, avec un flux temps réel SSE ; des notifications push et un stockage objet (S3 ou MinIO) pour les pièces jointes compléteraient ce dispositif.

### 4.3.2. Comptabilité et budgets

Un module de comptabilité permettrait de suivre les recettes, les dépenses, les budgets et les états financiers, en complément des paiements scolaires.

### 4.3.3. Audit et sauvegardes

La procédure de sauvegarde et de restauration est désormais outillée et testée en CI. La mise en place d'une piste d'audit métier et la planification automatique des sauvegardes avec copie hors site renforceraient encore la gouvernance et la continuité de service.

### 4.3.4. Application mobile et mode hors ligne

Une application mobile ou une progressive web app (PWA) avec cache hors ligne faciliterait l'utilisation dans les zones à connectivité limitée.

### 4.3.5. Multi-établissements et analytique

Le tableau de bord de pilotage couvre les indicateurs courants. Son extension à des séries temporelles, à des comparaisons annuelles et à une gestion multi-établissements ouvrirait la voie à un usage à plus grande échelle.

# CONCLUSION GÉNÉRALE

Ce mémoire avait pour objet la conception et la mise en œuvre de **Dou School**, une plateforme web destinée à la gestion intégrée d'un établissement scolaire, depuis l'analyse des besoins jusqu'à la validation de la solution. Le travail a suivi une démarche incrémentale : étude du contexte et des pratiques existantes, formalisation des besoins fonctionnels et non fonctionnels, modélisation UML, choix d'une architecture monolithique modulaire, développement des modules, sécurisation, tests et préparation du déploiement.

**État d'avancement et atteinte des objectifs.** Les objectifs définis au chapitre 1 et rappelés dans le tableau 23 ont été atteints. La plateforme couvre la gestion des élèves, des enseignants, des parents, des classes, des matières, des inscriptions, des notes, des bulletins, des absences, de l'emploi du temps et des paiements. Les règles métier sont effectivement appliquées : matricules automatiques, année scolaire d'octobre à juillet, notes de 0 à 20, coefficients de 1 à 6, calculs de moyennes et de rang, factures scolaires, archivage des élèves, annulation motivée des paiements et journal d'audit. La publication des bulletins par semestre, avec notification des élèves et des parents, est opérationnelle. La gestion des comptes associe l'administrateur et la direction, avec des restrictions qui empêchent toute élévation de privilèges. La politique de mot de passe impose un changement obligatoire à la première connexion et une adresse de récupération, et permet une réinitialisation par lien transmis par SMTP. Les 1 313 tests automatisés (475 backend, 838 frontend), les 17 scénarios de bout en bout et le test de charge confirment ces résultats, avec un taux de réussite de 100 %. Les éléments non réalisés — comptabilité générale, notifications push et application mobile native — relevaient du hors-périmètre défini au chapitre 1 et sont présentés comme des prolongements.

**Difficultés rencontrées et analysées.** Plusieurs difficultés ont jalonné le projet. Sur le plan technique, l'intégrité référentielle et la traçabilité ont conduit à généraliser l'archivage à toutes les entités métier, en conservant notes et paiements ; la migration des données existantes a imposé une procédure idempotente de chiffrement et de hachage ; la stabilité de la clé de chiffrement a exigé une politique de sauvegarde distincte de la base. L'alignement des droits entre l'administrateur et la direction a demandé une matrice explicite, une vérification systématique des points d'accès et des contrôles serveur destinés à prévenir l'élévation de privilèges. La mise en place de la messagerie a conduit à externaliser la configuration SMTP et à prévoir un environnement de test. Sur le plan organisationnel, la clarification progressive des besoins et la qualité inégale des données de démonstration ont imposé des allers-retours entre spécification, modélisation et implémentation. Ces difficultés ont été traitées par la traçabilité besoins-modules-tests, des tests de non-régression et une documentation continue des choix.

**Valeur ajoutée du travail.** Au-delà des fonctionnalités livrées, le projet a produit des artefacts réutilisables : projet StarUML, dictionnaire de données, matrice des droits, jeu de cas de tests et guide d'installation. La contribution principale réside dans la traduction de règles métier en contraintes vérifiables et dans l'articulation entre simplicité d'usage et exigences de sécurité. Le travail a notamment consisté à arbitrer entre l'ouverture fonctionnelle offerte à la direction et le cloisonnement de l'administration technique, à choisir des mécanismes de sécurité proportionnés aux données scolaires et à documenter chaque décision afin qu'elle reste maintenable. La part respective du générateur JHipster et des développements propres est explicitée au point 3.1.4 : le socle technique et le modèle de compte sont générés, tandis que le modèle métier, les règles de gestion, le cloisonnement des rôles, la sécurité ajoutée, l'archivage et l'évaluation constituent l'apport personnel.

**Prolongements.** Plusieurs évolutions prolongeraient ce travail : l'envoi généralisé de notifications par e-mail à partir de la messagerie déjà intégrée, un module de comptabilité et de budgets, une piste d'audit métier et une planification automatisée des sauvegardes avec copie hors site, une application mobile ou une progressive web app adaptée aux connexions limitées, ainsi qu'une gestion multi-établissements avec tableaux de bord analytiques. Ces prolongements permettraient d'étendre la portée de la plateforme sans remettre en cause les principes de cohérence, de simplicité et de sécurité qui structurent la solution actuelle.

{{PAGEBREAK}}

# Glossaire

**Tableau 25 — Glossaire**

| Terme | Définition |
|---|---|
| Adresse de récupération | Adresse e-mail saisie au changement de mot de passe et utilisée pour la réinitialisation |
| Année scolaire | Période d'octobre à juillet identifiant une année de scolarité |
| Annulation | Action qui marque un paiement comme annulé sans le supprimer, avec un motif et un historique |
| API REST | Interface de programmation exposant les ressources de l'application selon le style REST |
| Archivage | Retrait d'un élève des listes courantes sans effacement de ses données scolaires et financières |
| Authentification | Vérification de l'identité d'un utilisateur au moyen d'un identifiant et d'un mot de passe |
| Autorisation | Attribution des droits d'accès à une ressource selon le rôle de l'utilisateur |
| Blocage temporaire | Suspension automatique et limitée dans le temps des tentatives de connexion après plusieurs échecs |
| Bulletin | Document récapitulant les moyennes et le rang d'un élève |
| Changement obligatoire | Obligation de remplacer le mot de passe initial avant tout accès aux fonctions métier |
| Chiffrement | Transformation des données afin qu'elles restent illisibles sans la clé de déchiffrement |
| Coefficient | Poids d'une matière dans le calcul de la moyenne |
| EMIS | *Education Management Information System* : système d'information de gestion de l'éducation |
| Hachage | Transformation irréversible d'un mot de passe, utilisée pour le stocker sans le révéler |
| Inscription | Rattachement d'un élève à une classe pour une année scolaire |
| Jeton JWT | Jeton signé délivré après authentification, conservé dans `sessionStorage` et présenté à chaque requête |
| Journal d'audit | Table des actions sensibles (utilisateur, action, entité, date, détails, adresse IP) |
| Liquibase | Outil de gestion des migrations de base de données |
| Loi n° 2008-12 | Loi sénégalaise du 25 janvier 2008 relative à la protection des données à caractère personnel |
| Matricule | Identifiant unique d'un élève ou d'un enseignant |
| Migration | Application versionnée d'une évolution du schéma ou des données de la base |
| Mon espace | Tableau de bord personnel adapté au rôle de l'utilisateur |
| Notification | Message interne lié à un utilisateur et marquable comme lu |
| Parent | Responsable légal rattaché à un ou plusieurs élèves, identifié par son téléphone |
| Publication | Action qui rend un semestre consultable par les élèves et les parents |
| RBAC | Contrôle d'accès basé sur les rôles |
| Semestre | Période d'évaluation (1 ou 2) |
| SIGE | Système d'information de gestion scolaire |
| SMTP | Protocole standard d'envoi de messages électroniques |
| SPA | Application web d'une seule page, exécutée dans le navigateur |
| UML | Langage de modélisation unifié utilisé pour représenter le système |

# BIBLIOGRAPHIE

Les références sont classées par ordre alphabétique d'auteur. Les mentions entre crochets dans le corps du mémoire, de la forme [AuteurAnnée], renvoient aux notices suivantes ; les documentations techniques en ligne sont datées de l'année de consultation.

- [ABD14] ABDUL-HAMID, Husein. *What Matters Most for Education Management Information Systems: A Framework Paper*. SABER Working Paper Series. Washington, DC : Banque mondiale, 2014.
- [ANG26] ANGULAR TEAM. *Angular Documentation*. Disponible sur https://angular.dev (consulté en 2026).
- [BEC01] BECK, Kent et al. *Manifesto for Agile Software Development*. 2001. Disponible sur https://agilemanifesto.org.
- [DWO07] DWORKIN, Morris. *Recommendation for Block Cipher Modes of Operation: Galois/Counter Mode (GCM) and GMAC — NIST SP 800-38D*. Gaithersburg : National Institute of Standards and Technology, 2007.
- [FOR19] FORRESTER, Vivienne V. « School management information systems: Challenges to educational decision-making in the big data era ». *International Journal on Integrating Technology in Education (IJITE)*, vol. 8, n° 1, 2019, p. 1-11. DOI : 10.5121/ijite.2019.8101.
- [FOW03] FOWLER, Martin. *UML Distilled: A Brief Guide to the Standard Object Modeling Language*. 3e édition. Boston : Addison-Wesley, 2003.
- [IND26] INDEX EDUCATION. *PRONOTE — Logiciel de gestion de la vie scolaire*. Disponible sur https://www.index-education.com/fr/logiciel-gestion-vie-scolaire.php (consulté en 2026).
- [ISO11] ISO/IEC. *ISO/IEC 25010:2011 — Systems and software Quality Requirements and Evaluation (SQuaRE)*. Genève : Organisation internationale de normalisation, 2011.
- [JHI26] JHIPSTER. *JHipster Documentation*. Disponible sur https://www.jhipster.tech/documentation-archive/ (consulté en 2026).
- [KLE08] KLENSIN, John. *Simple Mail Transfer Protocol — RFC 5321*. IETF, 2008.
- [LIQ26] LIQUIBASE. *Liquibase Documentation*. Disponible sur https://docs.liquibase.com (consulté en 2026).
- [MEN25] MINISTÈRE DE L'ÉDUCATION NATIONALE DU SÉNÉGAL. *Plateforme Planète 3 : une innovation numérique pour une meilleure gestion de l'école*. Le Soleil, 4 octobre 2025. Disponible sur https://lesoleil.sn/actualites/education/plateforme-planete-3-une-innovation-numerique-pour-une-meilleure-gestion-de-lecole/ (consulté en 2026).
- [MEN26] MINISTÈRE DE L'ÉDUCATION NATIONALE DU SÉNÉGAL. *Système d'Information et de Management de l'Éducation Nationale (SIMEN)*. Disponible sur https://www.education.sn/pages/systeme-dinformation-et-de-management-de-leducation-nationale-simen (consulté en 2026).
- [NIS17] GRASSI, Paul A. et al. *Digital Identity Guidelines — NIST SP 800-63B*. Gaithersburg : National Institute of Standards and Technology, 2017.
- [OMG17] OBJECT MANAGEMENT GROUP. *Unified Modeling Language (UML), version 2.5.1*. OMG, 2017.
- [OPE26] OPENEDUCAT. *OpenEduCat — Education ERP*. Disponible sur https://www.openeducat.org/ (consulté en 2026).
- [OWA21] OWASP FOUNDATION. *OWASP Top 10 — The Ten Most Critical Web Application Security Risks*. 2021. Disponible sur https://owasp.org/Top10/.
- [OWA21b] OWASP FOUNDATION. *Application Security Verification Standard (ASVS)*. 2021. Disponible sur https://owasp.org/www-project-application-security-verification-standard/.
- [PGS26] POSTGRESQL GLOBAL DEVELOPMENT GROUP. *PostgreSQL Documentation*. Disponible sur https://www.postgresql.org/docs/ (consulté en 2026).
- [PRE20] PRESSMAN, Roger S. et MAXIM, Bruce R. *Software Engineering: A Practitioner's Approach*. 9e édition. New York : McGraw-Hill, 2020.
- [PRO99] PROVOS, Niels et MAZIÈRES, David. *A Future-Adaptable Password Scheme*. Berkeley : USENIX Association, 1999.
- [RFC15] JONES, Michael, BRADLEY, John et SAKIMURA, Nat. *JSON Web Token (JWT) — RFC 7519*. IETF, 2015.
- [SCH20] SCHWABER, Ken et SUTHERLAND, Jeff. *The Scrum Guide*. 2020. Disponible sur https://scrumguides.org.
- [SEN08] RÉPUBLIQUE DU SÉNÉGAL. *Loi n° 2008-12 du 25 janvier 2008 portant sur la protection des données à caractère personnel*. Journal officiel de la République du Sénégal, 2008. Disponible sur https://www.cdp.sn/legislation/textes-legislatifs (consulté en 2026).
- [SOM16] SOMMERVILLE, Ian. *Software Engineering*. 10e édition. Boston : Pearson, 2016.
- [SPR26] SPRING TEAM. *Spring Boot Reference Documentation*. Disponible sur https://docs.spring.io/spring-boot/ (consulté en 2026).
- [STA26] STARUML. *StarUML Documentation*. Disponible sur https://docs.staruml.io (consulté en 2026).
- [UNS20] UNESCO INSTITUTE FOR STATISTICS et GLOBAL PARTNERSHIP FOR EDUCATION. *Efficiency and Effectiveness in Choosing and Using an EMIS: Guidelines for Data Management and Functionality in Education Management Information Systems*. Montréal : UIS, 2020.

{{PAGEBREAK}}

# ANNEXES

## Annexe A — Principaux endpoints de l'API

**Tableau 26 — Endpoints principaux**

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/authenticate | Authentification et obtention du jeton |
| GET | /api/account | Compte courant |
| POST | /api/account/change-password | Changement de mot de passe (adresse de récupération obligatoire) |
| POST | /api/account/reset-password/init | Demande de réinitialisation par adresse de récupération |
| POST | /api/account/reset-password/finish | Finalisation de la réinitialisation avec la clé |
| GET/POST/PUT/DELETE | /api/eleves | Gestion des élèves |
| GET/POST/PUT/DELETE | /api/enseignants | Gestion des enseignants |
| GET/POST/PUT/DELETE | /api/classes | Gestion des classes |
| GET/POST/PUT/DELETE | /api/matieres | Gestion des matières |
| GET/POST/PUT/DELETE | /api/inscriptions | Gestion des inscriptions |
| GET/POST/PUT/DELETE | /api/notes | Gestion des notes |
| GET/POST/PUT/DELETE | /api/bulletins | Gestion des bulletins |
| GET/POST/PUT/DELETE | /api/absences | Gestion des absences |
| GET/POST/PUT/DELETE | /api/emploi-du-temps | Gestion de l'emploi du temps |
| GET/POST/PUT/DELETE | /api/paiements | Gestion des paiements (annulation conservée) |
| PUT | /api/paiements/{id}/annuler | Annulation motivée d'un paiement |
| GET | /api/audit-events | Journal d'audit paginé et filtrable |
| GET | /api/mon-espace | Données de l'espace personnel |
| GET/POST/PUT/DELETE | /api/parents | Gestion des parents et du compte associé |
| GET/PUT | /api/bulletin-publications | Consultation et publication d'un semestre |
| GET/PUT | /api/notifications | Notifications internes et marquage comme lues |
| POST | /api/mon-espace/notes | Saisie d'une note depuis l'espace |
| POST | /api/mon-espace/absences | Saisie d'une absence |
| GET | /api/admin/users | Gestion des comptes (administrateur et direction) |
| GET | /api/authorities | Liste des rôles disponibles (administrateur et direction) |

## Annexe B — Cas de tests détaillés

**Tableau 27 — Cas de tests détaillés**

| ID | Précondition | Action | Résultat attendu |
|---|---|---|---|
| TC01 | Compte actif | Saisir identifiant et mot de passe valides | 200, jeton JWT, redirection |
| TC02 | Compte actif | Saisir un mot de passe erroné | 401, message d'erreur, compteur +1 |
| TC03 | Compte avec 4 échecs | Saisir un mot de passe erroné | Compte bloqué 15 min, non désactivé |
| TC04 | Compte bloqué | Attendre l'expiration ou lever le blocage | Compte accessible, compteur à 0 |
| TC05 | Aucun élève | Créer un élève | 201, matricule et compte créés |
| TC06 | Élève et classe existants | Créer une inscription avec année | 201, inscription visible |
| TC07 | Professeur autorisé | Saisir une note de 15/20 | 201, note visible, moyennes recalculées |
| TC08 | Professeur autorisé | Saisir une note de 25/20 | 400, note refusée |
| TC09 | Professeur non autorisé | Saisir une note | 403, accès refusé |
| TC10 | Notes existantes | Consulter un bulletin | Moyennes et rang conformes |
| TC11 | Notes existantes | Modifier l'appréciation | Appréciation enregistrée |
| TC12 | Facture non payée | Enregistrer un paiement | 201, statut payé, total mis à jour |
| TC13 | Facture déjà payée | Enregistrer un paiement | 400, paiement refusé |
| TC14 | Classe avec inscriptions | Archiver la classe | Classe, inscriptions et emploi du temps archivés |
| TC15 | Élève avec notes et paiements | Archiver l'élève | Élève archivé, compte désactivé, notes et paiements conservés |
| TC16 | Compte direction | Accéder à un endpoint d'administration technique (/management/metrics) | 403, accès refusé |
| TC17 | Élève avec notes | Consulter Mon espace | Notes et absences filtrées |
| TC18 | Bulletin calculé | Imprimer le semestre 1 | Impression du S1 uniquement |
| TC19 | Parent absent | Créer un parent avec un téléphone à 8 chiffres | 400, validation refusée |
| TC20 | Parent inexistant | Créer un parent avec un téléphone à 9 chiffres | 201, compte ROLE_PARENT, login = téléphone |
| TC21 | Parent et élève existants | Lier l'élève au parent puis publier S1 | Le parent voit son enfant et reçoit une notification |
| TC22 | Parent avec compte | Archiver le parent | Élèves conservés et compte désactivé |
| TC23 | Compte direction | Créer un compte professeur | 201, login = matricule, mot de passe `Passer123`, changement obligatoire à la première connexion |
| TC24 | Compte professeur | Créer un compte | 403, accès refusé |
| TC25 | Compte direction | Attribuer `ROLE_ADMIN` à un compte | 403, rôle refusé |
| TC26 | Compte direction | Modifier ou supprimer le compte administrateur | 403, opération refusée |
| TC27 | Utilisateur authentifié | Changer de mot de passe sans adresse de récupération | 400, mot de passe inchangé |
| TC28 | Adresse de récupération enregistrée | Demander puis finaliser la réinitialisation | Lien reçu, nouveau mot de passe accepté, ancien refusé |
| TC29 | Paiement actif | Annuler le paiement avec un motif | Statut Annulé, trace conservée, facture redevenue payable |
| TC30 | Compte direction | Consulter `/api/audit-events` | 200, événements paginés et filtrables |
| TC31 | Compte professeur | Consulter `/api/audit-events` | 403, accès refusé |

## Annexe C — Guide d'installation

1. Installer Java 21, Node.js et PostgreSQL.
2. Cloner le dépôt du projet.
3. Configurer la base de données et les variables d'environnement, notamment `DOU_SCHOOL_ENCRYPTION_KEY`.
4. Configurer la messagerie SMTP (`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM`) ; en développement, un serveur SMTP local de test peut être utilisé sur le port 1025.
5. Construire le backend avec Maven et le frontend avec Angular CLI.
6. Démarrer l'application et vérifier les migrations Liquibase.
7. Créer le compte administrateur initial et les paramètres de l'établissement.
8. Former les utilisateurs et vérifier les accès par rôle.

## Annexe D — Captures d'écran de la plateforme

Les figures suivantes illustrent les principaux écrans de l'application en fonctionnement. Elles correspondent à des captures réalisées sur l'environnement de développement, avec des données de démonstration.

![Figure 20 — Écran de connexion](images/ecran-connexion.png)

![Figure 21 — Accès rapide aux modules de gestion](images/ecran-accueil.png)

![Figure 22 — Gestion des comptes utilisateurs](images/ecran-comptes.png)

![Figure 23 — Liste des élèves](images/ecran-eleves.png)

![Figure 24 — Gestion de l'emploi du temps par classe](images/ecran-emploi-du-temps.png)

![Figure 25 — Changement de mot de passe et adresse de récupération](images/ecran-mot-de-passe.png)

---

*Fin du mémoire.*