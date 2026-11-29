# ==========================================
# ETAPA 1: CONSTRUCCIÓN CON MAVEN Y JAVA 25
# ==========================================
FROM maven:3.9-eclipse-temurin-25-alpine AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# ==========================================
# ETAPA 2: EJECUCIÓN CON JAVA 25
# ==========================================
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
