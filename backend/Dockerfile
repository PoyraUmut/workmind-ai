FROM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
COPY backend/src backend/src
RUN mvn -B -f backend/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 --create-home workmind
COPY --from=build /workspace/backend/target/workmind-backend-0.1.0-SNAPSHOT.jar /app/app.jar
RUN mkdir -p /app/data/documents && chown -R workmind:workmind /app
USER workmind
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
