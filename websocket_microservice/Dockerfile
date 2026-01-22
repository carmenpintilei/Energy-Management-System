
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .

COPY websocket_microservice/pom.xml websocket_microservice/pom.xml
COPY websocket_microservice/src websocket_microservice/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests -f websocket_microservice/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/websocket_microservice/target/*.jar /app/app.jar


ENV SPRING_PROFILES_ACTIVE=docker

CMD ["java","-jar","/app/app.jar"]
