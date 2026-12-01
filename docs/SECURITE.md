# Sécurité des dépendances et scans

Ce document décrit les contrôles de sécurité automatisés ajoutés à la
plateforme, les résultats obtenus et les limites assumées.

## 1. Audit des dépendances npm

### Situation initiale

`npm audit` signalait **101 vulnérabilités** :

| Gravité  | Nombre |
| -------- | ------ |
| Critique | 9      |
| Haute    | 46     |
| Modérée  | 44     |
| Basse    | 2      |

En ne considérant que les dépendances de production (`--omit=dev`), il restait
**11 vulnérabilités**, dont **5 hautes** dans Angular et `browserslist`.

### Corrections appliquées

- Angular (runtime, CLI, build, compiler-cli) : `21.2.2` → `21.2.26` / `21.2.31` ;
- Vitest et `@vitest/coverage-v8` : `4.0.18` → `4.1.12` ;
- `concurrently` : `9.2.1` → `9.2.5` ;
- `browserslist` : → `4.29.6` ;
- `prettier-plugin-java` : → `2.12.0` ;
- `generator-jhipster` : `9.0.0` → `9.4.0`.

Une installation propre (`npm ci` après nettoyage du cache) a été nécessaire
pour supprimer un paquet corrompu et aligner l'arbre de dépendances.

### Résultat

| Périmètre                 | Avant             | Après            |
| ------------------------- | ----------------- | ---------------- |
| Production (`--omit=dev`) | 11 (5 hautes)     | **0**            |
| Toutes dépendances        | 101 (9 critiques) | 36 (2 critiques) |

Les vulnérabilités restantes concernent **uniquement des outils de
développement**, principalement `generator-jhipster` et sa dépendance
`simple-git` (utilisée pour générer du code, jamais exposée par l'application).
`npm audit --omit=dev --audit-level=high` est exécuté dans la CI et constitue
le contrôle bloquant.

## 2. Trivy (dépendances backend)

Un job `securite-dependances` analyse le projet avec Trivy, en ignorant les
dépendances npm (couvertes par `npm audit`) et les répertoires de build. Le
rapport est publié comme artefact.

```bash
docker run --rm -v "$PWD:/src" aquasec/trivy:0.58.1 fs \
  --scanners vuln --severity HIGH,CRITICAL --ignore-unfixed \
  --skip-dirs /src/node_modules --skip-dirs /src/target --skip-dirs /src/.git \
  --skip-files /src/package-lock.json --skip-files /src/package.json \
  --format table /src
```

Le job est en mode **rapport** (`continue-on-error`) pendant la phase de triage :
il ne bloque pas encore la CI, mais le rapport est conservé. Il pourra devenir
bloquant une fois les éventuelles alertes backend traitées.

## 3. ZAP baseline (application web)

Le job E2E lance un scan **OWASP ZAP baseline** contre l'application démarrée,
après les tests Playwright. Le rapport HTML/JSON est publié comme artefact.

```bash
docker run --rm --network host \
  -v "$PWD/target/zap:/zap/wrk" \
  ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py -t http://127.0.0.1:8080 \
  -r zap-report.html -J zap-report.json -I
```

Le scan couvre les pages publiques et les en-têtes de sécurité. Il est en mode
rapport pendant la phase de triage. Un scan authentifié (AJAX/authenticated)
reste à planifier pour couvrir les espaces connectés.

## 4. Mises à jour automatisées

`.github/dependabot.yml` active des mises à jour hebdomadaires :

- npm (Angular et outils de test regroupés) ;
- Maven.

Les pull requests générées repassent la CI complète (backend, frontend, E2E),
ce qui limite le risque de régression.

## 5. Limites

- ZAP et Trivy n'ont pas pu être exécutés localement sur le poste Windows :
  téléchargement d'image instable pour ZAP et segfault de Trivy dans Docker
  Desktop. Les jobs correspondants sont exécutés sur les runners Linux de la CI.
- Le scan ZAP est non authentifié et ne couvre pas les parcours métier.
- Les vulnérabilités restantes en développement (`generator-jhipster`,
  `simple-git`) ne concernent pas l'application déployée.
- Un audit d'intrusion complet et un test de charge sur PostgreSQL restent
  recommandés avant une mise en production réelle.
