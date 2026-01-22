
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .

COPY load_balancing_service/pom.xml load_balancing_service/pom.xml
COPY load_balancing_service/src load_balancing_service/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests -f load_balancing_service/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/load_balancing_service/target/*.jar /app/app.jar


ENV SPRING_PROFILES_ACTIVE=docker

CMD ["java","-jar","/app/app.jar"]
