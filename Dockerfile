gigi# 1단계: 빌드 스테이지 - Maven 공식 이미지 사용
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# pom.xml과 소스 코드 복사
COPY pom.xml .
COPY src ./src

# Maven 빌드 (테스트 제외하고 JAR 생성)
RUN mvn clean package -DskipTests

# 2단계: 실행 스테이지 - 올바른 태그 사용
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# 빌드 스테이지에서 생성된 JAR 파일 복사
COPY --from=build /app/target/*.jar app.jar
# 프로젝트 루트에 복사해둔 APM 에이전트 복사
COPY elastic-apm-agent.jar agent.jar

# 로그 폴더 생성
RUN mkdir logs

EXPOSE 8080

ENTRYPOINT ["java", \
            "-javaagent:/app/agent.jar", \
            "-Xmx1024m", \
            "-Duser.timezone=Asia/Seoul", \
            "-jar", "app.jar"]