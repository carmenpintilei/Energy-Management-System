
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .

COPY data_simulator/pom.xml data_simulator/pom.xml
COPY data_simulator/src data_simulator/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests -f data_simulator/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/data_simulator/target/*.jar /app/app.jar


ENV SPRING_PROFILES_ACTIVE=docker

CMD ["java","-jar","/app/app.jar"]