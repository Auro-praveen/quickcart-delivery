# QuickCart Enterprise — Medium-Large Microservices Learning Project

- test redis, apache-kafka, spring-security, simple micoservices architecture
- run docker containers for redis, apache-kafka, zookeeper, eureka-server (which is not required in kubernetes pods deployement), mysql (rememmber to add envirnent)
- then build docker images and containerize all the microservices and deploy using docker locally
- next step is to deploy all the docker containers (including react build) and hosting them under kubernetes cluster. expose network etc
- using ci/cd jenkins/github action, test, build, deploy docker image. as of now no aws as i have no free tier left

This workspace is designed for learning and future extension. It contains:

- `customer-ui` — React + Vite customer shopping app
- `admin-ui` — React + Vite admin dashboard
- `services` — Spring Boot microservice skeletons
- Redis examples — JWT blacklist, refresh tokens, login rate limiting, product/dashboard cache
- Kafka examples — order/payment/delivery/notification/audit event flows
- WebSocket/SSE-style dashboard idea — admin can watch live event feed
- Docker Compose — MySQL, Redis, Kafka, Zookeeper, Eureka service registry, services
- Jenkinsfile — future CI/CD path
- Docs — architecture, Redis, Kafka, security, deployment

> This is intentionally a learning skeleton: the structure is realistic, the code is readable, and the important places are commented so you can continue building.

## Recommended learning order

1. Read `docs/00_STUDY_GUIDE_IN_PROJECT.md`
2. Read `docs/01_ARCHITECTURE.md`
3. Read `docs/07_RUNTIME_BACKGROUND_AND_STATE.md`
4. Read `docs/08_SERVICE_CATALOG.md`
5. Start the registry and infra: `docker compose up eureka-server mysql redis zookeeper kafka -d`. Open `http://localhost:8761` to see registered services.
6. Open `customer-ui` and `admin-ui` separately
7. Study `services/auth-service` for JWT + Redis
8. Study `services/order-service`, `payment-service`, `notification-service`, `audit-service` for Kafka
9. Later add Docker image build + Jenkins + AWS ECS

## Why two React apps?

Real companies usually keep customer app and admin console separate because they have different UI, permissions, deployment frequency, and security exposure.

```text
Customer UI      → public facing app
Admin Dashboard  → internal operations app
Backend          → API Gateway + services
```

## Service discovery (Eureka)

`services/eureka-server` is the registry. Every backend service registers itself
using `EUREKA_SERVER_URL` (default: `http://localhost:8761/eureka/`), and the
gateway now resolves targets such as `http://order-service` through Eureka. This
removes the need to hard-code backend IP addresses or ports in gateway routing.

The previous fixed-address gateway routes are intentionally retained as comments
in `services/gateway-service/src/main/resources/application.yml`. They document
the old proxy behavior and can be restored for a deliberate Eureka-free fallback.

## Why Vite?

Vite solves the slow development experience of older React tooling. It starts quickly, uses native ES modules during development, has fast hot reload, and builds production bundles using Rollup. For large dashboards with many pages, fast reload improves daily productivity.

## Default demo users

```text
admin@quickcart.dev / password123 / ADMIN
manager@quickcart.dev / password123 / STORE_MANAGER
support@quickcart.dev / password123 / SUPPORT
customer@quickcart.dev / password123 / CUSTOMER
agent@quickcart.dev / password123 / DELIVERY_AGENT
```

## Workspace structure

```text
quickcart-enterprise/
├── customer-ui/
├── admin-ui/
├── services/
│   ├── gateway-service/
│   ├── eureka-server/     # service discovery registry
│   ├── auth-service/
│   ├── user-service/
│   ├── catalog-service/
│   ├── inventory-service/
│   ├── order-service/
│   ├── payment-service/
│   ├── delivery-service/
│   ├── notification-service/
│   ├── audit-service/
│   └── analytics-service/
├── shared/
├── docs/
├── docker-compose.yml
└── Jenkinsfile
```

## open feign implementation
- common-model is simple maven project for shared library which consists only the models ie, DTOs
- common-client which is the open feign interface which talks to the called api, using service name, after the service registry
- common-client actually has the open-feign dependencies so the services that implement common-client does'nt need to have the open-feign seperate dependency injection
  
