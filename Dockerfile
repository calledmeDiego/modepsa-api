# Etapa 1: compilar con Maven
FROM maven:3.9-eclipse-temurin-21 AS construccion
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Etapa 2: ejecutar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construccion /app/target/*.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod

# Usa hasta el 75% de la memoria del contenedor
CMD ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
