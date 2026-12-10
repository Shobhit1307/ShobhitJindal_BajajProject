FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY backend backend
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
ARG SERVICE
COPY --from=build /src/backend/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xms48m -Xmx192m -Xss512k -XX:ActiveProcessorCount=2 -XX:+UseSerialGC"
ENTRYPOINT ["java","-jar","app.jar"]
