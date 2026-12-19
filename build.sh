#!/usr/bin/env sh
# Construit le jar complet (Angular + Spring Boot) : backend/target/affectation-voitures.jar
set -e
cd "$(dirname "$0")/frontend"
npm ci --no-audit --no-fund
npx ng build
cd ../backend
mvn -B -DskipTests package
mkdir -p ../dist && cp target/affectation-voitures.jar ../dist/
echo
echo "Jar prêt : backend/target/affectation-voitures.jar"
echo "Lancement : java -jar backend/target/affectation-voitures.jar"
