# Project Structure

This document describes the directory structure of the CodifyAI distributed backend, including the purpose of each module, package, configuration file, and deployment manifest.

## Root Directory

```text
.distributed-codifyai/
|-- .github/                             GitHub repository automation and CI/CD workflows
|   `-- workflows/                       GitHub Actions workflow definitions
|       |-- deploy-account-service.yaml  Builds and deploys the Account Service
|       |-- deploy-api-gateway.yaml      Builds and deploys the API Gateway
|       `-- deploy-config-service.yaml   Builds and deploys the Config Service
|
|-- account-service/                 Handles authentication, users, billing, and subscriptions
|-- api-gateway/                     Central entry point for client API requests
|-- common-lib/                      Shared DTOs, security, exceptions, and event classes
|-- config-service/                  Loads centralized configuration from the Git configuration repository
|-- discovery-service/               Service discovery using Netflix Eureka
|-- intelligence-service/            Handles AI-powered code generation and chat
|-- workspace-service/               Manages projects, files, members, and deployments
`-- k8s/                             Kubernetes deployment and infrastructure manifests
```

## 1. Account Service

Responsible for user authentication, account management, subscription plans, billing, and payment processing.

```text
account-service/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/account_service/
|   |   |   |
|   |   |   |-- config/
|   |   |   |   |-- OpenApiConfig.java             OpenAPI and Swagger configuration
|   |   |   |   `-- PaymentConfig.java             Payment integration configuration
|   |   |   |
|   |   |   |-- controller/
|   |   |   |   |-- AuthController.java            Authentication endpoints
|   |   |   |   |-- BillingController.java         Billing and subscription endpoints
|   |   |   |   `-- InternalAccountController.java Internal endpoints for service-to-service communication
|   |   |   |
|   |   |   |-- dto/
|   |   |   |   |-- request/
|   |   |   |   |   |-- auth/
|   |   |   |   |   |   |-- LoginRequest.java      Login request payload
|   |   |   |   |   |   `-- SignupRequest.java     Registration request payload
|   |   |   |   |   `-- subscription/
|   |   |   |   |       `-- CheckoutRequest.java   Subscription checkout request
|   |   |   |   |
|   |   |   |   `-- response/
|   |   |   |       |-- auth/
|   |   |   |       |   |-- AuthResponse.java        Authentication response
|   |   |   |       |   `-- UserProfileResponse.java User profile response
|   |   |   |       `-- subscription/
|   |   |   |           |-- CheckoutResponse.java     Checkout session response
|   |   |   |           |-- PlanLimitResponse.java    Subscription plan limits
|   |   |   |           |-- PortalResponse.java       Billing portal response
|   |   |   |           |-- SubscriptionResponse.java Subscription details response
|   |   |   |           `-- UsageTodayResponse.java   Daily usage information
|   |   |   |
|   |   |   |-- entity/
|   |   |   |   |-- Plan.java                     Subscription plan entity
|   |   |   |   |-- Subscription.java             User subscription entity
|   |   |   |   `-- User.java                     User account entity
|   |   |   |
|   |   |   |-- mapper/
|   |   |   |   |-- SubscriptionMapper.java       Maps subscription entities and DTOs
|   |   |   |   `-- UserMapper.java               Maps user entities and DTOs
|   |   |   |
|   |   |   |-- repository/
|   |   |   |   |-- PlanRepository.java           Plan database operations
|   |   |   |   |-- SubscriptionRepository.java   Subscription database operations
|   |   |   |   `-- UserRepository.java           User database operations
|   |   |   |
|   |   |   |-- security/
|   |   |   |   `-- AccountSecurityConfig.java   Account service security configuration
|   |   |   |
|   |   |   |-- service/
|   |   |   |   |-- AuthService.java              Authentication service contract
|   |   |   |   |-- PaymentProcessorService.java  Payment processor service contract
|   |   |   |   |-- SubscriptionService.java      Subscription service contract
|   |   |   |   `-- UserService.java              User service contract
|   |   |   |
|   |   |   |-- serviceimpl/
|   |   |   |   |-- AuthServiceImpl.java                   Authentication service implementation
|   |   |   |   |-- StripePaymentProcessorServiceImpl.java Stripe payment integration
|   |   |   |   |-- SubscriptionServiceImpl.java           Subscription business logic
|   |   |   |   `-- UserServiceImpl.java                   User management business logic
|   |   |   |
|   |   |   `-- AccountServiceApplication.java    Spring Boot application entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                  Local application configuration and Config Server import
|   |
`-- pom.xml                           Maven dependencies and build configuration
```

