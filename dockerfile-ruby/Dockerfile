# CONSTRUCCION
# 1. Construir la imagen del backend Spring Boot
# docker build -t ruby08/estudiante-sqlserver:1.0 -f dockerfile-ruby/Dockerfile .
# 2. Subir la imagen a Docker Hub
# docker push ruby08/estudiante-sqlserver:1.1

# DESPLIEGUE LOCAL
# docker compose -f docker-compose-ruby/docker-compose-db.yml up -d
# docker compose -f docker-compose-ruby/docker-compose-be.yml up -d

# DETENER
# docker compose -f docker-compose-ruby/docker-compose-be.yml down
# docker compose -f docker-compose-ruby/docker-compose-db.yml down

# ── Stage 1: Build con Maven ──────────────────────────────────────────────────
FROM maven:3.9-amazoncorretto-25-alpine AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# ── Stage 2: Run con Java ─────────────────────────────────────────────────────
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
