FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /build
COPY . .
RUN chmod +x mvnw && ./mvnw -DskipTests package

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
RUN addgroup -S friendfinder && adduser -S friendfinder -G friendfinder \
    && mkdir -p /app/storage \
    && chown -R friendfinder:friendfinder /app
COPY --from=build /build/target/*.jar /app/app.jar
USER friendfinder

ENV SERVER_PORT=8080
ENV MEDIA_STORAGE_DIRECTORY=/app/storage
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
