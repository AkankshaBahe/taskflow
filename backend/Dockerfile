# Build stage: compile the jar with Maven and JDK 21.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# Runtime stage: just a JRE and the jar, which keeps the image small.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/taskflow-api-1.0.0.jar app.jar
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
