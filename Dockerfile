FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY build/libs/test-task*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
