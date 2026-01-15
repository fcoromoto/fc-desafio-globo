# syntax=docker/dockerfile:1.6

############################
# 1) Build stage (Maven)
############################
ARG MAVEN_VERSION=3.9.12
ARG JAVA_VERSION=21

FROM maven:${MAVEN_VERSION}-eclipse-temurin-${JAVA_VERSION} AS build
WORKDIR /workspace

# Copia primeiro o pom.xml para aproveitar cache de dependências
COPY pom.xml ./

# Cache real do Maven (BuildKit) para rebuilds muito mais rápidos
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -DskipTests dependency:go-offline

# Agora copia o código
COPY src ./src

# Permite controlar se roda testes no build
ARG SKIP_TESTS=true

# Build do jar
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -DskipTests=${SKIP_TESTS} clean package

############################
# 2) Runtime stage (JRE)
############################
FROM eclipse-temurin:${JAVA_VERSION}-jre AS runtime
WORKDIR /app

# Usuário não-root (boa prática)
RUN useradd -r -u 10001 appuser
USER appuser

# Copia o jar gerado
COPY --from=build /workspace/target/*.jar /app/app.jar

EXPOSE 8080

# Flags mínimas (bons defaults para container)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

