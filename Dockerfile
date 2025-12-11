# --------------------------------------------------------
# Byggsteg: bygger projektet med Gradle
# --------------------------------------------------------
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Kopiera hela projektet
COPY . .

# Bygg jar-filen
RUN ./gradlew bootJar --no-daemon


# --------------------------------------------------------
# Kör-steg: liten image som bara kör appen
# --------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Kopiera jar-filen från byggsteget
COPY --from=build /app/build/libs/*.jar app.jar

# Öppna port 8080 i containern
EXPOSE 8080

# Starta Spring Boot-applikationen
ENTRYPOINT ["java","-jar","app.jar"]
