# syntax=docker/dockerfile:1

# Tahap build selalu berjalan di arsitektur mesin build (JAR tidak bergantung arsitektur),
# sehingga build multi-arch tidak perlu menjalankan Gradle lewat emulasi QEMU.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon dependencies > /dev/null 2>&1 || true
COPY src src
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon bootJar -x test \
    && mkdir -p build/extracted \
    && java -Djarmode=tools -jar build/libs/customer-api-*.jar extract --layers --launcher --destination build/extracted

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system --gid 1001 spring && useradd --system --uid 1001 --gid spring spring
# Layer dipisah (dependencies -> aplikasi) agar push/pull berikutnya hanya mengirim layer yang berubah.
COPY --from=build /workspace/build/extracted/dependencies/ ./
COPY --from=build /workspace/build/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/build/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/build/extracted/application/ ./
USER spring
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
