FROM gradle:9.5.1-jdk25 AS build

WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY settings.gradle.kts build.gradle.kts ./
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

COPY src src
RUN ./gradlew bootJar --no-daemon

RUN cp build/libs/*.jar app.jar && java -Djarmode=tools -jar app.jar extract --destination build/app

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /workspace/build/app/ ./

# The server sleeps when nobody visits, so it must wake fast. This starts it once without a database and keeps what
# the JVM learned. The options and the class path must be the same as in ENTRYPOINT, or the cache is not used.
RUN DATABASE_URL=jdbc:postgresql://build/none DATABASE_USERNAME=none DATABASE_PASSWORD=none \
    java -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:AOTCacheOutput=app.aot \
      -Dspring.context.exit=onRefresh -Dspring.profiles.active=prod \
      -Dspring.flyway.enabled=false -Dspring.jpa.hibernate.ddl-auto=none \
      -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
      -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
      -jar app.jar \
    && test -s app.aot

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-XX:AOTCache=app.aot", "-jar", "app.jar"]
