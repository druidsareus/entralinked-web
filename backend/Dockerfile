FROM openjdk:25-slim

WORKDIR /app

# Copy Gradle wrapper
COPY gradlew .
COPY gradle gradle
RUN chmod +x gradlew

# Copy build files
COPY build.gradle .
COPY settings.gradle .

# Copy source code
COPY src src

# Build application
RUN ./gradlew clean build -x test --no-daemon

# Runtime stage
FROM openjdk:25-slim

WORKDIR /app

# Install required tools
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Copy JAR from builder
COPY --from=0 /app/build/libs/entralinked-web-*.jar app.jar

# Create instances directory
RUN mkdir -p /opt/entralinked-instances

# Expose ports
EXPOSE 8443 8080 29900/udp 53/udp

# Run application
ENTRYPOINT ["java", "-Xmx2g", "-jar", "app.jar"]
