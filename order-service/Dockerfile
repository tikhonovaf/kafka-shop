# Этап 1: Извлекаем слои из JAR файла
FROM bellsoft/liberica-openjdk-alpine:21 AS builder
WORKDIR application
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=layertools -jar application.jar extract

# Этап 2: Создаем финальный минималистичный образ
FROM bellsoft/liberica-openjre-alpine:21
WORKDIR application

# Добавляем пользователя для безопасности (Senior не запускает от root)
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Копируем слои по отдельности.
# Зависимости (самый тяжелый слой) будут кешироваться Docker-ом.
COPY --from=builder application/dependencies/ ./
COPY --from=builder application/spring-boot-loader/ ./
COPY --from=builder application/snapshot-dependencies/ ./
COPY --from=builder application/application/ ./

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
