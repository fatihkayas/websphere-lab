# IBM WebSphere DevSecOps Platform Lab

> Senior DevOps / Platform Engineering portfolio project — automated Java application delivery on IBM WebSphere Traditional.

## Overview

This hands-on lab demonstrates application server administration, database integration, CI/CD automation, shift-left security, artifact management and operational troubleshooting using a containerized local environment.

**Reported result:** successful Jenkins pipeline execution. This is a learning environment, not a production-certified platform.

## Architecture

```mermaid
flowchart TD
    A[Developer: PowerShell / Git] --> B[Pre-commit / Conventional Commits]
    B --> C[GitHub]
    C --> D[Jenkins Checkout]
    D --> E[Gitleaks: Secret Scanning]
    E --> F[Semgrep: SAST]
    F --> G[Maven Build / JUnit]
    G --> H[Trivy: Security Gate]
    H --> I[Archive WAR / Fingerprint]
    I --> J[Publish versioned WAR to Nexus]
    J --> K[Deploy workspace WAR via wsadmin / Jython]
    K --> L[IBM WebSphere Traditional]
    L -->|JDBC / JNDI| M[(MySQL)]
    K --> N[HTTP Smoke Test]
    N -->|GET /employees/list| L
```

Nexus stores the artifact; the current deployment uses the Jenkins workspace WAR, not a download from Nexus.

## Technology stack

| Layer | Technology | Responsibility |
|---|---|---|
| Infrastructure | Docker, Windows 11, PowerShell | Local execution and networking |
| Application runtime | IBM WebSphere Traditional 9.0.5.19, Java 8 | Java EE application hosting |
| Database | MySQL 8.4, JDBC, JNDI | Persistent data and connection management |
| SCM | Git, GitHub, Commitizen | Source control and conventional commits |
| Developer quality | pre-commit | Formatting, XML/YAML validation, secret checks |
| CI/CD | Jenkins, Maven | Build orchestration and WAR packaging |
| Testing | JUnit, Maven Surefire, curl | Basic unit test and HTTP smoke test |
| Security | Gitleaks, Semgrep, Trivy | Secret scanning, SAST, vulnerability scanning |
| Artifacts | Sonatype Nexus | Versioned WAR storage |
| Deployment | wsadmin, Jython | Application installation and updates |

## Repository structure

```text
websphere-lab/
├── .gitignore
├── .pre-commit-config.yaml
├── Jenkinsfile
├── deploy.py
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/lab/EmployeeServlet.java
    │   └── webapp/WEB-INF/web.xml
    └── test/java/com/lab/EmployeeServletTest.java
```

## Implementation roadmap

```mermaid
flowchart LR
    A[01 Runtime] --> B[02 Database]
    B --> C[03 Java WAR]
    C --> D[04 CI/CD]
    D --> E[05 DevSecOps]
    E --> F[06 Production hardening]
    style F stroke-dasharray: 5 5
```

- [x] WebSphere container and administration console
- [x] HTTPS connectivity and SSL/TLS administration exercises
- [x] MySQL, JDBC provider, J2C authentication alias and JNDI datasource
- [x] Java servlet and WAR deployment
- [x] GitHub, Jenkins and Maven build automation
- [x] Nexus artifact publication and versioning
- [x] wsadmin/Jython deployment automation and smoke test
- [x] Pre-commit formatting and validation; local Gitleaks scan
- [x] Commitizen and Trivy installation
- [x] Basic JUnit test and successful local Maven build
- [x] Gitleaks, Semgrep and Trivy pipeline configuration; final pipeline success reported
- [ ] Verify individual final security/test reports and commit-message hook enforcement
- [ ] Production hardening and artifact promotion

## Local environment

| Service | Local endpoint | Container |
|---|---|---|
| Jenkins | http://localhost:8080 | jenkins |
| Nexus | http://localhost:8081 | nexus |
| WebSphere console | https://localhost:9043/ibm/console | websphere |
| Employee endpoint | http://localhost:9080/employees/list | websphere |
| MySQL | was-mysql:3306 (internal Docker network) | was-mysql |

Shared Docker network: `was-network`. Jenkins and Nexus use persistent Docker volumes. Keep administrative endpoints local; do not expose them publicly.

### Application and database

The Java servlet reads employee records from MySQL using the WebSphere-managed datasource `jdbc/AppDB`. The JDBC provider uses MySQL Connector/J 8.4.0 and a J2C authentication alias. Connections, statements and result sets are closed using try-with-resources.

```powershell
curl.exe -i http://localhost:9080/employees/list
```

Example response observed during the lab:

