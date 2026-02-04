# Use lightweight JDK 17 image
FROM eclipse-temurin:17-jre-alpine

# Set working directory
WORKDIR /app

# Copy the pre-built JAR file from target directory. Copies the JAR file(Containing all depedndencies and project files) from your local machine #→ into the image at /app/app.jar.
COPY target/ticketease-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
