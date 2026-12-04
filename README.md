&#x20; Java CI/CD Pipeline using Jenkins, Maven and Docker



&#x20;  Project Overview

This project demonstrates an automated CI/CD pipeline for a Java application using Jenkins, Maven, Docker and Docker Hub.



&#x20;  Technology Stack

\- Java 17

\- Apache Maven

\- Git and GitHub

\- Jenkins

\- Docker

\- Docker Hub

\- Windows 11 with Docker Desktop



&#x20;  Architecture



Developer → GitHub → Jenkins → Maven Build → JAR Artifact → Docker Image → Docker Hub



&#x20;  Pipeline Stages



1\.   Checkout:   Retrieves source code from GitHub.

2\.   Build:   Compiles and packages the Java application using Maven.

3\.   Verify Build:   Checks the generated JAR file.

4\.   Archive Artifacts:   Stores the JAR in Jenkins.

5\.   Docker Build:   Creates a Docker image using the application JAR.

6\.   Verify Docker Image:   Confirms that the image was created.

7\.   Docker Hub Push:   Authenticates using Jenkins credentials and publishes the image.



&#x20;  Docker Hub Image



Repository: https://hub.docker.com/r/haryj05/java-devops-app



Example image tag: `haryj05/java-devops-app:5`



&#x20;  Run the Application



Pull the image:



```bash

docker pull haryj05/java-devops-app:5

```



Run the container:



```bash

docker run --rm haryj05/java-devops-app:5

```



&#x20;  Expected Output



```text

Hello from Java DevOps Project!

Build automated using Jenkins and Maven.

```



&#x20;  Key DevOps Concepts Demonstrated



\- CI/CD pipeline automation

\- Source control integration

\- Maven build automation

\- Docker image creation

\- Jenkins credential management

\- Container image publishing

\- Build artifact archiving



&#x20;  Future Enhancements



\- JUnit automated testing

\- AWS EC2 deployment

\- CloudWatch monitoring

\- Pipeline notifications

\- Infrastructure as Code using Terraform

