# ============================================================
# Etapa 1: Compilar el WAR con Maven
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copiar el descriptor de Maven primero para aprovechar la caché de Docker
COPY pom.xml .
RUN mvn dependency:get -B || true

# Copiar el código fuente y compilar el WAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# ============================================================
# Etapa 2: Desplegar en Apache Tomcat
# ============================================================
FROM tomcat:10.1-jdk17

# Eliminar la aplicación por defecto de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copiar el WAR compilado y renombrarlo a ROOT.war para servir en /
COPY --from=build /app/target/zelda-oot.war /usr/local/tomcat/webapps/ROOT.war

# Exponer el puerto de Tomcat
EXPOSE 8080

# Iniciar Tomcat
CMD ["catalina.sh", "run"]
