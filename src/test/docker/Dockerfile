FROM eclipse-temurin:21-jre

LABEL maintainer="KanCLI Team"
LABEL description="KanCLI - Kanban CLI Application"

# Create app user
RUN groupadd -g 1001 app && useradd -u 1001 -g app -s /bin/sh -m app

# Set working directory
WORKDIR /app

# Copy Quarkus application
COPY --chown=app:app target/quarkus-app/lib/ ./lib/
COPY --chown=app:app target/quarkus-app/*.jar ./
COPY --chown=app:app target/quarkus-app/app/ ./app/
COPY --chown=app:app target/quarkus-app/quarkus/ ./quarkus/

# Switch to app user
USER app

# Expose port
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "quarkus-run.jar"]
