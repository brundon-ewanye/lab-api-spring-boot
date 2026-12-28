# inventaire-api

API REST Spring Boot d'inventaire de serveurs, livrée par une chaîne complète : tests, image Docker scannée, publication sur ghcr.io, déploiement GitOps sur Kubernetes (k3s) avec Helm et ArgoCD, et supervision avec Prometheus et Grafana.

Ce dépôt est un lab personnel réalisé de bout en bout sur une VM Debian (VMware Workstation).

## Ce que démontre ce projet

- Développement d'une API Java avec validation des entrées et tests automatisés
- Conteneurisation durcie : build multi-stage, utilisateur non root, image mise à jour et scannée
- Intégration continue avec GitHub Actions : tests, build, scan de sécurité, publication
- Déploiement GitOps : un commit dans Git suffit, ArgoCD synchronise le cluster
- Observabilité : sondes de santé Kubernetes, métriques JVM scrapées par Prometheus, dashboard Grafana

## Architecture

```mermaid
flowchart LR
  Dev["Développeur"] -->|"git push"| GH["GitHub"]
  GH --> CI["GitHub Actions"]
  CI -->|"mvn test"| T["Tests JUnit"]
  CI -->|"docker build"| I["Image Docker"]
  I -->|"scan"| TR["Trivy HIGH et CRITICAL"]
  TR -->|"push sur main"| R[("ghcr.io")]
  GH -->|"chart Helm"| A["ArgoCD"]
  A -->|"sync automatique"| K["k3s, namespace inventaire"]
  R -->|"pull de l'image"| K
  K -->|"métriques sur le port 8080"| P["Prometheus"]
  P --> G["Grafana"]
```

## Stack

| Domaine | Outils |
|---|---|
| Application | Java 21, Spring Boot 4.2.1, Maven, JUnit 5, AssertJ |
| Conteneur | Docker multi-stage, utilisateur 10001, ghcr.io |
| CI | GitHub Actions, Trivy |
| Déploiement | k3s, Helm, ArgoCD |
| Supervision | Actuator, Micrometer, Prometheus, Grafana |

## L'API

- Port : 8080
- Validation des entrées : une requête invalide renvoie 400 avec les messages d'erreur
- 10 tests automatisés (service, contrôleur, validation)
- Actuator : `/actuator/health` (avec les groupes `liveness` et `readiness`), `/actuator/info`, `/actuator/prometheus`

Lancer les tests et l'API en local :

```bash
mvn test
mvn spring-boot:run
curl -s localhost:8080/actuator/health
```

## Image Docker

Le `Dockerfile` construit l'application avec Maven dans une première étape, puis ne garde que le JRE et le jar dans l'image finale. L'application tourne avec l'utilisateur `10001`, pas en root. Les paquets sont mis à jour pendant le build et un binaire inutile (`pebble`) est retiré pour passer le scan de sécurité.

```bash
docker build --network host -t inventaire-api .
docker run --rm -p 8080:8080 inventaire-api
```

L'image publiée : `ghcr.io/brundon-ewanye/inventaire-api`

## Pipeline CI (`.github/workflows/ci.yml`)

1. Job `tests` : `mvn -B test` avec cache Maven
2. Job `image` (après les tests) : build de l'image, scan Trivy sur les failles HIGH et CRITICAL (le pipeline échoue si une faille corrigeable est trouvée), puis publication sur ghcr.io avec le tag du commit (sha) et `latest`, uniquement sur la branche `main`
3. Les permissions du workflow sont réduites au minimum : lecture du dépôt, écriture des paquets sur le job d'image uniquement

![Pipeline GitHub Actions](docs/actions-pipeline-vert.png)

![Package publié sur ghcr.io](docs/ghcr-package.png)

## Déploiement Kubernetes avec Helm et ArgoCD

Le chart se trouve dans `helm/inventaire-api` :

- Deployment à 2 réplicas, image référencée par le sha du commit (jamais `latest`)
- Sonde liveness sur `/actuator/health/liveness` et sonde readiness sur `/actuator/health/readiness` (port 8080)
- Contexte de sécurité : non root, pas d'élévation de privilèges, limites de CPU et de mémoire
- Service sur le port 8080

L'application ArgoCD (`argocd-app.yaml`) surveille le dossier du chart sur la branche `main`, avec synchronisation automatique, suppression des ressources retirées (`prune`) et correction des dérives manuelles (`selfHeal`).

```bash
kubectl apply -f argocd-app.yaml
kubectl -n argocd get application inventaire-api
kubectl -n inventaire get pods
```

![Application ArgoCD](docs/argocd-applications.png)

![Arbre des ressources dans ArgoCD](docs/argocd-arbre-ressources.png)

## Supervision

Les pods portent les annotations `prometheus.io/scrape`, `prometheus.io/port` (8080) et `prometheus.io/path` (`/actuator/prometheus`). Le job `kubernetes-pods` de Prometheus les découvre automatiquement. Toutes les métriques portent le label `application=inventaire-api` (propriété `management.metrics.tags.application`), ce qui permet d'utiliser le dashboard Grafana JVM (Micrometer, ID 4701).

![Dashboard Grafana, mémoire JVM](docs/grafana-jvm-inventaire-api.png)

![Dashboard Grafana, uptime et heap](docs/grafana-jvm-uptime-heap.png)

## Problèmes rencontrés et solutions

| Problème | Cause | Solution |
|---|---|---|
| Pipeline en échec au scan Trivy (11 failles HIGH) | Paquets Ubuntu de l'image de base et binaire Go `pebble` | `apt-get upgrade` dans le Dockerfile et suppression de `pebble` |
| Push ghcr.io refusé (`denied`) | Le jeton du workflow n'avait que la lecture | Réglage du dépôt : permissions du workflow en lecture et écriture |
| Build Docker en échec (résolution Maven) | DNS des conteneurs sur la VM | `docker build --network host` |
| ArgoCD bloqué en `OutOfSync / Missing` | Le chart contenait un `ServiceMonitor` alors que l'opérateur Prometheus n'est pas installé | Désactivation du ServiceMonitor, scrape par annotations de pod |
| Dashboard Grafana vide | Le dashboard filtre sur un label `application` absent des métriques | Ajout du tag Micrometer `application`, nouvelle image, mise à jour du chart par commit |

## Limites et pistes d'amélioration

- Le tag de l'image dans `values.yaml` est mis à jour à la main après chaque build. Une étape de CI pourrait le faire automatiquement.
- Pas de déploiement sur un cloud public : le lab tourne sur un cluster k3s local.
- Pas d'Ingress ni de TLS : l'accès se fait par `kubectl port-forward`.