```text
HTTP/1.1 200 OK
1 | John | DevOps
2 | David | Platform Engineering
```

### Build and test

From the project directory in PowerShell:

```powershell
docker run --rm -v "${PWD}:/app" -v maven-cache:/root/.m2 -w /app maven:3.9.9-eclipse-temurin-8 mvn clean verify
```

Output artifact: `target/employees.war`. The initial JUnit test checks servlet construction; it is not comprehensive behavioral or database integration coverage.

### Developer workflow

```powershell
python -m pip install pre-commit commitizen
pre-commit install
pre-commit install --hook-type commit-msg
pre-commit run --all-files
git status
git diff
git add .
git commit -m "ci: improve deployment validation"
git push
```

Review and stage any auto-fixes before committing. Local hooks can be bypassed; enforce mandatory controls in CI and branch protection.

## CI/CD pipeline

| Stage | Control / output |
|---|---|
| Checkout | Retrieve source and Jenkinsfile from GitHub |
| Gitleaks | Scan Git history for secrets, redact findings |
| Semgrep | Analyze Java source for insecure patterns |
| Maven / JUnit | Compile, test, package WAR and publish test reports |
| Trivy | Scan dependencies and misconfigurations; fail on configured HIGH/CRITICAL findings |
| Archive | Preserve and fingerprint the WAR |
| Nexus | Publish WAR under a build-number-based version |
| WebSphere | Install or update application using wsadmin/Jython |
| Smoke test | Verify HTTP endpoint and database-backed response |

Jenkins credentials IDs: `nexus-credentials`, `websphere-credentials`. Store credentials in Jenkins, not in source control. Pipeline options include timestamps, timeout and concurrent-build prevention.

## Troubleshooting experience

| Incident | Investigation and resolution |
|---|---|
| Git checkout failure | Jenkinsfile retrieval succeeded but workspace checkout failed with `fatal: not in a git directory`. Workspace/cache cleanup and restart were prescribed; subsequent pipeline succeeded. File ownership was suspected, not proven. |
| JDBC connection failure | Investigated connector JAR and ClassCastException; WebSphere restart restored successful datasource testing. Exact root cause remains unconfirmed. |
| JUnit compilation failure | `package org.junit does not exist`; corrected Maven test dependency configuration and reran build successfully. |
| Pre-commit formatting failure | End-of-file hook corrected missing final newlines in six files; other reported checks passed or skipped. |

## Senior platform engineering: next steps

```mermaid
flowchart TD
    A[Current lab] --> B[Build once / promote immutable Nexus artifact]
    B --> C[DEV / STAGING / PROD isolation]
    C --> D[Approval and release controls]
    D --> E[Automated rollback and release verification]
    E --> F[Metrics / logs / alerting / SLOs]
    F --> G[Production readiness]
```

| Priority | Improvement |
|---|---|
| P0 | Remove privileged Jenkins Docker socket access; use isolated build agents and least-privilege service accounts |
| P0 | Update runtime images and pin scanner versions/digests; enforce TLS and rotate credentials |
| P1 | Download and checksum-verify immutable Nexus artifacts for deployment; generate SBOM and provenance |
| P1 | Add meaningful unit/integration tests, coverage, Checkstyle and SpotBugs |
| P1 | Add environment promotion, approvals, rollback and deployment version verification |
| P2 | Add Prometheus/Grafana, centralized logging, alerting, SLOs and recovery exercises |
| P2 | Explore WebSphere ND topology, clustering, DMGR, node agents and high availability |

## Security and scope limitations

- Local single-server lab, not a highly available WebSphere ND installation.
- Jenkins runs with Docker socket access for convenience; this is not a safe production isolation model.
- JVM heap tuning was explored, but requested heap values were not verified in the running JVM.
- HTTPS connectivity was tested; certificate trust-chain validation was not fully demonstrated.
- Nexus publication is implemented, but immutable artifact promotion and automated rollback are not.
- Security scanners reduce risk; a passing scan does not prove absence of vulnerabilities.
- Final pipeline success was reported by the operator; individual final stage logs were not independently inspected.

## Interview summary

I implemented a containerized DevSecOps lab for a Java application running on IBM WebSphere. I integrated GitHub, Jenkins, Maven and Nexus for automated builds, testing and artifact management. I configured Gitleaks, Semgrep and Trivy as security gates and automated deployment using wsadmin and Jython. I also configured JDBC connectivity to MySQL and used smoke tests to validate the database-backed application endpoint. My next production-hardening priorities would be immutable artifact promotion, isolated build agents, observability and automated rollback.
