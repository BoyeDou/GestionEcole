# PARTIE III — DÉVELOPPEMENT ET MISE EN ŒUVRE

Cette partie décrit l'environnement technique, la réalisation des modules, la mise en œuvre de la sécurité, les tests et le déploiement de la plateforme.

# CHAPITRE 11 — ENVIRONNEMENT ET TECHNOLOGIES

## 11.1. Stack technologique

Le tableau 17 récapitule les technologies utilisées.

**Tableau 17 — Technologies du projet**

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
| Build | Maven, npm/Angular CLI | Compilation et packaging |
| Tests | JUnit 5, MockMvc, Vitest | Backend et frontend |
| Versioning | Git, GitHub | Traçabilité |
| Générateur | JHipster 9 | Structure initiale du projet |

## 11.2. Outils de développement

Le développement a utilisé un IDE Java/TypeScript, un terminal, un navigateur web, Git et GitHub, ainsi que les outils de build Maven et npm. Les diagrammes ont été réalisés avec un outil UML. Les tests ont été exécutés en local et intégrés au cycle de build.

## 11.3. Organisation du code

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

# CHAPITRE 12 — RÉALISATION DES MODULES

## 12.1. Module comptes et rôles

Le module s'appuie sur les entités `User`, `Authority` et sur la table d'association des rôles. Il permet à l'administrateur de créer, modifier, désactiver et réactiver les comptes. Les rôles disponibles sont `ROLE_ADMIN`, `ROLE_DIRECTION`, `ROLE_PROFESSEUR`, `ROLE_ELEVE` et `ROLE_PARENT`, complétés par `ROLE_USER`.

La création d'un élève ou d'un enseignant déclenche la génération d'un compte. Le mot de passe initial est haché avant enregistrement. L'utilisateur peut ensuite modifier son mot de passe depuis son espace.

## 12.2. Module élèves et enseignants

Le module élèves gère les informations d'état civil, le matricule, l'adresse et les identifiants de connexion. Le module enseignants gère le matricule, la spécialité, le CIN et les affectations.

La génération du matricule suit la règle définie : lettre `E` ou `P`, initiales, date `jjmmaa`. Un contrôle d'unicité est assuré par la base et par le service de génération.

## 12.3. Module classes et matières

Les classes et les matières constituent les référentiels pédagogiques. L'affectation d'une matière à une classe est représentée par `ClasseMatiere`, qui porte l'enseignant responsable. Le coefficient est porté par la matière et contrôlé entre 1 et 6.

L'interface de gestion des classes permet d'ajouter ou de retirer des matières, de choisir l'enseignant et de visualiser l'effectif.

## 12.4. Module inscriptions

L'inscription associe un élève, une classe, une date et une année scolaire. L'année scolaire est obligatoire, préremplie avec l'année en cours et affichée dans la liste et le détail. Un contrôle empêche les inscriptions incohérentes.

La suppression d'une classe entraîne la suppression des inscriptions liées, après un avertissement explicite. La suppression d'un élève entraîne la suppression de ses inscriptions et de ses données scolaires.

## 12.5. Module notes

La saisie des notes est accessible aux professeurs, à l'administrateur et à la direction. Le professeur sélectionne une classe, sa matière de spécialité, le semestre, le type (Devoir ou Composition) et la date. Le système vérifie la plage 0–20 et l'autorisation d'accès.

L'administrateur et la direction disposent d'une vue par classe et par matière, avec des statistiques et des actions de correction ou de suppression.

## 12.6. Module bulletins

Le calcul des bulletins applique les règles suivantes :

- moyenne des devoirs : somme des devoirs divisée par leur nombre ;
- moyenne de la matière : moyenne entre la moyenne des devoirs et la composition ;
- moyenne semestrielle : somme des moyennes de matières pondérées par les coefficients, divisée par la somme des coefficients.

Le bulletin affiche les moyennes, le rang dans la classe, le nombre d'absences et l'appréciation. L'administrateur et la direction peuvent modifier l'appréciation et imprimer le bulletin par semestre.

