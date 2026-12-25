FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
# The libraries change less often than the code. In their own layer, Docker can reuse them.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
# The bot does not run as root. It can only write in /data, where the jokes are.
RUN useradd --system app && mkdir /data && chown app /data
COPY --from=build /src/target/*.jar app.jar
USER app
ENV BOT_DATA_DIR=/data
VOLUME /data
EXPOSE 9090
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s \
  CMD curl -fsS http://localhost:9090/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
