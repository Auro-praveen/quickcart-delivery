# Docker, Jenkins, AWS Plan

## Local Docker

Use `docker-compose.yml` for local practice:

```bash
docker compose up mysql redis zookeeper kafka -d
```

Later enable services one by one.

## Jenkins pipeline

The included `Jenkinsfile` shows the future path:

```text
checkout → test → build JARs → build React apps → build Docker images → push to ECR → deploy ECS
```

## AWS production mapping

```text
customer-ui → S3 + CloudFront
admin-ui    → S3 + CloudFront with restricted access
services    → ECS Fargate
MySQL       → RDS MySQL
Redis       → ElastiCache Redis
Kafka       → Amazon MSK
Logs        → CloudWatch
Secrets     → Secrets Manager
Images      → ECR
```
