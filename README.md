# CodifyAI

CodifyAI is a distributed AI-powered application development platform built with Spring Boot microservices. It provides user authentication, subscription and billing management, project and file management, AI-powered code generation, and project preview deployment.

The backend is organized into independent services that communicate through HTTP APIs and asynchronous messaging. Shared functionality is maintained in a common library, while centralized configuration is provided by a dedicated Spring Cloud Config Server connected to a private GitHub configuration repository.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services](#services)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Centralized Configuration](#centralized-configuration)
- [Service Communication](#service-communication)
- [API Gateway](#api-gateway)
- [Preview Reverse Proxy](#preview-reverse-proxy)
- [Infrastructure](#infrastructure)
- [Docker Images](#docker-images)
- [GitHub Actions](#github-actions)
- [Configuration and Environment Variables](#configuration-and-environment-variables)
- [Running Locally](#running-locally)
- [Kubernetes Deployment](#kubernetes-deployment)
- [Security Considerations](#security-considerations)
- [Documentation](#documentation)

## Overview

CodifyAI follows a microservice architecture. Each service is responsible for a specific business domain and can be developed, built, and deployed independently.

The main backend components are:

- **Account Service:** Handles authentication, user information, subscriptions, billing, and payment integration.
- **Workspace Service:** Manages projects, project files, members, file storage, and preview deployments.
- **Intelligence Service:** Handles AI-powered code generation, chat sessions, conversation history, and usage tracking.
- **API Gateway:** Provides a single entry point for client-facing backend APIs, routing requests to the appropriate services and applying gateway-level authentication.
- **Config Service:** Loads centralized configuration from a private GitHub repository and serves it to the other services.
- **Discovery Service:** Provides Eureka-based service discovery for environments where service discovery is enabled.
- **Common Library:** Contains shared DTOs, enums, security components, exceptions, and event models.

Additional infrastructure includes Kafka, Redis, MinIO, PostgreSQL with pgvector, and a Node.js reverse proxy for project previews.

## System Architecture

The application follows a microservices architecture with centralized API routing, shared infrastructure, and isolated project preview workloads.

### High-Level Architecture

```text
                                             Client
                                               |
                                               v
                                      API Gateway :8080
                                               |
                              +----------------+----------------+
                              |                |                |
                              v                v                v
                          Account          Workspace      Intelligence
                          Service          Service         Service
                           :9010            :9020           :9030
                              |                |                |
                              +----------------+----------------+
                                               |
                                      Shared Infrastructure
                                               |
                                  +------------+------------+
                                  |            |            |
                                  v            v            v
                            PostgreSQL         Kafka        Redis
                          (with pgvector)

                          MinIO Object Storage <---- Workspace Service

                            Config Service :8888 ---> Private GitHub Config Repo

                         Preview Reverse Proxy :8090 ---> Project Preview Workloads
```

### Kubernetes Deployment Architecture

```text
                                         +-----------------+
        Browser -----------------------> |     Ingress     |
                                         +--------+--------+
                                                  |
                         +------------------------+------------------------+
                         |                                                 |
                +--------v--------+                               +--------v---------+
                |    Frontend     |                               |  Preview Proxy   |
                +--------+--------+                               |    (Node.js)     |
                         |                                        +--------+---------+
                +--------v--------+                                        |
                |   API Gateway   |                               +--------v---------+
                | (JWT, routing)  |                               |   Preview Pods   |
                +--+-----+-----+--+                               |  (namespace:     |
                   |     |     |                                  |   codify-apps)   |
                   |     |     +------------------------+         +------------------+
                   |     |                              |
          +--------v-+ +-v-----------+          +-------v--------+
          | Account  | |  Workspace  |  Kafka   |  Intelligence  |
          | Service  | |   Service   |<-------->|    Service     |
          +----+-----+ +--+----+-----+          +---+-------+----+
               |          |    |                    |       |
               |          |    +-------+            |       +---> LLM Provider (OpenRouter)
               |          |            |            |
          +----v----------v----+  +----v----+  +----v-----+
          |     PostgreSQL     |  |  Redis  |  | pgvector |
          +--------------------+  +---------+  +----------+
        
          Other Infrastructure & Supporting Services:
          - MinIO (Project file storage — used by Workspace Service)
          - Config Service ---> Git repo: codify-ai-config-server
          - Discovery Service (Eureka — local development only)
```

**Note:** The diagrams represent the logical architecture and component responsibilities. Actual service connectivity depends on the active application profile and deployment environment.

### Architecture Notes

- **API Gateway:** Central entry point for API requests, JWT authentication, and service routing.
- **Account Service:** Handles authentication, user accounts, billing, and subscriptions.
- **Workspace Service:** Manages projects, files, storage, and deployments.
- **Intelligence Service:** Handles AI-powered code generation and chat.
- **PostgreSQL:** Primary relational database.
- **pgvector:** Provides vector storage and similarity search within PostgreSQL.
- **Kafka:** Enables asynchronous event communication.
- **Redis:** Supports caching and other Redis-backed operations.
- **MinIO:** Provides object storage for project files.
- **Config Service:** Loads centralized configuration from a private GitHub repository.
- **Discovery Service:** Eureka-based service discovery for local development.
- **Preview Proxy:** Routes preview requests to project workloads running in the `codify-apps` namespace.

## Services

### 1. Account Service

**Module:** `account-service`

**Default port:** `9010`

**Context path:** `/account`

Responsible for account-related operations:

- User registration and login.
- User profile management.
- Subscription management.
- Subscription plan and usage information.
- Checkout and billing operations.
- Stripe payment processing and webhook handling.
- Internal account-related endpoints used by other services.

### 2. Workspace Service

**Module:** `workspace-service`

**Default port:** `9020`

**Context path:** `/workspace`

Responsible for project and workspace management:

- Project creation and management.
- Project file management.
- File and directory operations.
- Project member invitations and role management.
- Project file storage and retrieval.
- Project templates.
- Preview deployment management.
- Internal workspace endpoints.
- Integration with MinIO, Redis, Kafka, and Kubernetes.

### 3. Intelligence Service

**Module:** `intelligence-service`

**Default port:** `9030`

**Context path:** `/intelligence`

Responsible for AI-related operations:

- AI-powered code generation.
- Chat session management.
- Chat message and event persistence.
- Streaming AI responses.
- LLM integration through Spring AI.
- Context preparation using project file trees.
- Code-generation tools.
- Usage tracking and subscription-related usage operations.
- Communication with Account and Workspace services.

The configured OpenAI-compatible provider is OpenRouter.

### 4. API Gateway

**Module:** `api-gateway`

**Default port:** `8080`

The API Gateway acts as the single entry point for client-facing backend requests.

Responsibilities:

- Routing requests to backend services.
- Gateway-level JWT authentication.
- Configurable public routes.
- CORS configuration.
- Centralized API entry point.
- Aggregated Swagger documentation for backend services.

The gateway uses Spring Cloud Gateway.

### 5. Config Service

**Module:** `config-service`

**Default port:** `8888`

The Config Service is a Spring Cloud Config Server.

Responsibilities:

- Connect to the private GitHub configuration repository.
- Retrieve configuration files from the configured Git branch.
- Serve application configuration to backend services.
- Provide environment-specific configuration through Spring profiles.

The Config Service does not store application configuration inside its Docker image. It retrieves the configuration from the external Git repository at runtime.

### 6. Discovery Service

**Module:** `discovery-service`

**Default port:** `8761`

Provides Eureka service discovery.

Services can register with Eureka and discover other services through service names when discovery is enabled.

The Kubernetes configuration disables Eureka discovery and registration, allowing services to communicate through Kubernetes Service DNS instead.

### 7. Common Library

**Module:** `common-lib`

A shared Java library used by backend services.

It contains:

- Shared DTOs.
- Common enums.
- Shared exception classes.
- Global exception handling.
- JWT authentication utilities.
- Shared security configuration.
- Common event models.
- Spring Boot auto-configuration declarations.

This avoids duplicating common classes across individual services.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.2 |
| Build Tool | Maven |
| API Gateway | Spring Cloud Gateway |
| Configuration | Spring Cloud Config |
| Service Discovery | Netflix Eureka |
| Security | Spring Security, JWT |
| API Documentation | Springdoc OpenAPI |
| Database | PostgreSQL |
| Vector Database | pgvector |
| ORM | Spring Data JPA, Hibernate |
| Messaging | Apache Kafka |
| Cache | Redis |
| Object Storage | MinIO |
| AI Integration | Spring AI, OpenRouter |
| Payment | Stripe |
| Containerization | Docker |
| Orchestration | Kubernetes |
| CI/CD | GitHub Actions |
| Preview Proxy | Node.js |

## Project Structure

The repository contains the backend services, shared library, deployment manifests, infrastructure definitions, and GitHub Actions workflows.

For a detailed explanation of every directory and file, see:

**[Detailed Project Structure](PROJECT_STRUCTURE.md)**

The structure document describes the purpose of the source packages, Java classes, Maven files, Kubernetes manifests, and configuration files.

## Centralized Configuration

CodifyAI uses a separate private GitHub repository for centralized application configuration.

**Configuration repository:**

`MDRobiulhassan/codify-ai-config-server`

**Repository visibility:** Private

**Default branch:** `main`

The configuration repository contains the following files:

```text
codify-ai-config-server/
├── application.yml          
├── account-service.yml     
├── api-gateway.yml          
├── intelligence-service.yml 
└── workspace-service.yml    
```

### Configuration File Responsibilities

| File | Purpose |
|---|---|
| `application.yml` | Shared configuration used by applications, including JPA, Kafka, Eureka, JWT, frontend, preview, and management settings. |
| `account-service.yml` | Account Service configuration, including server settings, PostgreSQL, Stripe, and OpenAPI settings. |
| `api-gateway.yml` | Gateway port, public routes, backend routing, and Swagger aggregation. |
| `intelligence-service.yml` | Intelligence Service configuration, including PostgreSQL and AI provider settings. |
| `workspace-service.yml` | Workspace Service configuration, including PostgreSQL, Redis, and MinIO settings. |

### How Centralized Configuration Works

The Config Service connects to the private GitHub repository using environment variables.

Its Git configuration uses:

```yaml
spring:
  application:
    name: config-service

  cloud:
    config:
      server:
        git:
          uri: ${GIT_URI}
          username: ${GIT_USERNAME}
          password: ${GIT_PASSWORD}
          default-label: ${GIT_DEFAULT_LABEL}

server:
  port: 8888
```

The credentials are supplied at runtime. They are not supposed to be embedded in the Docker image or committed to the application repository.

Each backend service declares its application name and imports the Config Server.

For example, the Workspace Service uses:

```yaml
spring:
  application:
    name: workspace-service

  config:
    import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}
```

The application name must match the corresponding configuration filename.

For example:

```text
workspace-service
        |
        v
workspace-service.yml
```

The Config Server exposes configuration through the following URL pattern:

```text
/{application}/{profile}
```

Examples:

```text
/workspace-service/default
/workspace-service/k8s

/account-service/default
/account-service/k8s

/intelligence-service/default
/intelligence-service/k8s
```

The shared `application.yml` configuration is also available to the applications.

### Configuration Profiles

The external configuration repository uses Spring profiles.

- `default`: Default application configuration.
- `k8s`: Configuration intended for Kubernetes deployments.

The `k8s` profile contains environment-specific settings, such as Kubernetes service communication and disabling Eureka where Kubernetes DNS is used.

### Config Service Environment Variables

The Config Service requires the following environment variables:

| Variable | Purpose |
|---|---|
| `GIT_URI` | Private GitHub configuration repository URL. |
| `GIT_USERNAME` | GitHub username used for repository authentication. |
| `GIT_PASSWORD` | GitHub Personal Access Token. |
| `GIT_DEFAULT_LABEL` | Git branch used by the Config Server, currently `main`. |

For the private repository, the GitHub token should have only the required read access to the configuration repository.

### Kubernetes Configuration

Inside Kubernetes, services must use the Config Service's Kubernetes Service DNS rather than `localhost`.

For example:

```text
CONFIG_SERVER_URL=http://codifyai-config-service:8888
```

The actual Service name must match the deployed Kubernetes Service.

`localhost` inside a container refers to that same container, not another service or pod.

The Config Service should normally remain internal. Backend services retrieve configuration from it through the cluster network.

**Important:** Centralized configuration depends on the Config Service successfully cloning and reading the private repository. A running Config Service does not automatically mean that every application configuration has been retrieved successfully. Verify the Config Service logs and the relevant application/profile endpoint when troubleshooting configuration loading.

## Service Communication

The services communicate using synchronous HTTP requests and asynchronous Kafka messaging.

### Synchronous Communication

HTTP communication is used when one service needs an immediate response from another service.

Examples include:

- Intelligence Service communicating with Account Service.
- Intelligence Service communicating with Workspace Service.
- API Gateway forwarding client requests to backend services.
- Workspace Service using Account Service for account-related operations.

### Asynchronous Communication

Kafka is used for event-based communication.

The shared library contains file storage request and response event models:

- `FileStoreRequestEvent`
- `FileStoreResponseEvent`

The Workspace Service contains a file storage consumer, while the Intelligence Service contains a saga response handler.

Kafka configuration is provided through centralized application configuration and environment variables.

## API Gateway

The API Gateway exposes the backend services through a unified API entry point.

The main routes are:

| Service | Gateway Path | Backend Context |
|---|---|---|
| Account | `/api/v1/account/**` | `/account/**` |
| Workspace | `/api/v1/workspace/**` | `/workspace/**` |
| Intelligence | `/api/v1/intelligence/**` | `/intelligence/**` |

The gateway uses `StripPrefix=2` to remove the `/api/v1/{service}` portion before forwarding the request.

Backend service destinations are configurable through:

```text
ACCOUNT_SERVICE_URI
WORKSPACE_SERVICE_URI
INTELLIGENCE_SERVICE_URI
```

The default route values use service discovery:

```text
lb://account-service
lb://workspace-service
lb://intelligence-service
```

In Kubernetes, the service URI values can instead point to Kubernetes Services:

```text
http://account-service
http://workspace-service
http://intelligence-service
```

The gateway also maintains public route configuration for endpoints such as authentication, public workspace endpoints, and API documentation.

## Preview Reverse Proxy

CodifyAI includes a separate Node.js reverse proxy under:

```text
k8s/proxy/
```

This proxy is used for project preview routing.

It is separate from the Spring Cloud API Gateway.

**API Gateway:**

Handles client-facing backend API requests and routes them to the backend microservices.

**Preview Reverse Proxy:**

Handles requests directed to deployed project previews.

The proxy directory contains:

- `Dockerfile`: Builds the Node.js proxy container image.
- `index.js`: Implements the reverse proxy application.
- `package.json`: Defines the Node.js project and its dependencies.
- `proxy-deployment.yaml`: Kubernetes Deployment and related proxy resources.

The preview configuration also uses settings such as the preview domain, preview namespace, and proxy port.

## Infrastructure

The project includes Kubernetes manifests for application services and supporting infrastructure.

### Application Infrastructure

| Component | Purpose |
|---|---|
| PostgreSQL | Relational database for application data. |
| pgvector | Vector extension for PostgreSQL. |
| Kafka | Asynchronous messaging and event processing. |
| Redis | Caching and supporting workspace operations. |
| MinIO | S3-compatible object storage for project files. |
| Preview workloads | Run deployed project previews. |
| Node.js proxy | Routes incoming preview requests. |

### Kubernetes Manifest Directories

```text
k8s/
|
+-- infra/
+-- proxy/
+-- services/
+-- stateful/
\-- .env
```

- `infra/`: Cluster-level and networking-related manifests.
- `proxy/`: Preview reverse proxy deployment.
- `services/`: Backend service and frontend deployment manifests.
- `stateful/`: Stateful infrastructure manifests.
- `.env`: Local environment configuration file. Its values must be supplied to the deployment environment separately when required.

The Kubernetes manifests are deployment definitions. Their presence in the repository does not mean every resource is automatically deployed or available in every Kubernetes environment.

## Docker Images

The backend service images use Docker Hub under the `robiulhassan07` account.

| Service | Docker Image |
|---|---|
| API Gateway | `docker.io/robiulhassan07/codifyai-api-gateway:latest` |
| Account Service | `docker.io/robiulhassan07/codifyai-account-service:latest` |
| Config Service | `docker.io/robiulhassan07/codifyai-config-service:latest` |
| Intelligence Service | `docker.io/robiulhassan07/codifyai-intelligence-service:latest` |
| Workspace Service | `docker.io/robiulhassan07/codifyai-workspace-service:latest` |

Images are built from their respective service modules and pushed to the container registry.

Runtime configuration and secrets should be provided to containers through environment variables or deployment secrets, not baked into the images.

## GitHub Actions

The repository contains GitHub Actions workflows under:

```text
.github/workflows/
```

Currently available workflows:

| Workflow | Responsibility |
|---|---|
| `deploy-account-service.yaml` | Account Service deployment workflow. |
| `deploy-api-gateway.yaml` | API Gateway deployment workflow. |
| `deploy-config-service.yaml` | Config Service deployment workflow. |

These are the workflows currently present in the repository. Do not assume that every service has an automated deployment workflow.

Workflow execution depends on the configured GitHub repository secrets, permissions, and deployment environment.

## Configuration and Environment Variables

The application uses environment variables to provide credentials and environment-specific values.

The exact variables required depend on the service and active Spring profile.

Examples include:

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL connection URL. |
| `DB_USERNAME` | Database username. |
| `DB_PASSWORD` | Database password. |
| `JWT_SECRET_KEY` | JWT signing secret. |
| `JWT_EXPIRATION` | JWT expiration configuration. |
| `STRIPE_API_KEY` | Stripe API key. |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook signing secret. |
| `OPENAI_API_KEY` | API key used for the OpenRouter integration. |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap server addresses. |
| `KAFKA_USERNAME` | Kafka authentication username. |
| `KAFKA_PASSWORD` | Kafka authentication password. |
| `KAFKA_CA_CERT` | Kafka CA certificate configuration. |
| `REDIS_URL` | Redis connection URL. |
| `MINIO_URL` | MinIO endpoint. |
| `MINIO_ACCESS_KEY` | MinIO access key. |
| `MINIO_SECRET_KEY` | MinIO secret key. |
| `MINIO_BUCKET_NAME` | MinIO project bucket name. |
| `FRONTEND_URL` | Frontend application URL. |
| `CONFIG_SERVER_URL` | Config Server endpoint. |
| `GIT_URI` | Private configuration repository URL. |
| `GIT_USERNAME` | GitHub username for Config Server access. |
| `GIT_PASSWORD` | GitHub token for Config Server access. |
| `GIT_DEFAULT_LABEL` | Configuration repository branch. |

Other environment-specific variables are used for service routing and preview deployment, including:

```text
ACCOUNT_SERVICE_URI
WORKSPACE_SERVICE_URI
INTELLIGENCE_SERVICE_URI
PREVIEW_DOMAIN
PRVIEW_NAMESPACE
PROXY_PORT
```


**Never commit actual credentials, tokens, database passwords, or API keys to the repository.**

A local `.env` file is not automatically loaded by Kubernetes or OpenShift. Values must be explicitly supplied through the deployment configuration or Kubernetes Secrets.

## Running Locally

The backend modules are independent Maven projects.

Build a service from its own directory using the Maven wrapper.

For example, on Windows:

```powershell
cd account-service
.\mvnw.cmd clean package
```

On Linux or macOS:

```bash
cd account-service
./mvnw clean package
```

The same approach applies to:

```text
api-gateway/
account-service/
config-service/
discovery-service/
intelligence-service/
workspace-service/
```

The `common-lib` module must also be available as a dependency when building services that use it. Build and install it into the local Maven repository when required:

```bash
cd common-lib
./mvnw clean install
```

On Windows:

```powershell
cd common-lib
.\mvnw.cmd clean install
```

Before starting the services, configure their required environment variables and supporting infrastructure.

For local execution, the Config Server defaults to:

```text
http://localhost:8888
```

The default service ports are:

| Service | Port |
|---|---:|
| Config Service | 8888 |
| API Gateway | 8080 |
| Account Service | 9010 |
| Workspace Service | 9020 |
| Intelligence Service | 9030 |
| Discovery Service | 8761 |

The services also require their configured external dependencies, such as PostgreSQL, Kafka, Redis, and MinIO.

## Kubernetes Deployment

The `k8s/` directory contains the deployment manifests for the application and its supporting infrastructure.

The manifests are organized by responsibility:

- `services/` contains application deployment definitions.
- `stateful/` contains stateful infrastructure definitions.
- `infra/` contains networking and cluster-related definitions.
- `proxy/` contains preview reverse proxy deployment resources.

Before deploying to a Kubernetes environment:

1. Review the namespace values in the manifests.
2. Verify that image names and tags exist in Docker Hub.
3. Configure the required environment variables.
4. Create the required Kubernetes Secrets.
5. Verify database, Kafka, Redis, and MinIO connectivity.
6. Verify service names and internal DNS addresses.
7. Deploy the Config Service before services that require centralized configuration.
8. Expose only the intended external entry points.

### OpenShift Considerations

When deploying to an OpenShift environment, review the manifests against the permissions and restrictions of the target project.

In restricted environments such as OpenShift Developer Sandbox:

- Use the assigned project namespace rather than assuming permission to create arbitrary namespaces.
- Review ingress resources and use OpenShift Routes where appropriate.
- Some network policies or cluster-level resources may require permissions that are not available.
- Stateful workloads may require storage and security-context adjustments.
- Preview deployment workloads may require additional permissions and may not work in restricted projects without changes.

Do not apply every manifest blindly. Review each resource for compatibility with the target cluster.

## Security Considerations

- Keep the configuration repository private.
- Use a dedicated GitHub Personal Access Token with read-only access to the configuration repository.
- Store GitHub credentials in Kubernetes Secrets or the equivalent secret-management mechanism.
- Do not include secrets in Docker images.
- Do not commit real credentials in `.env` files.
- Use environment variables for runtime configuration.
- Keep the Config Service internal unless external access is explicitly required.
- Restrict internal endpoints to trusted service-to-service communication.
- Review public API Gateway routes before deployment.
- Use HTTPS for externally accessible endpoints.
- Apply appropriate database, Kafka, Redis, and MinIO authentication.
- Review Kubernetes permissions for services that create or manage preview workloads.

Base64-encoded Kubernetes Secret values are not automatically equivalent to encrypted secrets. Access control and cluster-side secret protection still matter.

## Documentation

For a detailed explanation of the repository's folders, packages, Java classes, Maven files, configuration files, and Kubernetes manifests, see:

**[PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md)**

This document is intended to explain where each component lives and what its responsibility is.