# Этап сборки
FROM gradle:8.5-jdk17 AS build
WORKDIR /app

# Копируем файлы для сборки
COPY build.gradle settings.gradle ./
COPY src ./src
COPY frontend ./frontend

# Собираем приложение
RUN gradle bootJar --no-daemon

# Этап запуска - Microsoft OpenJDK 17.0.17
FROM mcr.microsoft.com/openjdk/jdk:17-ubuntu
WORKDIR /app

# Копируем jar из этапа сборки
COPY --from=build /app/build/libs/*.jar app.jar

# Создаем непривилегированного пользователя
RUN useradd -m -u 1000 appuser && chown -R appuser:appuser /app
USER appuser

# Открываем порт
EXPOSE 8080

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]
