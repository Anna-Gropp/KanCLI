FROM eclipse-temurin:22-jre-alpine

LABEL maintainer="KanCLI Team"
LABEL description="KanCLI - Kanban CLI Application"

# Create app user
RUN addgroup -g 1001 app && adduser -u 1001 -G app -s /bin/sh -D app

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
