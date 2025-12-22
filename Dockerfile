# 1단계: 빌드 스테이지 (Gradle 빌드 수행)
FROM gradle:8.5-jdk17 AS build
WORKDIR /app
# 소스 코드 복사
COPY . .
# JAR 파일 생성 (테스트 제외)
RUN ./gradlew clean build -x test

# 2단계: 실행 스테이지 (최종 이미지 생성)
FROM eclipse-temurin:17-jdk-slim
WORKDIR /app
# 빌드 스테이지에서 생성된 JAR만 가져옴
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
# t3.large 사양에 맞춰 JVM 메모리 최적화 (1GB 할당)
ENTRYPOINT ["java", "-Xmx1024m", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]