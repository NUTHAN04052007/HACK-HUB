# Multi-stage build for HackHub JavaFX Application
FROM openjdk:17-jdk-slim as builder

# Install Maven
RUN apt-get update && apt-get install -y maven

# Set working directory
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:17-jre-slim

# Install JavaFX runtime dependencies
RUN apt-get update && apt-get install -y \
    libgtk-3-0 \
    libgconf-2-4 \
    libxss1 \
    libxtst6 \
    libxrandr2 \
    libasound2 \
    libpangocairo-1.0-0 \
    libatk1.0-0 \
    libcairo-gobject2 \
    libgtk-3-0 \
    libgdk-pixbuf2.0-0 \
    && rm -rf /var/lib/apt/lists/*

# Create app directory
WORKDIR /app

# Copy the built JAR from builder stage
COPY --from=builder /app/target/hackathon-finder-1.0-SNAPSHOT.jar app.jar

# Copy resources
COPY --from=builder /app/src/main/resources ./resources

# Create data directory for SQLite database
RUN mkdir -p /app/data

# Set environment variables
ENV JAVA_OPTS="-Djava.awt.headless=false -Dprism.order=sw"
ENV DATABASE_PATH="/app/data/hackhub.db"

# Expose port for web interface (if implemented)
EXPOSE 8080

# Create startup script
RUN echo '#!/bin/bash\n\
if [ "$HEADLESS" = "true" ]; then\n\
    java $JAVA_OPTS -cp app.jar com.hackathonfinder.SimpleLauncher\n\
else\n\
    java $JAVA_OPTS -jar app.jar\n\
fi' > /app/start.sh && chmod +x /app/start.sh

# Run the application
CMD ["/app/start.sh"]