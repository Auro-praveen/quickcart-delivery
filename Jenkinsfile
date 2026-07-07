pipeline {
  agent any
  environment {
    AWS_REGION = 'ap-south-1'
    ECR_REGISTRY = 'replace-with-account-id.dkr.ecr.ap-south-1.amazonaws.com'
  }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Build Frontend Apps') {
      steps {
        sh 'cd customer-ui && npm ci && npm run build'
        sh 'cd admin-ui && npm ci && npm run build'
      }
    }
    stage('Build Microservices') {
      steps {
        sh 'for s in services/*; do if [ -f "$s/pom.xml" ]; then (cd "$s" && mvn -q -DskipTests package); fi; done'
      }
    }
    stage('Run Tests') {
      steps {
        sh 'for s in services/*; do if [ -f "$s/pom.xml" ]; then (cd "$s" && mvn test); fi; done'
      }
    }
    stage('Docker Build') {
      steps {
        sh 'echo Build and tag Docker images here, then push to ECR.'
      }
    }
    stage('Deploy') {
      steps {
        sh 'echo Deploy ECS services / upload frontend builds to S3 + CloudFront invalidation.'
      }
    }
  }
}
