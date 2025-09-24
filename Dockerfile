# ---- STAGE 1: build with Gradle ----
FROM gradle:8.8-jdk17-alpine AS builder
WORKDIR /workspace

# Copiar los archivos de gradle (aprovechar cache)
COPY build.gradle settings.gradle gradlew ./
COPY gradle ./gradle

# Descargar dependencias
RUN ./gradlew dependencies --no-daemon || return 0

# Copiar el código fuente
COPY src ./src

# Construir la app (sin tests para acelerar build)
RUN ./gradlew clean build -x test --no-daemon

# ---- STAGE 2: runtime ----
FROM eclipse-temurin:17-jre-jammy

# Crear usuario no-root
ARG APP_USER=appuser
RUN groupadd -r $APP_USER && useradd -r -g $APP_USER $APP_USER

WORKDIR /app

# Copiar el jar desde el stage anterior (ajusta si tu artefacto cambia de nombre)
COPY --from=builder /workspace/build/libs/*.jar app.jar

# Exponer puerto
EXPOSE 8080

# Variables de entorno
ENV JAVA_OPTS="-Xms256m -Xmx512m -Dspring.profiles.active=prod"

# Dar permisos y cambiar de usuario
RUN chown $APP_USER:$APP_USER /app/app.jar
USER $APP_USER

# Arranque
ENTRYPOINT exec java $JAVA_OPTS -jar /app/app.jar
