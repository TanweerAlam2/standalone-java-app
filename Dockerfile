
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/standalone-java-app-1.0.0.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
