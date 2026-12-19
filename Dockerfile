# Image légère en une seule étape : elle utilise le jar déjà compilé (dist/affectation-voitures.jar).
# Pour tout recompiler dans Docker (Angular + Maven), utiliser Dockerfile.build.
FROM eclipse-temurin:8-jre
WORKDIR /app
COPY dist/affectation-voitures.jar app.jar
ENV TZ=Africa/Casablanca \
    APP_DATA_DIR=/app/data \
    JAVA_OPTS="-Xms64m -Xmx256m"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
