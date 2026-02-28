FROM maven:3-amazoncorretto-21-alpine AS builder
WORKDIR /app
COPY . .
RUN mvn package -DskipTests

FROM amazoncorretto:21-alpine AS runner
WORKDIR /app
COPY --from=builder /app/target/automate-kicktipp.jar .
CMD ["java", "-jar", "automate-kicktipp.jar"]


