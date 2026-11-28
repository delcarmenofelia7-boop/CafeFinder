FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY . .
ENV MAVEN_OPTS="-Xmx256m -XX:MaxMetaspaceSize=128m"
RUN chmod +x mvnw && ./mvnw clean package -DskipTests -B -T 1C
EXPOSE 8080
CMD ["java", "-Xmx256m", "-jar", "target/backend-0.0.1-SNAPSHOT.jar"]