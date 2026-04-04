FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B -q
COPY src ./src
ENV MAVEN_OPTS="-Xmx256m -Xms128m"
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/finance-dashboard-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Xmx256m -Xms128m -Dspring.profiles.active=prod -Dserver.port=${PORT:-8080} -jar app.jar"]