# Dockerfile - commande-service
# L'enonce demandait openjdk:17-jdk-slim, mais ce tag n'est plus disponible
# sur Docker Hub (depot openjdk deprecie). On utilise son successeur officiel
# et equivalent : eclipse-temurin:17-jdk-jammy (meme JDK 17).
FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Copier le JAR genere par Maven vers /app.jar
COPY target/*.jar /app.jar

# Exposer le port du service
EXPOSE 8082

# Demarrer l'application
ENTRYPOINT ["java", "-jar", "/app.jar"]