La publication est gérée par semestre depuis l'écran d'administration des bulletins. Un bouton permet de publier ou de dépublier le semestre 1 ou le semestre 2. Les élèves et les parents ne reçoivent que les semestres publiés ; dans le cas contraire, l'interface affiche « Bulletin pas encore disponible ». Les professeurs n'ont pas accès aux bulletins.

## 12.7. Module absences

Les absences sont saisies par les professeurs pour les élèves de leurs classes et par l'administrateur ou la direction. Chaque absence comporte une date, un motif et un nombre d'heures. Les absences sont consultables dans l'espace de l'élève, dans celui du parent et dans le suivi de l'administrateur.

## 12.8. Module emploi du temps

L'emploi du temps est présenté sous forme de grille : jours de la semaine en colonnes et créneaux horaires en lignes. Les créneaux sont déduits des cours enregistrés, triés et affichés de manière lisible. L'administrateur et la direction gèrent les cours ; les professeurs et les élèves consultent les cours qui les concernent.

## 12.9. Module paiements

La recherche s'effectue par matricule. Le système affiche les dix factures : inscription et neuf mensualités d'octobre à juin. Le montant et le libellé sont recalculés côté serveur à partir du code de facture, ce qui évite les incohérences. Le paiement est enregistré avec la date et le mode choisis. Un contrôle empêche le double paiement.

## 12.10. Module Mon espace

Mon espace adapte l'affichage au rôle :

- **administrateur et direction** : statistiques, actions rapides, suivi par élève avec paiements, bulletin, notes et absences ;
- **professeur** : classes, élèves, saisie des notes, absences et emploi du temps ;
- **élève** : informations personnelles, notes, bulletins publiés, emploi du temps ;
- **parent** : enfants, notes, bulletins publiés, paiements.

## 12.11. Module notifications

Lorsqu'un semestre est publié, le service de publication crée une notification pour chaque élève et chaque parent disposant d'un compte. Les notifications sont stockées dans la table `notification`, associées au login du destinataire. L'API `/api/notifications` permet de lister les notifications, de compter les non-lues et de les marquer comme lues. Mon espace affiche les notifications avec un indicateur visuel et un bouton de lecture.

## 12.12. Module parents

L'écran Parents, réservé à l'administrateur et à la direction, permet de lister, créer, modifier et supprimer les parents. Le numéro de téléphone est validé sur exactement neuf chiffres et fait office de login. À la création, un compte `ROLE_PARENT` est généré avec le mot de passe `Passer123` ; un changement de numéro renomme le compte et met à jour les élèves rattachés. La suppression détache les enfants et supprime le compte. Le formulaire élève comporte une liste déroulante de parents, et l'espace du parent s'appuie sur la relation `Eleve.parent` (avec repli sur `parent_login`) pour afficher les informations, notes, bulletins publiés et paiements de ses enfants.

## 12.13. Synthèse des modules

Le tableau 18 récapitule les modules et leurs fonctions.

**Tableau 18 — Modules et fonctions**

| Module | Fonctions principales | Écrans associés |
|---|---|---|
| Comptes et rôles | Création, modification, désactivation, réactivation, rôles | Utilisateurs, administration |
| Élèves | CRUD, matricule, compte, inscription, rattachement à un parent | Liste, détail, édition |
| Parents | CRUD, validation du téléphone, compte, liaison aux élèves | Liste, édition |
| Enseignants | CRUD, matricule, spécialité, compte | Liste, détail, édition |
| Classes | CRUD, matières, enseignants, effectif | Liste, détail, édition |
| Matières | CRUD, coefficients | Liste, détail, édition |
| Inscriptions | CRUD, année scolaire, classe, élève | Liste, détail, édition |
| Notes | Saisie, consultation, correction, suppression | Liste, édition |
| Bulletins | Calcul, appréciation, impression | Liste, bulletin |
| Notifications | Création à la publication, lecture, compteur | Mon espace |
| Absences | Saisie, consultation, suppression | Mon espace, liste |
| Emploi du temps | CRUD, grille | Gestion, consultation |
| Paiements | Factures, paiements, statuts | Liste, paiement |
| Mon espace | Tableau de bord par rôle | Espaces |

