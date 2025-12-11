
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .

COPY monitoring_service/pom.xml monitoring_service/pom.xml
COPY monitoring_service/src monitoring_service/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests -f monitoring_service/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/monitoring_service/target/*.jar /app/app.jar

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=docker

CMD ["java","-jar","/app/app.jar"]