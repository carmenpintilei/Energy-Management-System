FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .

COPY chat_service/pom.xml chat_service/pom.xml
COPY chat_service/src chat_service/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests -f chat_service/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/chat_service/target/*.jar /app/app.jar


ENV SPRING_PROFILES_ACTIVE=docker

CMD ["java","-jar","/app/app.jar"]
