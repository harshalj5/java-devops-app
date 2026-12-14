# Java Spring Boot CI/CD Pipeline with Jenkins, Maven and Docker

## Project Overview

This project demonstrates an end-to-end CI/CD workflow for a Java Spring Boot REST API using Jenkins, Maven, Docker, GitHub and Docker Hub.

The pipeline automates source-code checkout, application build, automated testing, artifact archiving, Docker image creation, publishing to Docker Hub, and deployment to an Ubuntu environment running under WSL2.

The project is implemented locally on Windows 11 using Docker Desktop and Ubuntu WSL2.

## Architecture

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
Ubuntu WSL2 Deployment
    |
    v
Spring Boot Application Container
    |
    +---- Application API
    |
    +---- Actuator Health Check
```

## Technology Stack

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
| SSH | Remote command execution between Jenkins and WSL |

## Application Features

The Spring Boot application exposes the following endpoints:

| Endpoint | Description |
|---|---|
| `/` | Application welcome message |
| `/api/hello` | Sample REST API response |
| `/actuator/health` | Application health status |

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

## Jenkins CI/CD Pipeline Stages

The Jenkins pipeline automates the following stages:

1.   Checkout:   Retrieves the latest source code from GitHub.
2.   Build:   Compiles and packages the application using Maven.
3.   Automated Tests:   Executes application tests and publishes JUnit test results.
4.   Verify Build:   Checks the generated JAR artifact.
5.   Archive Artifacts:   Archives the generated JAR in Jenkins with fingerprinting.
6.   Docker Build:   Creates a Docker image containing the Spring Boot application.
7.   Verify Docker Image:   Inspects the generated Docker image.
8.   Docker Hub Push:   Authenticates using Jenkins credentials and pushes the image to Docker Hub.
9.   Deploy to Ubuntu WSL:   Connects to Ubuntu WSL2 through SSH and executes the deployment script.

Docker images are tagged using the Jenkins build number.

Example:

```text
haryj05/java-devops-app:11
```

## Docker Hub Repository

  Repository:   https://hub.docker.com/r/haryj05/java-devops-app

Example commands:

Pull the image:

```bash
docker pull haryj05/java-devops-app:11
```

Run the application:

```bash
docker run -d \
  --name java-web-app \
  -p 8081:8081 \
  haryj05/java-devops-app:11
```

Access the application:

```text
http://localhost:8081/
http://localhost:8081/api/hello
http://localhost:8081/actuator/health
```

## Automated Deployment

The project uses an Ubuntu WSL2 environment as its local deployment target.

Jenkins connects to Ubuntu using SSH and executes the deployment script:

```text
/home/devopsuser/deployments/java-devops-app/deploy.sh
```

The deployment script performs the following operations:

1. Pulls the specified Docker image from Docker Hub.
2. Removes the previous application container, if present.
3. Starts the new application container.
4. Waits for the application health endpoint.
5. Reports deployment success or failure.

The application is exposed on port `8081`.

## Automated Testing

The project includes Spring Boot application tests using JUnit and MockMvc.

The tests validate:

- The home endpoint (`/`).
- The hello REST endpoint (`/api/hello`).

Jenkins publishes the test results using the JUnit test report integration.

  Latest verified Jenkins Build:   Build #11

- Maven build: Successful
- Automated tests: 2 passed
- Test failures: 0
- Docker image build: Successful
- Docker Hub push: Successful
- Ubuntu WSL deployment: Successful
- Application health check: `UP`

## Prerequisites

To reproduce this project locally, the following tools are required:

- Windows 11
- Docker Desktop
- Ubuntu 24.04 on WSL2
- Java 17
- Apache Maven
- Git
- Jenkins
- Docker Hub account

## Project Setup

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
```

## Jenkins Credentials

The pipeline uses Jenkins credentials for:

- Docker Hub authentication.
- SSH authentication to the Ubuntu WSL2 deployment environment.

Credentials are stored in Jenkins rather than hardcoded in the application source code.

## Key DevOps Concepts Demonstrated

- CI/CD pipeline implementation using Jenkins.
- Git and GitHub source-code integration.
- Maven build automation.
- Automated application testing.
- JAR artifact archiving.
- Docker image creation and verification.
- Docker Hub image publishing.
- Jenkins credential management.
- SSH-based deployment automation.
- Container lifecycle management.
- Application health checks.

## Future Enhancements

- Deploy the application to AWS EC2.
- Implement infrastructure provisioning using Terraform.
- Introduce Kubernetes-based deployment.
- Add Prometheus and Grafana monitoring.
- Implement pipeline notifications.
- Add deployment rollback automation.
- Improve deployment configuration and environment management.

---

  Project Type:   Local DevOps CI/CD implementation

  Repository:   https://github.com/harshalj5/java-devops-app
