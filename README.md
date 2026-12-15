# Java Spring Boot CI/CD, Automated Deployment and Observability

## 1. Project Overview

This project demonstrates an end-to-end CI/CD pipeline for a Java Spring Boot REST API using Jenkins, Maven, Docker, GitHub and Docker Hub.

The pipeline automates source-code checkout, application compilation, automated testing, artifact archiving, Docker image creation, publishing to Docker Hub, and deployment to an Ubuntu environment running under WSL2.

It also implements application health checks and automatic rollback to the previous working container if a deployment fails.

Prometheus collects application metrics exposed through Micrometer and Spring Boot Actuator. Grafana visualizes availability, JVM memory, CPU and HTTP traffic and evaluates an application-down alert.

The project is implemented locally on Windows 11 using Docker Desktop and Ubuntu 24.04 WSL2.

## 2. Architecture

```text
Developer
    |
    v
GitHub Repository
    |
    v
Jenkins CI/CD Pipeline
    |
    +---- Checkout Source Code
    |
    +---- Maven Build
    |
    +---- Automated Tests
    |
    +---- Archive JAR Artifact
    |
    +---- Build Docker Image
    |
    +---- Verify Docker Image
    |
    +---- Push Image to Docker Hub
    |
    v
SSH Connection
    |
    v
Ubuntu WSL2 Deployment
    |
    +---- Pull Docker Image
    |
    +---- Preserve Previous Container
    |
    +---- Start New Container
    |
    +---- Application Health Check
    |
    +---- Successful Deployment
    |         |
    |         +---- Remove Previous Container
    |
    +---- Failed Deployment
              |
              +---- Remove Failed Container
              |
              +---- Restore Previous Container
              |
              +---- Verify Rollback Health
```

### Monitoring architecture

```text
Spring Boot container :8081
    | /actuator/prometheus
    v
Prometheus :9090 (scrape every 15s)
    ^
    | PromQL queries
Grafana :3000 (dashboard and alert evaluation)
```

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| Spring Boot 3.5.9 | REST API framework |
| Apache Maven | Build and dependency management |
| JUnit / Spring Boot Test | Automated testing |
| Git | Version control |
| GitHub | Source-code repository |
| Jenkins | CI/CD automation |
| Docker | Application containerization |
| Docker Hub | Container image registry |
| Windows 11 | Host operating system |
| Docker Desktop | Local container runtime |
| Ubuntu 24.04 WSL2 | Deployment environment |
| SSH | Remote deployment execution |
| Spring Boot Actuator | Application health monitoring |
| Bash | Deployment and rollback automation |
| Micrometer | Prometheus metrics instrumentation |
| Prometheus | Metrics collection and PromQL |
| Grafana | Dashboards and alert evaluation |

## 4. Application Features

The Spring Boot application exposes the following endpoints:

| Endpoint | Description |
|---|---|
| `/` | Application welcome message |
| `/api/hello` | Sample REST API response |
| `/actuator/health` | Application health status |
| `/actuator/prometheus` | Prometheus-format application metrics |

### Example API Responses

  Home endpoint

```text
Java DevOps Application is running!
```

  Hello API

```text
Hello! Spring Boot REST API is working.
```

  Health endpoint

```json
{
  "status": "UP"
}
```

## 5. Jenkins CI/CD Pipeline

The Jenkins Declarative Pipeline automates the following stages:

1.   Checkout:   Retrieves source code from GitHub.
2.   Build:   Compiles and packages the application using Maven.
3.   Automated Tests:   Publishes JUnit results from tests executed during the Maven build.
4.   Verify Build:   Checks the generated JAR artifact.
5.   Archive Artifacts:   Archives the JAR in Jenkins with fingerprinting.
6.   Docker Build:   Creates a Docker image containing the Spring Boot application.
7.   Verify Docker Image:   Inspects the generated Docker image.
8.   Docker Hub Push:   Authenticates using Jenkins credentials and pushes the image to Docker Hub.
9.   Deploy to Ubuntu WSL:   Connects to Ubuntu WSL2 through SSH and executes the deployment script.

Docker images are tagged using the Jenkins build number.

Example:

```text
haryj05/java-devops-app:13
```

## 6. Docker Hub Repository

Repository: https://hub.docker.com/r/haryj05/java-devops-app

Example commands:

  Pull the image

```bash
docker pull haryj05/java-devops-app:13
```

  Run the application

```bash
docker run -d \
  --name java-web-app \
  -p 8081:8081 \
  haryj05/java-devops-app:13
```

  Access the application

```text
http://localhost:8081/
http://localhost:8081/api/hello
http://localhost:8081/actuator/health
http://localhost:8081/actuator/prometheus
```

## 7. Automated Deployment

The project uses Ubuntu WSL2 as its local deployment environment.

Jenkins connects to Ubuntu using SSH and remotely executes:

