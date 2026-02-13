FROM adoptopenjdk/openjdk11
EXPOSE 8081
COPY target/AppThymeleaf-0.0.1-SNAPSHOT.jar familybgt.jar
ENTRYPOINT ["java", "-jar", "familybgt.jar"]