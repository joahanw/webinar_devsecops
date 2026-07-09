#FROM openjdk:17-jdk-slim
FROM digiotech/doc_signer:jdk17-arm64

LABEL "author"="Johan"

ARG JAR_FILE=target/*.jar

COPY ${JAR_FILE} customer-service.jar

ENTRYPOINT ["java","-jar","customer-service.jar"]

EXPOSE 8085