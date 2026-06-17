FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S vsms && adduser -S vsms -G vsms
COPY --from=builder /build/target/*.jar app.jar
RUN chown vsms:vsms app.jar
USER vsms
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
