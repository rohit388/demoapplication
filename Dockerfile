# Use base image with JDK
FROM openjdk:17

# Set working directory inside container
WORKDIR /app

# Copy the jar file
COPY target/demoapplication-0.0.1-SNAPSHOT.jar app.jar

# Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]
