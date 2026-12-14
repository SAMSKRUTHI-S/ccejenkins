# Library Management System

A Java 21 and Maven project for demonstrating a quality-focused DevOps pipeline:

**Git → GitHub → Jenkins → SonarQube → Quality Gate**

## Features

- Add and find books
- Register library members
- Issue and return books
- Calculate overdue fines

## Technology

- Java 21
- Maven
- JUnit 5
- JaCoCo
- Git and GitHub
- Jenkins Pipeline
- SonarQube

## Build and test locally

```powershell
mvn clean verify
```

Expected output: `BUILD SUCCESS`.

The JaCoCo XML report is generated at:

```text
target/site/jacoco/jacoco.xml
```

Open `target/site/jacoco/index.html` in a browser for the coverage report.

## SonarQube

The configured project key is:

```text
library-management-system
```

The default local SonarQube URL is `http://localhost:9000`.

Generate an analysis token in SonarQube and store it in Jenkins Credentials as a **Secret text** credential with ID `sonar-token`. Do not commit tokens or passwords.

## Jenkins configuration expected by Jenkinsfile

Configure these Jenkins tools:

- JDK name: `JDK21`
- Maven name: `Maven39`

Configure the SonarQube server:

- Name: `SonarQube-Local`
- URL: `http://localhost:9000`
- Token credential: `sonar-token`

Create a Pipeline job using **Pipeline script from SCM**, point it to this GitHub repository, use branch `*/main`, and set script path to `Jenkinsfile`.

## Webhooks

- GitHub → Jenkins: `http://YOUR-JENKINS-HOST:8080/github-webhook/`
- SonarQube → Jenkins: `http://host.docker.internal:8080/sonarqube-webhook/` when SonarQube runs in Docker Desktop and Jenkins runs on the Windows host.

Replace the GitHub webhook host with a network address that GitHub can reach. A localhost-only Jenkins instance cannot receive GitHub's cloud webhook.

## Notes

This project contains a library service layer and automated tests; it is intended as a CI/code-quality demonstration rather than a finished user-interface application.
