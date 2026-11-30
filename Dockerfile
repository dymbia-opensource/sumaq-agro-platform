# Dockerfile for SumaqAgro Platform
# Builds and runs the Spring Boot backend on Java 27.
# The build stage uses Maven 3.10.0, matching this project's Maven Wrapper.
# The runtime stage uses Temurin JRE 27, the prod profile, and port 8080.

# Step 1: Resolve dependencies and build the application.
FROM maven:3.10.0-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# Step 2: Copy the executable Spring Boot JAR into the runtime image.
FROM eclipse-temurin:27-jre AS runtime
ENV SPRING_PROFILES_ACTIVE=prod
WORKDIR /app
COPY --from=build /app/target/platform-*.jar app.jar

# Step 3: Expose the Spring Boot port and run the application.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# Provide production configuration at runtime:
# - DATABASE_URL: MySQL host name, without a JDBC prefix or port.
# - DATABASE_PORT: MySQL port.
# - DATABASE_NAME: MySQL schema.
# - DATABASE_USER and DATABASE_PASSWORD: MySQL credentials.
# - JWT_SECRET: Base64-encoded signing key.
# - AGROMONITORING_API_KEY: AgroMonitoring credential.
# - FRONTEND_ORIGIN and API_PUBLIC_URL: Public frontend origin and API base origin.
# - CERTIFICATION_PUBLIC_BASE_URL: Frontend origin for certificate verification links.
# - BREVO_API_KEY and BREVO_SENDER_EMAIL: Required when email is enabled with
#   PASSWORD_RESET_EMAIL_ENABLED or EMAIL_NOTIFICATIONS_ENABLED.
# - PASSWORD_RESET_FRONTEND_URL and AGRONOMIST_INVITATION_FRONTEND_URL: Public
#   frontend links used in recovery and invitation emails.
# - MERCADOPAGO_ACCESS_TOKEN: Required for Checkout Pro.
# - MERCADOPAGO_RETURN_URL and MERCADOPAGO_NOTIFICATION_URL: Public HTTPS URLs for
#   the frontend payment result and the backend payment notification endpoint.
# - SERVER_PORT: Optional override of the Spring Boot listening port (8080).
