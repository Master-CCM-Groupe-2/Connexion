FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

# Valeurs par défaut pour dev local uniquement — écrasées en prod par Cloud Run
ENV SERVER_PORT=8081
ENV SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/auth_db
ENV SPRING_DATASOURCE_USERNAME=auth_service
ENV SPRING_DATASOURCE_PASSWORD=

EXPOSE 8081
CMD ["java", "-jar", "app.jar"]