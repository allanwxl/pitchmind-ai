FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY platform-common/pom.xml platform-common/pom.xml
COPY platform-auth/pom.xml platform-auth/pom.xml
COPY platform-system/pom.xml platform-system/pom.xml
COPY platform-match/pom.xml platform-match/pom.xml
COPY platform-odds/pom.xml platform-odds/pom.xml
COPY platform-ai/pom.xml platform-ai/pom.xml
COPY platform-report/pom.xml platform-report/pom.xml
COPY platform-crawler/pom.xml platform-crawler/pom.xml
COPY platform-admin/pom.xml platform-admin/pom.xml
COPY platform-api/pom.xml platform-api/pom.xml
COPY platform-boot/pom.xml platform-boot/pom.xml
RUN mvn -q -DskipTests dependency:go-offline

COPY . .
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app
ENV JAVA_OPTS=""
COPY --from=build /workspace/platform-boot/target/platform-boot-*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

