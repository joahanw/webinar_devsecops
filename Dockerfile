# Base image resmi Eclipse Temurin (multi-arch: amd64 & arm64), JRE saja (lebih kecil = lebih sedikit CVE)
FROM eclipse-temurin:17-jre

LABEL "author"="Johan"

# Jalankan sebagai non-root (wajib karena Deployment K8s memakai runAsNonRoot)
RUN groupadd --system --gid 10001 app && \
    useradd --system --uid 10001 --gid app --no-create-home app

WORKDIR /app

ARG JAR_FILE=target/*.jar
COPY --chown=app:app ${JAR_FILE} customer-service.jar

USER 10001

EXPOSE 8085

ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","/app/customer-service.jar"]