# CHAPITRE 13 — SÉCURITÉ IMPLÉMENTÉE

## 13.1. Hachage des mots de passe

Les mots de passe sont hachés avec BCrypt avant stockage. Le champ correspondant est en écriture seule : il n'est jamais renvoyé par l'API. Lors d'une modification, un champ vide conserve l'ancien hachage.

## 13.2. Authentification JWT

Après authentification, l'API délivre un jeton JWT signé. Le frontend l'ajoute aux requêtes via un intercepteur. Les endpoints sont protégés par Spring Security et les autorisations sont vérifiées par rôle.

## 13.3. Chiffrement des données sensibles

Un convertisseur JPA applique AES-256-GCM aux champs sensibles. Les valeurs stockées sont préfixées par `ENC:`. La clé est lue dans la variable d'environnement `DOU_SCHOOL_ENCRYPTION_KEY`. Une procédure de migration chiffre les données existantes et hache les anciens mots de passe en clair.

## 13.4. Protection contre les tentatives de connexion

Le service de gestion des tentatives compte les échecs, désactive le compte au cinquième échec, bloque temporairement l'appareil et permet à l'administrateur de réactiver le compte. Les messages d'avertissement sont affichés à l'utilisateur.

## 13.5. Contrôle des accès aux endpoints

Les endpoints d'administration sont réservés à l'administrateur. Les endpoints métier sont accessibles à l'administrateur et à la direction. Les endpoints de l'espace personnel sont filtrés par rôle et par propriétaire des données. Les professeurs sont limités à leurs classes et à leur spécialité.

## 13.6. Bonnes pratiques complémentaires

- validation des entrées avec Bean Validation ;
- requêtes paramétrées via JPA ;
- échappement des contenus dans Angular ;
- en-têtes de sécurité HTTP ;
- séparation des responsabilités entre contrôleurs, services et repositories ;
- configuration de la clé de chiffrement hors du code source.

# CHAPITRE 14 — TESTS ET VALIDATION

## 14.1. Stratégie de tests

La stratégie de tests est présentée dans le tableau 19.

**Tableau 19 — Stratégie de tests**

| Niveau | Outils | Objet | Exemples |
|---|---|---|---|
| Unitaire | JUnit 5 | Règles métier isolées | Calculs de moyennes, utilitaires |
| Intégration | MockMvc, Spring Boot Test | Contrôleurs, repositories, sécurité | CRUD, authentification, suppressions |
| Composants | Vitest | Composants et services Angular | Formulaires, listes, espaces |
| Fonctionnel | Navigateur | Scénarios de bout en bout | Inscription, notes, paiement |
| Sécurité | Tests dédiés | Hachage, chiffrement, accès | Compte désactivé, champs chiffrés |

## 14.2. Tests backend

Les tests backend couvrent les entités principales (élèves, enseignants, classes, matières, inscriptions, notes, bulletins, absences, paiements, utilisateurs). Ils vérifient les opérations CRUD, les contraintes de validation, les règles de calcul et les mécanismes de suppression.

Les tests de sécurité vérifient notamment :

- le hachage des mots de passe ;
- l'absence du mot de passe dans les réponses ;
- le chiffrement et le déchiffrement des champs sensibles ;
- la désactivation après cinq échecs et la réactivation ;
- le blocage des suppressions non autorisées ou des accès interdits.

## 14.3. Tests frontend

Les tests frontend vérifient les composants de liste, de détail et d'édition, les formulaires, les messages d'erreur et les espaces personnels. Ils contrôlent également les gardes de routes et les services HTTP.

## 14.4. Cas de tests fonctionnels

Le tableau 20 présente un extrait des cas de tests fonctionnels.

**Tableau 20 — Cas de tests fonctionnels**

