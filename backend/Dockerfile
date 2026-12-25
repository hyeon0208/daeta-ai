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

# Every java below reads these, so the run that fills the cache and the server cannot differ.
ENV JDK_JAVA_OPTIONS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1"

# The server sleeps when nobody visits, so it must wake fast. The first line starts it once without a database and
# keeps what the JVM learned. The second line fails the build when the JVM would not use what was kept.
RUN DATABASE_URL=jdbc:postgresql://build/none DATABASE_USERNAME=none DATABASE_PASSWORD=none \
    java -XX:AOTCacheOutput=app.aot \
      -Dspring.context.exit=onRefresh -Dspring.profiles.active=prod \
      -Dspring.flyway.enabled=false -Dspring.jpa.hibernate.ddl-auto=none \
      -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
      -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
      -jar app.jar \
    && java -XX:AOTMode=on -XX:AOTCache=app.aot -cp app.jar -version

EXPOSE 8080

ENTRYPOINT ["java", "-XX:AOTCache=app.aot", "-jar", "app.jar"]
