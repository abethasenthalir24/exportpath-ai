# ---- Stage 1: Build executable JAR ----
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copy Maven wrapper and pom first so dependencies are cached across code changes
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B dependency:go-offline

# Copy source and build JAR (run unit tests during image build? skip here or run in CI; keeping -DskipTests for fast deploys)
COPY src src
RUN ./mvnw -B -DskipTests package

# ---- Stage 2: Minimal runtime image ----
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Create non-root user and writable SQLite directory
RUN addgroup -S appgroup && adduser -S appuser -G appgroup \
    && mkdir -p /app/data \
    && chown -R appuser:appgroup /app

COPY --from=build /app/target/*.jar /app/app.jar
RUN chown appuser:appgroup /app/app.jar

USER appuser

ENV PORT=8080
ENV SQLITE_DB_PATH=/app/data/exportpath.db
ENV FRONTEND_URL=http://localhost:5173
ENV GEMINI_MODEL=gemini-3.5-flash-lite

EXPOSE 8080

# Use exec form via sh so $PORT expands properly on platforms like Render/Railway
ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT} -jar /app/app.jar"]
