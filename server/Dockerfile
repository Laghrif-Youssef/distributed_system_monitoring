FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY common/pom.xml common/pom.xml
COPY agent/pom.xml agent/pom.xml
COPY server/pom.xml server/pom.xml
COPY rmi-client-test/pom.xml rmi-client-test/pom.xml
COPY common/src common/src
COPY server/src server/src
RUN mvn -pl server -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/server/target/server-1.0.0.jar app.jar
EXPOSE 8080 9876/udp 9877 1099 1098
ENTRYPOINT ["java", "-jar", "app.jar"]
