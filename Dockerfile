FROM eclipse-temurin:17-jdk-jammy as build

# Set the working directory
WORKDIR /app

# Copy the Gradle build files
COPY build.gradle .
COPY settings.gradle .
COPY gradlew .
COPY gradle ./gradle

RUN apt-get update
RUN apt-get install -y fontconfig libfreetype6

# Set the library path
ENV LD_LIBRARY_PATH=/usr/local/lib:$LD_LIBRARY_PATH

# Download and cache the dependencies
RUN chmod +x gradlew
RUN ./gradlew --no-daemon dependencies

# Copy the application source code
COPY src ./src

# Build the application without running tests
RUN ./gradlew --no-daemon build -x test

# Use a lightweight base image
FROM eclipse-temurin:17-jdk-jammy

# Set the working directory
WORKDIR /app

# Copy the JAR file from the build stage to the app directory
COPY --from=build /app/build/libs/quizApp-0.0.1-SNAPSHOT.jar /app/app.jar

# Expose the application port
EXPOSE 8080

# Set the entry point command
CMD ["java", "-jar", "app.jar"]
