# SIS #4 application image. Build the jar first: mvnw -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/blog-platform-0.1.0-SNAPSHOT.jar app.jar
# Size the heap from the container's memory limit, not the node's memory.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080 9090
USER 1000
ENTRYPOINT ["java", "-jar", "app.jar"]
