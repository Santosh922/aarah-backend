FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
RUN mkdir -p /app/uploads && chown spring:spring /app/uploads
COPY --from=builder --chown=spring:spring /app/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER spring
ENV SERVER_PORT=8080
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/aarah_db5
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=postgres
ENV JWT_SECRET=changeme_use_a_32plus_char_secret_in_production
ENV JWT_EXPIRATION=3600000
ENV FILE_UPLOAD_DIR=/app/uploads
VOLUME ["/app/uploads"]
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
