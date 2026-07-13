FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S escola && adduser -S escola -G escola \
    && mkdir -p /data \
    && chown -R escola:escola /app /data

COPY target/escola-*.jar app.jar

USER escola

ENV DB_URL=jdbc:h2:file:/data/escola \
    PORT=8080

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -qO- http://127.0.0.1:${PORT}/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