## 2. API Gateway

Acts as the central entry point for incoming API requests. It handles request routing, authentication filtering, CORS, and gateway-level security.

```text
api-gateway/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/api_gateway/
|   |   |   |
|   |   |   |-- config/
|   |   |   |   `-- CorsConfig.java                 Cross-Origin Resource Sharing configuration
|   |   |   |
|   |   |   |-- error/
|   |   |   |   `-- ApiError.java                   Gateway API error response model
|   |   |   |
|   |   |   |-- filter/
|   |   |   |   `-- GatewayAuthFilter.java          Gateway authentication filter
|   |   |   |
|   |   |   |-- security/
|   |   |   |   `-- SecurityProperties.java         Gateway security configuration properties
|   |   |   |
|   |   |   |-- service/
|   |   |   |   `-- JwtGatewayService.java          JWT service contract
|   |   |   |
|   |   |   |-- serviceimpl/
|   |   |   |   `-- JwtGatewayServiceImpl.java      JWT validation implementation
|   |   |   |
|   |   |   `-- ApiGatewayApplication.java          Spring Boot application entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                    Local application configuration and Config Server import
|   |
`-- pom.xml                           Maven dependencies and build configuration
```

## 3. Common Library

Contains reusable classes shared across backend services. This module reduces duplication by providing common DTOs, enums, security components, exception handling, and event models.

```text
common-lib/
|-- src/
|   `-- main/
|       |-- java/com/codifyai/distributed/common_lib/
|       |   |
|       |   |-- dto/
|       |   |   |-- FileNode.java                   One node of a project file tree
|       |   |   |-- FileTreeDto.java                Full file tree payload
|       |   |   |-- PlanDto.java                    Plan data shared across services
|       |   |   `-- UserDto.java                    User data shared across services
|       |   |
|       |   |-- enums/
|       |   |   |-- ChatEventStatus.java            Chat event processing status
|       |   |   |-- ChatEventType.java              Chat event type definitions
|       |   |   |-- MessageRole.java                Chat message role definitions
|       |   |   |-- PreviewStatus.java              Project preview status definitions
|       |   |   |-- ProjectPermission.java          Project permission definitions
|       |   |   |-- ProjectRole.java                Project member role definitions
|       |   |   `-- SubscriptionStatus.java         Subscription status definitions
|       |   |
|       |   |-- error/
|       |   |   |-- ApiError.java                         Standard API error response
|       |   |   |-- BadRequestException.java              Exception for invalid requests
|       |   |   |-- GlobalExceptionHandler.java           Shared exception handling
|       |   |   |-- ResourceNotFoundException.java        Exception for missing resources
|       |   |   `-- SharedExceptionAutoConfiguration.java Registers shared exception handling automatically
|       |   |
|       |   |-- event/
|       |   |   |-- FileStoreRequestEvent.java      Event requesting file storage
|       |   |   `-- FileStoreResponseEvent.java     Event reporting file storage results
|       |   |
|       |   `-- security/
|       |       |-- AuthUtil.java                        Shared authentication utilities
|       |       |-- JwtAuthFilter.java                   JWT authentication filter
|       |       |-- JwtUserPrinciple.java                Authenticated JWT user principal
|       |       `-- SharedSecurityAutoConfiguration.java Registers shared security components automatically
|       |
|       `-- resources/
|           |-- META-INF/
|           |   `-- spring/
|           |       `-- org.springframework.boot.autoconfigure.AutoConfiguration.imports
|           |                                           Spring Boot auto-configuration registration
|           `-- application.yaml                        Shared default application configuration
`-- pom.xml                           Maven dependencies and build configuration
```

