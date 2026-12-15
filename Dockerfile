FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x gradlew
COPY src src
RUN ./gradlew clean bootJar -x test --no-daemon -Dorg.gradle.jvmargs="-Xmx350m -XX:MaxMetaspaceSize=128m"

# 2단계: 경량 실행 스테이지 (Java 17 프로젝트면 21 -> 17로 변경)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx380m", "-Xms256m", "-XX:+UseContainerSupport", "-Dspring.profiles.active=prod", "-jar", "app.jar"]