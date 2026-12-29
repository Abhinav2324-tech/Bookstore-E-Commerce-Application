FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/bookstore-backend-0.1.0-SNAPSHOT.jar app.jar
ENV PORT=10000
ENV JAVA_TOOL_OPTIONS="-Xmx256m -XX:+ExitOnOutOfMemoryError"
EXPOSE 10000
CMD ["sh", "-c", "exec java -jar app.jar --server.port=${PORT}"]