| ID | Scénario | Résultat attendu | Statut |
|---|---|---|---|
| T01 | Connexion avec un compte valide | Jeton JWT et redirection | Conforme |
| T02 | Connexion avec un mot de passe erroné | Message d'erreur et compteur incrémenté | Conforme |
| T03 | Cinquième échec consécutif | Compte désactivé et blocage temporaire | Conforme |
| T04 | Réactivation par l'administrateur | Compte actif, compteur remis à zéro | Conforme |
| T05 | Création d'un élève | Matricule généré et compte créé | Conforme |
| T06 | Inscription avec année scolaire | Inscription enregistrée et affichée | Conforme |
| T07 | Saisie d'une note valide | Note enregistrée, moyennes recalculées | Conforme |
| T08 | Saisie d'une note supérieure à 20 | Message d'erreur, note refusée | Conforme |
| T09 | Saisie par un professeur non autorisé | Accès refusé | Conforme |
| T10 | Calcul de la moyenne d'une matière | Résultat conforme à la formule | Conforme |
| T11 | Calcul de la moyenne semestrielle | Résultat pondéré par les coefficients | Conforme |
| T12 | Paiement d'une facture | Statut mis à jour, total recalculé | Conforme |
| T13 | Double paiement d'une facture | Paiement refusé | Conforme |
| T14 | Suppression d'une classe utilisée | Avertissement puis cascade | Conforme |
| T15 | Suppression d'un élève utilisé | Avertissement puis cascade | Conforme |
| T16 | Accès à un endpoint d'administration par la direction | Accès refusé | Conforme |
| T17 | Affichage des notes et absences dans Mon espace | Données filtrées par élève | Conforme |
| T18 | Impression d'un bulletin par semestre | Bulletin du semestre sélectionné | Conforme |

## 14.5. Résultats des tests

Les tests exécutés ont permis de valider les fonctionnalités prioritaires. Les anomalies détectées concernaient principalement l'intégrité référentielle lors des suppressions, la migration des données et l'affichage des données filtrées. Elles ont été corrigées par la mise en place de contrôles, de cascades encadrées et de tests dédiés.

## 14.6. Limites des tests

Les tests automatisés ne couvrent pas encore l'ensemble des combinaisons de rôles et de données. Les tests de charge et les tests d'intrusion approfondis restent à planifier. La validation auprès d'un panel élargi d'utilisateurs constitue également une étape complémentaire.

# CHAPITRE 15 — DÉPLOIEMENT ET EXPLOITATION

## 15.1. Environnements

Les environnements sont présentés dans le tableau 21.

**Tableau 21 — Environnements de déploiement**

| Environnement | Base de données | Usage | Particularités |
|---|---|---|---|
| Développement | H2 (fichier local) | Développement et tests locaux | Démarrage rapide, console H2 |
| Test | H2 mémoire | Tests automatisés | Isolation des données |
| Production | PostgreSQL | Exploitation | Sauvegardes, supervision, HTTPS |

## 15.2. Construction et packaging

Le backend est compilé avec Maven. Le frontend est construit avec Angular CLI. Les artefacts sont assemblés de manière à servir l'application web et l'API depuis le même déploiement, conformément à l'architecture monolithique retenue.

## 15.3. Migrations

Liquibase applique les migrations au démarrage. Les changelogs versionnent la création des tables, les contraintes, les index, les données de référence et les évolutions de schéma. Cette approche garantit la reproductibilité et facilite les mises à jour.

## 15.4. Configuration

Les paramètres sensibles sont externalisés : URL de la base, identifiants, clé de chiffrement, profil Spring. La clé `DOU_SCHOOL_ENCRYPTION_KEY` doit être conservée de manière stable et sauvegardée séparément de la base.

## 15.5. Sauvegarde et supervision

Une politique de sauvegarde régulière de la base PostgreSQL est recommandée, avec des tests de restauration. La supervision doit surveiller la disponibilité de l'application, les erreurs applicatives et l'espace disque. Les journaux techniques facilitent le diagnostic.

## 15.6. Formation et documentation

La mise en service suppose une formation des utilisateurs par rôle : administrateur, direction, professeurs, élèves et parents. Un guide utilisateur présente les écrans principaux, les règles de gestion et les bonnes pratiques de sécurité.

{{PAGEBREAK}}
