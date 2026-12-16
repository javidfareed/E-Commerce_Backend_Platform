# Stage 1: Build
FROM maven:3.10.2-eclipse-temurin-17 AS build

WORKDIR /src

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src/ ./src/
RUN mvn -B -ntp -DskipTests package


# Stage 2: Runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /src/target/EurekaServer-0.0.1-SNAPSHOT.jar app.jar

USER 10001:10001

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