## 4. Config Service

Provides centralized external configuration to backend services through Spring Cloud Config Server. It retrieves configuration files from the private Git configuration repository.

```text
config-service/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/config_service/
|   |   |   `-- ConfigServiceApplication.java       Config Server application entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                    Config Server settings and Git repository connection
`-- pom.xml                           Maven dependencies and build configuration
```

## 5. Discovery Service

Provides service registration and discovery through Netflix Eureka. Services can register themselves and discover other registered services when Eureka-based discovery is enabled.

```text
discovery-service/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/discovery_service/
|   |   |   `-- DiscoveryServiceApplication.java    Eureka Discovery Server entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                    Discovery Server configuration
|   |
`-- pom.xml                                         Maven dependencies and build configuration
```

## 6. Intelligence Service

Responsible for AI-powered code generation, conversational interactions, LLM integration, chat history, and usage tracking.

```text
intelligence-service/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/intelligence_service/
|   |   |
|   |   |   |-- client/
|   |   |   |   |-- AccountClient.java              Client for Account Service communication
|   |   |   |   `-- WorkspaceClient.java            Client for Workspace Service communication
|   |   |   |
|   |   |   |-- config/
|   |   |   |   |-- AiConfig.java                   AI and LLM integration configuration
|   |   |   |   `-- OpenApiConfig.java              OpenAPI and Swagger configuration
|   |   |   |
|   |   |   |-- consumer/
|   |   |   |   `-- IntelligenceSagaResponseHandler.java Handles saga response events
|   |   |   |
|   |   |   |-- controller/
|   |   |   |   `-- ChatController.java             Chat and AI interaction endpoints
|   |   |   |
|   |   |   |-- dto/
|   |   |   |   `-- chat/
|   |   |   |       |-- ChatEventResponse.java      Chat event response payload
|   |   |   |       |-- ChatRequest.java            Incoming chat request payload
|   |   |   |       `-- StreamResponse.java         Streaming response payload
|   |   |   |
|   |   |   |-- entity/
|   |   |   |   |-- ChatEvent.java                  Chat event database entity
|   |   |   |   |-- ChatMessage.java                Chat message database entity
|   |   |   |   |-- ChatSession.java                Chat session database entity
|   |   |   |   |-- ChatSessionId.java              Composite chat session identifier
|   |   |   |   `-- UsageLog.java                   AI usage tracking entity
|   |   |   |
|   |   |   |-- llm/
|   |   |   |   |-- advisors/
|   |   |   |   |   `-- FileTreeContextAdvisors.java Adds project file tree context to LLM interactions
|   |   |   |
|   |   |   |   |-- tools/
|   |   |   |   |   `-- CodeGenerationTools.java    Tools available to the AI for code generation
|   |   |   |
|   |   |   |   |-- LLMResponseParser.java          Parses and processes LLM responses
|   |   |   |   `-- PromptUtils.java                Prompt construction utilities
|   |   |   |
|   |   |   |-- mapper/
|   |   |   |   `-- ChatMapper.java                 Maps chat entities and DTOs
|   |   |   |
|   |   |   |-- repository/
|   |   |   |   |-- ChatEventRepository.java        Chat event database operations
|   |   |   |   |-- ChatMessageRepository.java      Chat message database operations
|   |   |   |   |-- ChatSessionRepository.java      Chat session database operations
|   |   |   |   `-- UsageLogRepository.java         Usage log database operations
|   |   |   |
|   |   |   |-- security/
|   |   |   |   |-- IntelligenceSecurityConfig.java Intelligence Service security configuration
|   |   |   |   `-- SecurityExpressions.java        Custom security expressions
|   |   |   |
|   |   |   |-- service/
|   |   |   |   |-- AiGenerationService.java        AI generation service contract
|   |   |   |   |-- ChatService.java                Chat service contract
|   |   |   |   `-- UsageService.java               Usage tracking service contract
|   |   |   |
|   |   |   |-- serviceimpl/
|   |   |   |   |-- AiGenerationServiceImpl.java    AI generation implementation
|   |   |   |   |-- ChatServiceImpl.java            Chat business logic
|   |   |   |   `-- UsageServiceImpl.java           Usage tracking implementation
|   |   |   |
|   |   |   `-- IntelligenceServiceApplication.java Spring Boot application entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                    Local application configuration and Config Server import
|   |
`-- pom.xml                           Maven dependencies and build configuration
```

## 7. Workspace Service

Manages user projects, project files, project members, file storage, and project preview deployments.

```text
workspace-service/
|-- src/
|   |-- main/
|   |   |-- java/com/codifyai/distributed/workspace_service/
|   |   |
|   |   |   |-- client/
|   |   |   |   `-- AccountClient.java              Client for Account Service communication
|   |   |   |
|   |   |   |-- config/
|   |   |   |   |-- KubernetesConfig.java          Kubernetes client configuration
|   |   |   |   |-- OpenApiConfig.java              OpenAPI and Swagger configuration
|   |   |   |   |-- RedisConfig.java                Redis configuration
|   |   |   |   `-- StorageConfig.java              Object storage configuration
|   |   |   |
|   |   |   |-- consumer/
|   |   |   |   `-- FileStorageConsumer.java        Consumes file storage events
|   |   |   |
|   |   |   |-- controller/
|   |   |   |   |-- FileController.java             Project file endpoints
|   |   |   |   |-- InternalWorkspaceController.java Internal service-to-service endpoints
|   |   |   |   |-- ProjectController.java           Project management endpoints
|   |   |   |   `-- ProjectMemberController.java    Project member management endpoints
|   |   |   |
|   |   |   |-- dto/
|   |   |   |   |-- request/
|   |   |   |   |   |-- member/
|   |   |   |   |   |   |-- InviteMemberRequest.java Invite project member request
|   |   |   |   |   |   `-- UpdateMemberRoleRequest.java Update project member role request
|   |   |   |   |   `-- project/
|   |   |   |   |       `-- ProjectRequest.java     Project creation or update request
|   |   |   |   |
|   |   |   |   `-- response/
|   |   |   |       |-- deploy/
|   |   |   |       |   `-- DeployResponse.java    Project deployment response
|   |   |   |       |
|   |   |   |       |-- member/
|   |   |   |       |   `-- MemberResponse.java    Project member response
|   |   |   |       |
|   |   |   |       `-- project/
|   |   |   |           |-- FileContentResponse.java Project file content response
|   |   |   |           |-- ProjectResponse.java   Detailed project response
|   |   |   |           `-- ProjectSummaryResponse.java Project summary response
|   |   |   |
|   |   |   |-- entity/
|   |   |   |   |-- Preview.java                   Project preview deployment entity
|   |   |   |   |-- ProcessedEvent.java             Processed event tracking entity
|   |   |   |   |-- Project.java                    Project database entity
|   |   |   |   |-- ProjectFile.java                Project file database entity
|   |   |   |   |-- ProjectMember.java              Project membership entity
|   |   |   |   `-- ProjectMemberId.java            Composite project member identifier
|   |   |   |
|   |   |   |-- mapper/
|   |   |   |   |-- ProjectFileMapper.java          Maps project file entities and DTOs
|   |   |   |   |-- ProjectMapper.java              Maps project entities and DTOs
|   |   |   |   `-- ProjectMemberMapper.java        Maps project member entities and DTOs
|   |   |   |
|   |   |   |-- repository/
|   |   |   |   |-- ProcessedEventRepository.java   Processed event database operations
|   |   |   |   |-- ProjectFileRepository.java      Project file database operations
|   |   |   |   |-- ProjectMemberRepository.java    Project member database operations
|   |   |   |   `-- ProjectRepository.java          Project database operations
|   |   |   |
|   |   |   |-- security/
|   |   |   |   |-- SecurityExpressions.java        Custom security expressions
|   |   |   |   `-- WorkspaceSecurityConfig.java   Workspace Service security configuration
|   |   |   |
|   |   |   |-- service/
|   |   |   |   |-- DeploymentService.java          Deployment service contract
|   |   |   |   |-- ProjectFileService.java         Project file service contract
|   |   |   |   |-- ProjectMemberService.java       Project member service contract
|   |   |   |   |-- ProjectService.java             Project service contract
|   |   |   |   `-- ProjectTemplateService.java     Project template service contract
|   |   |   |
|   |   |   |-- serviceimpl/
|   |   |   |   |-- KubernetesDeploymentServiceImpl.java Kubernetes-based deployment implementation
|   |   |   |   |-- ProjectFileServiceImpl.java    Project file business logic
|   |   |   |   |-- ProjectMemberServiceImpl.java  Project member business logic
|   |   |   |   |-- ProjectServiceImpl.java        Project business logic
|   |   |   |   `-- ProjectTemplateServiceImpl.java Project template implementation
|   |   |   |
|   |   |   `-- WorkspaceServiceApplication.java  Spring Boot application entry point
|   |   |
|   |   `-- resources/
|   |       `-- application.yaml                    Local application configuration and Config Server import
|   |
`-- pom.xml                           Maven dependencies and build configuration
```

## 8. Kubernetes Deployment Directory

Contains Kubernetes manifests for deploying backend services, infrastructure dependencies, and the project preview reverse proxy.

```text
k8s/
|
|-- infra/
|   |-- core-network-policies.yaml    Network policies for core application components
|   |-- ingress.yaml                  Ingress configuration for external traffic
|   |-- namespaces.yaml               Kubernetes namespace definitions
|   |-- preview-network-policies.yaml Network policies for preview environments
|   `-- runner-pool.yaml              Runner pool configuration for preview workloads
|
|-- proxy/
|   |-- Dockerfile                    Builds the Node.js preview reverse proxy image
|   |-- index.js                      Reverse proxy application and preview routing logic
|   |-- package.json                  Node.js dependencies and project metadata
|   `-- proxy-deployment.yaml         Deployment configuration for the preview reverse proxy
|
|-- services/
|   |-- account-service.yaml          Account Service Deployment and Service resources
|   |-- api-gateway.yaml              API Gateway Deployment and Service resources
|   |-- config-service.yaml           Config Service Deployment and Service resources
|   |-- frontend.yaml                 Frontend Deployment and Service resources
|   |-- intelligence-service.yaml     Intelligence Service Deployment and Service resources
|   `-- workspace-service.yaml       Workspace Service Deployment and Service resources
|
|-- stateful/
|   |-- kafka.yaml                    Kafka deployment and related resources
|   |-- minio.yaml                    MinIO object storage deployment
|   |-- pgvector.yaml                 PostgreSQL with pgvector deployment
|   `-- redis.yaml                    Redis deployment and related resources
|
`-- .env                              Local environment variables for deployment configuration
```

