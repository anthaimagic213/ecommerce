# Giai đoạn 1: Build
FROM maven:3.9.6-amazoncorretto-21 AS build
WORKDIR /app
COPY . .
# Xóa dấu >>> ở đây nhé
RUN mvn clean package -DskipTests

# Giai đoạn 2: Run
FROM amazoncorretto:21-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]