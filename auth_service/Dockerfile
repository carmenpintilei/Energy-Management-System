
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app


COPY pom.xml .
COPY auth_service/pom.xml auth_service/pom.xml
COPY auth_service/src auth_service/src


RUN mvn -B -DskipTests -f auth_service/pom.xml clean package


FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/auth_service/target/*.jar /app/app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=docker
CMD ["java", "-jar", "/app/app.jar"]
