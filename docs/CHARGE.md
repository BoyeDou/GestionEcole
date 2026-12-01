# Tests de charge

Ce document décrit le scénario de charge de Dou School, les résultats obtenus et
l'optimisation qui en découle. Il sert de référence pour le mémoire et pour
l'exploitant qui souhaite rejouer la mesure.

## 1. Objectif

Mesurer le comportement de la plateforme sous une charge simultanée réaliste :

- lectures authentifiées (annonces, paiements, élèves, messagerie) ;
- vérifications publiques de reçus par QR code, qui écrivent un événement
  d'audit à chaque appel.

## 2. Environnement de mesure

| Élément     | Valeur                                                     |
| ----------- | ---------------------------------------------------------- |
| Machine     | poste de développement Windows, 1 instance                 |
| Application | Spring Boot 4, Java 21, profil `dev`                       |
| Base        | H2 fichier (`target/h2db/db/GestionEcole`)                 |
| Outil       | k6 v2.4.0                                                  |
| Charge      | 20 VUs lectures + 20 VUs vérification QR (40 VUs au total) |
| Durée       | 45 s (montée 5 → 20 VUs, plateau 20 s, descente 5 s)       |

Pour mesurer le code et non la journalisation, le test est exécuté avec
`LOGGING_LEVEL_ORG_HIBERNATE_SQL=WARN` et
`LOGGING_LEVEL_ORG_HIBERNATE_ORM_JDBC_BIND=WARN`.

La limitation de débit des vérifications QR est relevée pour la mesure
(`RATE_LIMIT_VERIFICATION_PER_MINUTE=100000`) : la valeur de production
(30 par minute et par IP) protège le service et ne représente pas sa capacité.

## 3. Scénario

| Scénario          | Exécuteur    | Charge           | Requêtes                                                                                                          |
| ----------------- | ------------ | ---------------- | ----------------------------------------------------------------------------------------------------------------- |
| `lectures`        | ramping-vus  | 5 → 20 VUs, 35 s | `GET /api/annonces`, `/api/paiements`, `/api/eleves`, `/api/messages/conversations`, `/api/messages/unread-count` |
| `verification_qr` | constant-vus | 20 VUs, 35 s     | `GET /api/public/verification/<jeton>` avec un jeton `RECU` valide                                                |

Seuils vérifiés : moins de 1 % d'échecs et p95 inférieur à 800 ms.

## 4. Résultats

| Indicateur                 | Valeur                  |
| -------------------------- | ----------------------- |
| Requêtes HTTP              | **7 347**               |
| Débit moyen                | **178,1 req/s**         |
| Taux d'erreur              | **0 %**                 |
| Latence médiane            | 23 ms                   |
| Latence p90                | 101 ms                  |
| Latence p95                | **196 ms**              |
| Latence p99                | 605 ms                  |
| Latence maximale           | 1 373 ms                |
| Vérifications QR p95       | 88 ms                   |
| Lectures authentifiées p95 | 679 ms                  |
| Contrôles fonctionnels     | 13 627 / 13 627 réussis |

Les seuils sont respectés. La vérification QR, qui pourtant écrit dans le
journal d'audit, reste sous 100 ms au p95. Les lectures authentifiées sont plus
lentes car elles parcourent davantage de données (listes paginées, sérialisation
des relations).

## 5. Goulot identifié et correction

La première exécution donnait seulement **2,7 req/s**, **14 % d'échecs** et des
requêtes bloquées à **30 s**. La cause était une imbrication de transactions :

1. `PublicVerificationResource` était annoté `@Transactional(readOnly = true)` ;
2. chaque vérification appelle `AuditService.recordAs`, annoté
   `@Transactional(propagation = REQUIRES_NEW)` ;
3. la requête immobilisait donc une connexion tout en demandant une seconde
   connexion pour l'audit ;
