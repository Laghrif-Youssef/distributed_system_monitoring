FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY common/pom.xml common/pom.xml
COPY agent/pom.xml agent/pom.xml
COPY server/pom.xml server/pom.xml
COPY rmi-client-test/pom.xml rmi-client-test/pom.xml
COPY common/src common/src
COPY agent/src agent/src
RUN mvn -pl agent -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/agent/target/agent-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