```text
/home/devopsuser/deployments/java-devops-app/deploy.sh
```

The deployment script accepts the Docker image tag as an argument.

Example:

```bash
~/deployments/java-devops-app/deploy.sh 13
```

### Deployment Workflow

1. Checks whether a previous rollback container already exists.
2. Pulls the requested Docker image from Docker Hub.
3. Preserves the currently running application container.
4. Stops the previous application container.
5. Starts the new application container.
6. Performs application health checks.
7. Removes the previous container after successful deployment.
8. Reports deployment completion.

The application is exposed on port `8081`.

## 8. Automatic Deployment Rollback

Automatic rollback is implemented in the Bash deployment script.

The objective is to restore the previous working application version when the newly deployed version fails its health check.

### Rollback Workflow

  Successful deployment

- Preserve the previous application container.
- Start the new application version.
- Verify application health.
- Remove the previous container.
- Report successful deployment.

  Failed deployment

- Detect the failed health check.
- Remove the failed application container.
- Rename the preserved container back to its original name.
- Restart the previous application version.
- Verify the restored application's health.
- Report rollback success or failure.

### Rollback Testing

The rollback mechanism was tested using two Docker image versions.

| Test | Image version | Result |
|---|---|---|
| Existing application | Version 11 | Healthy |
| Simulated failed deployment | Version 5 | Health check failed |
| Rollback recovery | Version 11 | Successfully restored |

  Observed rollback output:

```text
Application health check failed.
Deployment failed. Starting rollback...
Checking restored application health...
Rollback successful. Previous application is healthy.
```

The rollback test confirmed that the application recovered successfully after the failed deployment.

Note: This implementation uses container replacement on the same port, so a brief service interruption can occur during deployment. It is not a zero-downtime deployment strategy.

## 9. Automated Testing

The project includes Spring Boot application tests using JUnit and MockMvc.

The tests validate:

- The home endpoint (`/`).
- The hello REST endpoint (`/api/hello`).

Jenkins publishes test results using its JUnit test report integration.

### Latest Verified Jenkins Build

  Build #13 — SUCCESS

| Validation | Result |
|---|---|
| End-to-end pipeline duration | 77 seconds (one observed run) |
| Maven build | Successful |
| Automated tests | 2 passed |
| Test failures | 0 |
| Docker image build | Successful |
| Docker image verification | Successful |
| Docker Hub push | Successful |
| SSH connection | Successful |
| Ubuntu WSL deployment | Successful |
| Application health check | UP |

Docker image successfully published:

```text
haryj05/java-devops-app:13
```

The deployment script successfully deployed version 13 and removed the previous container after the health check passed.

## 10. Prerequisites

To reproduce this project locally, the following tools are required:

- Windows 11
- Docker Desktop
- Ubuntu 24.04 on WSL2
- Java 17
- Apache Maven
- Git
- Jenkins
- Docker Hub account

## 11. Project Setup

### 1. Clone the repository

```bash
git clone https://github.com/harshalj5/java-devops-app.git
cd java-devops-app
```

### 2. Build the application

```bash
mvn clean package
```

### 3. Run automated tests

```bash
mvn test
```

### 4. Build the Docker image

```bash
docker build -t haryj05/java-devops-app:local .
```

### 5. Run the Docker container

```bash
docker run -d \
  --name java-web-app \
  -p 8081:8081 \
  haryj05/java-devops-app:local
```

### 6. Verify the application

```bash
curl http://localhost:8081/
curl http://localhost:8081/api/hello
curl http://localhost:8081/actuator/health
http://localhost:8081/actuator/prometheus
```

## 12. Jenkins Credentials and Security

The pipeline uses Jenkins credentials for:

- Docker Hub authentication.
- SSH authentication to the Ubuntu WSL2 deployment environment.

Credentials are stored in Jenkins rather than hardcoded in the application source code.

The pipeline uses temporary files and restricted file permissions for SSH key handling and temporary Docker authentication configuration.

## 13. Key DevOps Concepts Demonstrated

- CI/CD pipeline implementation using Jenkins.
- Git and GitHub source-code integration.
- Maven build automation.
- Automated application testing.
- JAR artifact archiving and fingerprinting.
- Docker image creation and verification.
- Docker Hub image publishing.
- Jenkins credential management.
- SSH-based deployment automation.
- Bash scripting.
- Container lifecycle management.
- Application health checks.
- Deployment failure detection.
- Automatic deployment rollback.
- Recovery verification.

## 14. Monitoring and Alerting

Prometheus scrapes `host.docker.internal:8081/actuator/prometheus` every 15 seconds. Grafana queries Prometheus through `http://host.docker.internal:9090`.

| Dashboard panel | Purpose |
|---|---|
| Spring Boot Application Status | Scrape availability (`up{job="spring-boot-app"}`) |
| JVM Heap Memory Usage | Heap memory consumption |
| Application Process CPU Usage | Process CPU utilization |
| HTTP Requests Per Second | Application request rate |
| Total HTTP Requests | Observed cumulative request counter |