4. avec 20 requêtes simultanées et un pool Hikari de 10 connexions, toutes les
   connexions étaient retenues et les autres requêtes expiraient au bout de
   30 s (délai par défaut de Hikari).

La correction consiste à retirer la transaction englobante de la ressource de
vérification : les repositories ouvrent leurs propres transactions courtes,
puis l'audit ouvre la sienne sans immobiliser de connexion. Le résultat passe de
2,7 à 178 req/s, avec 0 % d'erreur.

### 5.1. Audit asynchrone

Le même schéma existait sur les écritures métier : une ressource transactionnelle
appelait `AuditService` en `REQUIRES_NEW`, ce qui immobilisait une connexion
pendant que l'audit en demandait une seconde. Le service d'audit a été
généralisé :

- hors transaction, l'événement est écrit immédiatement (chemin public et tests) ;
- dans une transaction, l'événement est mis dans une file bornée et écrit par un
  thread dédié dans sa propre transaction ;
- l'arrêt de l'application vide la file, et `AuditService.flush()` permet aux
  tests d'attendre la persistance.

Le test d'intégration `AuditServiceIT` limite volontairement le pool à deux
connexions et lance dix transactions concurrentes qui écrivent chacune un
événement. L'ancienne implémentation se bloquait ; la nouvelle termine et
retrouve les dix événements.

## 6. Écritures auditées

Le scénario `tools/loadtest/audit.js` crée vingt annonces, puis vingt
utilisateurs virtuels mettent à jour chacun la leur pendant vingt secondes. Les
annonces sont archivées à la fin. Ce scénario mesure le chemin complet :
transaction métier, validation, écriture et audit asynchrone.

| Indicateur                | Valeur                        |
| ------------------------- | ----------------------------- |
| Requêtes HTTP             | **2 966**                     |
| Mises à jour auditées     | 2 925                         |
| Débit                     | **132,3 req/s**               |
| Taux d'erreur             | **0 %**                       |
| Latence médiane           | 12 ms                         |
| Latence p95               | **76 ms**                     |
| Latence p99               | 305 ms                        |
| Événements d'audit écrits | 2 925 `UPDATE` + 20 `ARCHIVE` |

Aucun message « File d'audit pleine » n'a été journalisé et le journal contient
exactement les 2 925 mises à jour et les 20 archivages : la file a absorbé le
pic sans perte et sans bloquer les transactions métier.

## 7. Rejouer la mesure

Prérequis : application démarrée et k6 installé dans `tools/k6`.

```powershell
# Relever la limite QR et couper les logs SQL pour la mesure
$env:RATE_LIMIT_VERIFICATION_PER_MINUTE = "100000"
$env:LOGGING_LEVEL_ORG_HIBERNATE_SQL = "WARN"
$env:LOGGING_LEVEL_ORG_HIBERNATE_ORM_JDBC_BIND = "WARN"

powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -Script audit.js
```

Les résumés détaillés sont écrits dans `target/loadtest/summary.json` et
`target/loadtest/audit-summary.json`.

## 8. Limites

- Mesure sur une seule instance et une base H2 fichier ; PostgreSQL en
  production aura un comportement différent (connexions réseau, réglages du
  serveur).
- Le réseau local ne représente pas la latence d'Internet.
- La messagerie temps réel (SSE) n'est pas incluse : elle nécessite des
  connexions longues et un scénario dédié.
- Les données sont celles du jeu de démonstration ; un volume plus élevé
  modifiera les temps de réponse des listes.
- La limitation de débit est désactivée pour la mesure ; elle reste active en
  production.

## 9. Recommandations

- Exécuter la campagne sur l'environnement de recette avec PostgreSQL avant
  mise en production.
- Ajouter un scénario SSE (connexions maintenues, envoi de messages) et un
  scénario de génération de PDF.
- Surveiller le pool de connexions et le temps de réponse p95 via
  `/management/prometheus`.
- Pour un déploiement multi-instances, déplacer la limitation de débit vers
  Redis ou le reverse proxy.
