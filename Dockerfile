# Image unique : Angular est compilé puis embarqué dans le jar Spring Boot.
FROM node:22-alpine AS front
WORKDIR /src/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npx ng build

FROM maven:3.9-eclipse-temurin-8 AS back
WORKDIR /src/backend
COPY backend/pom.xml ./
RUN mvn -q -B dependency:go-offline
COPY backend/src ./src
COPY --from=front /src/backend/src/main/resources/static ./src/main/resources/static
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=back /src/backend/target/affectation-voitures.jar app.jar
ENV TZ=Africa/Casablanca \
    APP_DATA_DIR=/app/data \
    JAVA_OPTS="-Xms64m -Xmx256m"
VOLUME /app/data
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
