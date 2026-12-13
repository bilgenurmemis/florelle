# Build stage: compile the app with Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# Run stage: only the Java runtime and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/florelle-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# Small free servers have little memory, so keep the heap small
ENTRYPOINT ["java", "-Xmx300m", "-jar", "app.jar"]