The final deployed application was observed UP, with 1/1 Prometheus targets healthy and a dashboard counter of 185 requests after test traffic. This was a functional metrics test, not a performance benchmark. The counter can reset on application restart.

### Alert rule

| Setting | Value |
|---|---|
| Rule | Spring Boot Application Down |
| Query | `up{job="spring-boot-app"}` |
| Threshold | Below 1 |
| Evaluation interval | 30 seconds |
| Pending period | 1 minute |
| Severity | critical |
| No data / evaluation error | NoData / Error |

A controlled outage was tested on the temporary Spring Boot instance on port 8082. The alert transitioned from Pending to Firing and returned to Normal after manual application recovery. Monitoring was subsequently migrated to the deployed container on port 8081, where target health and Normal alert state were verified. The outage test was not repeated on port 8081. External notifications were not configured.

## 15. Monitoring Configuration as Code

```text
monitoring/
├── prometheus.yml
└── grafana/
    ├── dashboard.json
    ├── alert-rules.yaml
    └── datasource.yaml
```

The exported dashboard uses Grafana Dashboard Schema v2. Its instance-generated metadata was removed while retaining its dashboard identity and unchanged specification. The data source provisioning file retains the UID referenced by the dashboard and alert rule.

### Local monitoring setup

For a fresh Docker Desktop environment with the application running on port 8081, run the following from the repository root in PowerShell. Do not recreate existing containers with these names.

```powershell
$config = (Resolve-Path .\monitoring\prometheus.yml).Path
docker run -d --name prometheus -p 9090:9090 --mount "type=bind,source=$config,target=/etc/prometheus/prometheus.yml,readonly" prom/prometheus:3.17.0
docker volume create grafana-storage
docker run -d --name grafana -p 3000:3000 --mount source=grafana-storage,target=/var/lib/grafana grafana/grafana:13.4.0
```

Open Prometheus at http://localhost:9090/targets and Grafana at http://localhost:3000. Configure the Prometheus data source with the URL and UID in `datasource.yaml`. For file provisioning, place or mount the data source YAML under `/etc/grafana/provisioning/datasources/` and the alert YAML under `/etc/grafana/provisioning/alerting/` in a fresh Grafana instance. Import the dashboard JSON using a compatible Grafana version, preserving its identity so the alert can link to panel 1. Avoid provisioning duplicate rules into the existing instance. The exported files have been reviewed, but a fresh-instance import/provisioning run and the pinned-image setup commands have not been tested.

## 16. Implementation Evidence

### Final deployed application (port 8081)

![Jenkins build 13](docs/screenshots/jenkins-pipeline-success.png)

![Prometheus deployed target](docs/screenshots/prometheus-deployment-up.png)

![Grafana deployed dashboard](docs/screenshots/grafana-deployment-dashboard.png)

![Grafana HTTP traffic](docs/screenshots/grafana-deployment-traffic.png)

![Grafana alert Normal](docs/screenshots/grafana-deployment-alert-normal.png)

### Initial monitoring and controlled outage (port 8082)

![Initial Prometheus target](docs/screenshots/prometheus-target-up.png)

![Initial dashboard UP](docs/screenshots/grafana-dashboard-up.png)

![Dashboard during outage](docs/screenshots/grafana-dashboard-down.png)

![Alert firing](docs/screenshots/grafana-alert-firing.png)

![Alert state history](docs/screenshots/grafana-alert-history.png)

## 17. Limitations

- Local Windows/Docker Desktop/WSL2 lab, not a production or AWS deployment.
- Jenkins builds were manually triggered; automatic GitHub webhook triggering was not configured.
- Full Jenkins reproduction requires a Docker-capable Jenkins agent, Maven tool configuration, Docker Hub and SSH credentials, a reachable WSL SSH server and the deployment script at the documented path. The script is maintained locally outside this repository at this stage.
- SSH host verification is disabled in the lab pipeline; production use requires trusted host keys. Docker socket access is privileged.
- Same-port replacement can cause brief downtime. External alert notifications, fresh-instance provisioning and production security hardening remain untested or unimplemented.

## 18. Future Enhancements

- Deploy the application to AWS EC2.
- Implement infrastructure provisioning using Terraform.
- Introduce Kubernetes-based deployment.
- Validate fresh-instance monitoring provisioning and configure external alert notifications.
- Add automatic GitHub build triggers and SSH host verification.
- Implement pipeline notifications.
- Introduce zero-downtime deployment strategies.
- Improve deployment configuration and environment management.

---

  Project Type:   Local DevOps CI/CD and Observability Implementation

  Repository:   https://github.com/harshalj5/java-devops-app

  Docker Hub:   https://hub.docker.com/r/haryj05/java-devops-app