**Note:** The `.env` file is intended for local configuration. Kubernetes or OpenShift does not automatically load this file when applying YAML manifests. Production credentials should be supplied through Kubernetes Secrets or the platform's secret management mechanism.

## 9. External Configuration Repository

The application uses a separate private GitHub repository for centralized service configuration.

**Repository:** `MDRobiulhassan/codify-ai-config-server`

**Branch:** `main`

```text
codify-ai-config-server/
|
|-- application.yml                   Shared configuration used by backend services
|-- account-service.yml               Account Service configuration
|-- api-gateway.yml                   API Gateway routing and security configuration
|-- intelligence-service.yml          Intelligence Service and AI provider configuration
`-- workspace-service.yml             Workspace Service, Redis, and MinIO configuration
```

### Configuration Responsibilities

- `application.yml` contains shared configuration such as database settings, Kafka, JWT, Eureka, frontend URLs, and preview settings.
- `account-service.yml` contains Account Service port, database, Stripe, and API documentation settings.
- `api-gateway.yml` contains gateway port, public routes, backend service routes, and Swagger aggregation.
- `intelligence-service.yml` contains Intelligence Service port, database, and Spring AI/OpenRouter settings.
- `workspace-service.yml` contains Workspace Service port, database, Redis, and MinIO settings.

### Configuration Profiles

The configuration files contain profile-specific sections for the `k8s` profile.

For example:

```yaml
spring:
  config:
    activate:
      on-profile: k8s
