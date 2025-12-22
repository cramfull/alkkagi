# 1단계: 빌드 스테이지
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY . .
# Maven 빌드 (테스트 제외)
RUN ./mvnw clean package -DskipTests

# 2단계: 실행 스테이지
FROM eclipse-temurin:17-jdk-slim
WORKDIR /app

# 빌드된 JAR 파일과 APM 에이전트 복사
# Maven은 보통 target 폴더에 생성됩니다.
COPY --from=build /app/target/*.jar app.jar
COPY elastic-apm-agent.jar agent.jar

# 로그 폴더 생성
RUN mkdir logs

EXPOSE 8080

ENTRYPOINT ["java", \
            "-javaagent:/app/agent.jar", \
            "-Xmx1024m", \
            "-Duser.timezone=Asia/Seoul", \
            "-jar", "app.jar"]