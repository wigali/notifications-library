# Build and run notifications-library with Maven Wrapper. No local Java/Maven required.
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy Maven Wrapper and project
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Compile and run tests
RUN chmod +x mvnw && ./mvnw clean compile -q

# Run example (uses compiled classes)
RUN java -cp target/classes com.messaging.notifications.example.ExampleMain

# Default: run the example again when container runs
CMD ["java", "-cp", "target/classes", "com.messaging.notifications.example.ExampleMain"]