```

The default configuration is used when the `k8s` profile is not active. The `k8s` profile provides deployment-specific overrides.

### How Services Load Configuration

The Config Service connects to the private GitHub configuration repository using environment variables:

```yaml
GIT_URI: <private-config-repository-url>
GIT_USERNAME: <github-username>
GIT_PASSWORD: <github-personal-access-token>
GIT_DEFAULT_LABEL: main
```

Backend services import centralized configuration through Spring Cloud Config Client.

Example:

```yaml
spring:
  application:
    name: workspace-service
  config:
    import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}
```

The application name determines which configuration file the Config Server retrieves.

For example:

```text
http://localhost:8888/workspace-service/default
http://localhost:8888/workspace-service/k8s
```

In a Kubernetes or OpenShift deployment, `CONFIG_SERVER_URL` should point to the internal Config Service address rather than `localhost`.

**Security:** GitHub credentials, database passwords, JWT secrets, Stripe credentials, OpenRouter API keys, and other sensitive values must be provided through environment variables or Secrets. They should never be committed to the application repository or embedded in Docker images.

## 10. GitHub Actions

The repository contains three GitHub Actions workflows:

```text
.github/
`-- workflows/
    |-- deploy-account-service.yaml  Account Service deployment workflow
    |-- deploy-api-gateway.yaml      API Gateway deployment workflow
    `-- deploy-config-service.yaml   Config Service deployment workflow
