FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /workspace/target/frameflow-api-1.0.0.jar app.jar
RUN mkdir -p /app/uploads /app/outputs
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]