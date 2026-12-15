# One public Java service serves both React assets and /api. Private MySQL separate.
FROM node:22-alpine AS frontend
WORKDIR /web
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/index.html frontend/vite.config.js ./
COPY frontend/src ./src
COPY frontend/public ./public
ENV VITE_AUTH_MODE=cookie VITE_MULTIGYM_ENABLED=true
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /source
COPY backend/pom.xml ./pom.xml
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /web/dist ./src/main/resources/static
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
RUN groupadd --gid 10001 titanforge && useradd --uid 10001 --gid 10001 --no-create-home titanforge
WORKDIR /app
COPY --from=backend /source/target/gym-management-1.0.0.jar app.jar
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=prod,railway
# Starting budget only, not a guarantee that a 512MiB service handles exports/load.
ENTRYPOINT ["java","-XX:MaxRAMPercentage=40","-XX:MaxMetaspaceSize=128m","-XX:ReservedCodeCacheSize=48m","-XX:ActiveProcessorCount=1","-Xss512k","-jar","app.jar"]
