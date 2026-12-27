# 1. stopnja: gradnja aplikacije z JDK in Mavenom
# različica Mavena je enaka kot v .mvn/wrapper/maven-wrapper.properties
FROM maven:3.9.16-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
# predpomnilnik ohrani prenesene odvisnosti med gradnjami; testi tečejo v CI
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests

# 2. stopnja: izvajanje, v končni sliki sta le JRE in zgrajena aplikacija
FROM eclipse-temurin:25-jre
WORKDIR /app
# vsaka mapa je svoja plast; od redkeje do pogosteje spremenjene
COPY --from=build /src/poti-api/target/quarkus-app/lib/ lib/
COPY --from=build /src/poti-api/target/quarkus-app/*.jar ./
COPY --from=build /src/poti-api/target/quarkus-app/quarkus/ quarkus/
COPY --from=build /src/poti-api/target/quarkus-app/app/ app/
EXPOSE 8080
# aplikacija ne teče kot root
USER 1001
# oblika exec: Java je PID 1 in ob ustavitvi prejme SIGTERM
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "quarkus-run.jar"]
