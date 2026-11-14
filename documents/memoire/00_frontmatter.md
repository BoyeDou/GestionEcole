::: center
**RÉPUBLIQUE DU SÉNÉGAL**
*Un Peuple — Un But — Une Foi*

**MINISTÈRE DE L'ENSEIGNEMENT SUPÉRIEUR, DE LA RECHERCHE ET DE L'INNOVATION**

**[Nom de l'université / école]**

**[UFR / Faculté / Département]**

**MASTER EN INGÉNIERIE LOGICIELLE**

&nbsp;

&nbsp;

**MÉMOIRE DE FIN D'ÉTUDES**

&nbsp;

# Conception et mise en œuvre d'une plateforme numérique intégrée de gestion d'établissement scolaire : cas de Dou School

&nbsp;

&nbsp;

**Présenté par :** [Nom et Prénom de l'étudiant]

**Sous la direction de :** [Nom et titre du directeur de mémoire]

**Année académique :** 2025-2026
:::

{{PAGEBREAK}}

# Dédicace

*À ma famille, pour son soutien constant et ses encouragements tout au long de mes études.*

*À mes enseignants, pour la qualité de leur encadrement.*

*À tous ceux qui œuvrent pour la modernisation de la gestion scolaire au Sénégal.*

{{PAGEBREAK}}

# Remerciements

La réalisation de ce mémoire a été rendue possible grâce au concours de plusieurs personnes et institutions, que je souhaite remercier sincèrement.

Je remercie mon directeur de mémoire pour sa disponibilité, ses conseils méthodologiques et ses remarques pertinentes qui ont guidé la rédaction de ce travail.

Je remercie l'ensemble du corps professoral du Master en ingénierie logicielle pour la formation reçue, ainsi que les membres du jury qui ont accepté d'évaluer ce travail.

Je remercie également les responsables de l'établissement scolaire partenaire pour leur accueil, leurs retours et la confiance accordée lors de l'expérimentation de la plateforme.

Enfin, je remercie ma famille et mes proches pour leur patience et leur soutien indéfectible.

{{PAGEBREAK}}

# Résumé

Ce mémoire présente la conception et la mise en œuvre de **Dou School**, une plateforme web intégrée de gestion d'établissement scolaire. Le travail répond à un besoin de centralisation des données administratives, pédagogiques et financières, souvent dispersées dans des registres et des outils non connectés.

La solution repose sur une architecture monolithique associant une application monopage Angular à une API REST Spring Boot, avec une base de données relationnelle PostgreSQL en production et H2 en développement. Elle couvre la gestion des comptes et des rôles, des élèves et des enseignants, des classes et des matières, des inscriptions avec année scolaire, des notes et bulletins, des absences, de l'emploi du temps et des paiements. Des mécanismes de sécurité ont été intégrés : authentification JWT, hachage BCrypt des mots de passe, chiffrement AES-256-GCM des données sensibles, contrôle d'accès RBAC et protection contre les tentatives de connexion abusives.

La plateforme a été validée par des tests unitaires et d'intégration backend, des tests de composants frontend et des scénarios fonctionnels. Les résultats montrent une couverture satisfaisante des besoins prioritaires et une amélioration de la traçabilité et de la sécurité des données scolaires. Les perspectives portent sur la messagerie interne, la comptabilité, l'audit métier et les sauvegardes automatisées.

**Mots-clés :** gestion scolaire, ingénierie logicielle, architecture monolithique, Angular, Spring Boot, sécurité, JWT, chiffrement, UML.

{{PAGEBREAK}}

# Abstract

This thesis presents the design and implementation of **Dou School**, an integrated web platform for school management. It addresses the need to centralize administrative, academic and financial data that are often scattered across disconnected registers and tools.

The solution relies on a monolithic architecture combining an Angular single-page application with a Spring Boot REST API, a PostgreSQL production database and H2 in development. It covers account and role management, students and teachers, classes and subjects, enrollments with school year, grades and report cards, absences, timetables and payments. Security mechanisms include JWT authentication, BCrypt password hashing, AES-256-GCM encryption of sensitive fields, role-based access control and protection against brute-force attacks.

The platform was validated through backend unit and integration tests, frontend component tests and functional scenarios. Results show good coverage of priority requirements and improved traceability and security of school data. Future work includes internal messaging, accounting, business audit and automated backups.

**Keywords:** school management, software engineering, monolithic architecture, Angular, Spring Boot, security, JWT, encryption, UML.

{{PAGEBREAK}}

# Liste des abréviations

| Abréviation | Signification |
|---|---|
| API | Application Programming Interface |
| AES | Advanced Encryption Standard |
| BCrypt | Algorithme de hachage de mots de passe |
| CRUD | Create, Read, Update, Delete |
| GCM | Galois/Counter Mode |
| HTTP | HyperText Transfer Protocol |
| JPA | Java Persistence API |
| JSON | JavaScript Object Notation |
| JWT | JSON Web Token |
| RBAC | Role-Based Access Control |
| REST | Representational State Transfer |
| SPA | Single Page Application |
| UML | Unified Modeling Language |
| XSS | Cross-Site Scripting |
| SQL | Structured Query Language |

{{PAGEBREAK}}

# Sommaire

{{SOMMAIRE}}

{{PAGEBREAK}}

# Liste des figures

{{LISTE_FIGURES}}

{{PAGEBREAK}}

# Liste des tableaux

{{LISTE_TABLEAUX}}

{{PAGEBREAK}}