```

These workflows define automation for the listed services. The presence of these workflows does not imply that every backend service currently has an automated deployment workflow.

## 11. Application Architecture Overview

The backend is divided into independent Spring Boot services, with shared functionality provided through the Common Library.

```text
                                         Client / Frontend
                                                |
                                                v
                                           API Gateway
                                                |
                             +------------------+------------------+
                             |                  |                  |
                             v                  v                  v
                       Account Service    Workspace Service   Intelligence Service
                             |                  |                  |
                             |                  |                  |
                             v                  v                  v
                         PostgreSQL          PostgreSQL          PostgreSQL
                                                |
                                     +----------+----------+
                                     |                     |
                                     v                     v
                                   Redis                 MinIO
                                     
                             Shared Infrastructure
                                     |
                              +------+------+
                              |             |
                              v             v
                            Kafka       Config Service
                                            |
                                            v
                                  Private Git Config Repository
```

The preview deployment flow is handled separately by the Workspace Service and the Node.js reverse proxy located in `k8s/proxy/`.

The API Gateway and preview reverse proxy serve different purposes:

- **API Gateway:** Routes application API requests to backend services and applies gateway-level authentication.
- **Preview Reverse Proxy:** Routes browser requests to deployed project previews.

## 12. Build and Deployment Notes

- Each backend service is an independent Maven project with its own `pom.xml`.
- The Maven Wrapper (`mvnw` and `mvnw.cmd`) allows builds without requiring a separately installed Maven distribution.
- `common-lib` provides shared classes used by multiple services.
- `config-service` retrieves centralized configuration from the private Git configuration repository.
- Kubernetes manifests are maintained under `k8s/`.
- The Node.js preview reverse proxy has its own Dockerfile and `package.json`.
- GitHub Actions workflows are maintained under `.github/workflows/`.
- Environment-specific values and credentials should be supplied externally rather than hardcoded in source files.
