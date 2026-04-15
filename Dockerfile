# ─────────────────────────────────────────────────────────────
# Etapa 1: Build
# Usa Maven con Java 21 — debe coincidir con <java.version>21</java.version> del pom.xml
# ─────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Copiar solo pom.xml primero para cachear dependencias
# (si solo cambias código fuente, Maven no vuelve a descargar todo)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copiar el código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests -q

# ─────────────────────────────────────────────────────────────
# Etapa 2: Runtime
# JRE (no JDK) para imagen más pequeña. Java 21 obligatorio.
# ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
