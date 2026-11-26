# syntax=docker/dockerfile:1

###############################################################################
# 1. Compilation du frontend Angular
###############################################################################
FROM node:24-bookworm-slim AS frontend
WORKDIR /build
ENV HUSKY=0 \
    NODE_OPTIONS="--max-old-space-size=4096" \
    NG_BUILD_MAX_WORKERS=2
COPY package.json package-lock.json angular.json tsconfig.json tsconfig.app.json tsconfig.spec.json ngsw-config.json ./
RUN npm ci --no-audit --no-fund
COPY src/main/webapp ./src/main/webapp
COPY build-plugins ./build-plugins
RUN npm run webapp:prod

###############################################################################
# 2. Compilation du backend Spring Boot (avec le frontend dans le classpath)
###############################################################################
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /build
ENV MAVEN_OPTS="-Xmx1024m"
COPY pom.xml ./
COPY sonar-project.properties checkstyle.xml ./
COPY src ./src
COPY --from=frontend /build/target/classes/static ./target/classes/static
RUN mvn -B -ntp -Pprod package -DskipTests \
    -Dskip.npm=true -Dskip.installnodenpm=true

###############################################################################
# 3. Image d'execution
###############################################################################
FROM eclipse-temurin:21-jre-noble
WORKDIR /app
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --system --uid 1001 --create-home appuser \
 && mkdir -p /app/target && chown -R appuser:appuser /app
COPY --from=backend /build/target/gestion-ecole-0.0.1-SNAPSHOT.jar /app/app.jar
RUN chown appuser:appuser /app/app.jar
RUN mkdir -p /app/data/attachments && chown -R appuser:appuser /app/data
USER appuser
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC" \
    SERVER_PORT=8080
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=10 \
  CMD curl -fsS http://localhost:8080/management/health || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
