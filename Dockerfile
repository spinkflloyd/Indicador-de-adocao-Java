FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# TieredStopAtLevel=1 usa só o compilador rápido do JIT: sobe mais depressa e gasta menos memória (o site tem pouco tráfego).
ENV JAVA_TOOL_OPTIONS="-Xmx256m -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1 -Xshare:auto"
ENTRYPOINT ["java", "-jar", "app.jar"]
