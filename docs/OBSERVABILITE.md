# Observabilité et alertes

Ce document décrit la supervision de Dou School : métriques Prometheus,
tableau de bord Grafana et règles d'alerte.

## 1. Architecture

```text
Application Spring Boot (prod)
  └── /management/prometheus  (métriques Micrometer)
        ▲ scrape interne
Prometheus (profil monitoring)
        ▲ datasource
Grafana (profil monitoring, tableau de bord provisionné)
```

Le reverse proxy Caddy **bloque** `/management/prometheus` côté public : les
métriques ne sont accessibles que sur le réseau interne, pour Prometheus.
Le port applicatif 8080 reste lié à `127.0.0.1`.

## 2. Activation

Dans `.env` :

```dotenv
MANAGEMENT_PROMETHEUS_METRICS_EXPORT_ENABLED=true
PROMETHEUS_PORT=9090
GRAFANA_PORT=3000
GRAFANA_PASSWORD=<mot de passe fort>
```

Puis :

```powershell
docker compose up -d app caddy
docker compose --profile monitoring up -d
```

Accès :

| Service                          | URL                                                  |
| -------------------------------- | ---------------------------------------------------- |
| Prometheus                       | `http://127.0.0.1:9090`                              |
| Grafana                          | `http://127.0.0.1:3000` (admin / `GRAFANA_PASSWORD`) |
| Métriques applicatives (interne) | `http://app:8080/management/prometheus`              |

## 3. Métriques disponibles

- `http_server_requests_seconds_*` : débit, latence, codes HTTP ;
- `hikaricp_connections_active` / `hikaricp_connections_max` : pool JDBC ;
- `jvm_memory_used_bytes` / `jvm_memory_max_bytes` : mémoire JVM ;
- `douschool_audit_queue_size` : événements d'audit en attente ;
- `up{job="douschool"}` : disponibilité du scrape.

## 4. Alertes

Cinq règles sont chargées par Prometheus (`tools/monitoring/alerts.yml`) :

| Alerte                | Condition                        | Durée  | Gravité       |
| --------------------- | -------------------------------- | ------ | ------------- |
| `ApplicationDown`     | `up == 0`                        | 1 min  | critique      |
| `High5xxRate`         | plus de 5 % de 5xx               | 5 min  | critique      |
| `HighP95Latency`      | p95 > 1 s                        | 10 min | avertissement |
| `HikariPoolSaturated` | plus de 90 % du pool actif       | 5 min  | avertissement |
| `AuditQueueBacklog`   | plus de 1 000 événements en file | 5 min  | avertissement |

Les alertes sont visibles dans Prometheus (`/alerts`) et Grafana. L'envoi vers
un canal externe (Alertmanager, e-mail, SMS) reste à configurer.

## 5. Tableau de bord Grafana

Le dashboard **Dou School - Production** est provisionné automatiquement
(`uid: douschool`) avec six panneaux :

1. requêtes par seconde ;
2. latence p95 ;
3. taux de réponses 5xx ;
4. pool Hikari (actives / maximum) ;
5. file d'audit ;
6. état des services.

## 6. Validation effectuée

| Contrôle                              | Résultat                                              |
| ------------------------------------- | ----------------------------------------------------- |
| Cible Prometheus `douschool`          | **UP**                                                |
| Règles chargées                       | **5**                                                 |
| Dashboard Grafana                     | **1**, 6 panneaux                                     |
| Métriques HTTP / Hikari / JVM / audit | présentes                                             |
| p95 observé après smoke test          | 124 ms                                                |
| Hikari actif / maximum                | 0 / 10                                                |
| File d'audit                          | 0                                                     |
| `/management/prometheus` via Caddy    | **404** (bloqué)                                      |
| Alerte `ApplicationDown`              | **firing** après arrêt, **résolue** après redémarrage |

L'alerte d'indisponibilité a été testée en arrêtant réellement l'application
pendant plus d'une minute, puis en la redémarrant.

## 7. Limites

- Prometheus et Grafana sont exposés sur `127.0.0.1` uniquement.
- Pas d'Alertmanager ni de notification externe pour l'instant.
- Une seule instance applicative : les métriques ne portent pas encore de label
  d'instance multiple.
- La rétention Prometheus par défaut doit être ajustée selon l'infrastructure.
- Les métriques PostgreSQL détaillées nécessiteraient `postgres_exporter`.
