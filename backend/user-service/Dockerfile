# Étape 1 : build du projet Maven
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Étape 2 : exécution du JAR
FROM eclipse-temurin:17-jdk
WORKDIR /app

# Copier le JAR (utilise un wildcard pour être flexible)
COPY --from=builder /app/target/*.jar app.jar

# Variables d'environnement pour la base de données
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/auth
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=root
ENV SERVER_PORT=8081

EXPOSE 8081
CMD ["java", "-jar", "app.jar"]