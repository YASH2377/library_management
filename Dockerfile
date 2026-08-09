# Stage 1: Build stage with Maven and OpenJDK 17
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build executable JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime stage with minimal JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy compiled JAR from builder stage
COPY --from=builder /app/target/library-management-system-1.0-SNAPSHOT.jar app.jar

# Expose HTTP REST API port
EXPOSE 8080

# Run Core Java HTTP Server
ENTRYPOINT ["java", "-jar", "app.jar"]
