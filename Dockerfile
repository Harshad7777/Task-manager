# Stage 1: Build Spring Boot Backend (embedding vanilla HTML/CSS/JS frontend)
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app/backend
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B
COPY backend/src ./src
COPY frontend ./src/main/resources/static
RUN mvn package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app
RUN mkdir -p /app/data
COPY --from=builder /app/backend/target/taskmanager-backend-1.0.0.jar app.jar

ENV SERVER_PORT=4000
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/app/data/tasks.db

EXPOSE 4000
ENTRYPOINT ["java", "-jar", "app.jar"]
