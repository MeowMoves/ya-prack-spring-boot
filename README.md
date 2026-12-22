# Blog Backend

Бэкенд-приложение для блога, реализованное на **Spring Framework 6.1 без Spring Boot**\
Проект использует Gradle Multi-Project и собирается в WAR-архив для деплоя в сервлет-контейнер

## Стек
* **Java 21** 
* **Spring Framework 6.1**
* **Jakarta**
* **H2 Database**
* **Gradle**
* **MapStruct**
* **Lombok**

## Тестирование
* **JUnit 5** 
* **Mockito**
* **Spring Test**
* **Jayway JsonPath**

## Структура проекта
* `web/blog-rest` — слой контроллеров, конфигурация Spring MVC, CORS и фильтры. Собирается в WAR
* `service-api/int-bus-blog-service-api` — интерфейсы фасада и DTO
* `service-impl/int-bus-blog-service` — реализация фасада
* `service-api/blog-service-api` — интерфейсы сервисов и DTO бизнес-логики
* `service-impl/blog-service` — реализация бизнес-логики и доступа к данным

---

## Сборка проекта

Для сборки используется **Gradle Wrapper**, который уже включен в проект

1. Откройте терминал в корневой папке проекта (где находится `settings.gradle`)
2. Выполните команду для полной сборки:
```bash
  ./gradlew clean build
```
## Запуск тестов

Тесты используют H2 в памяти, отдельная база данных и Tomcat не нужны

```bash
# все тесты
  ./gradlew test

# тесты сервиса и DAO
  ./gradlew :service-impl:blog-service:test

# MVC-тесты контроллера
  ./gradlew :web:blog-rest:test

# только тесты DAO
  ./gradlew :service-impl:blog-service:test --tests "org.example.dao.*"

# один тестовый класс
  ./gradlew :web:blog-rest:test --tests "org.example.BlogControllerIntegrationTest"
```


## Деплой в сервлет-контейнер
* Приложение собирается в WAR и требует Tomcat 10+, запущенный на Java 21

### 1. Соберите WAR
```bash
  ./gradlew clean :web:blog-rest:war
```

Архив появится здесь: `web/blog-rest/build/libs/blog-rest.war`.

### 2. Разверните как корневое приложение

Чтобы API был доступен по `/api/posts`, архив должен называться `ROOT.war`\
Если скопировать его под именем `blog-rest.war`, адрес станет `/blog-rest/api/posts`

Остановите Tomcat. Следующие команды удаляют приложение, которое сейчас развёрнуто в корне (по умолчанию это стартовая страница Tomcat)\
Если оно нужно, сначала сохраните копию:

Linux / macOS (`CATALINA_HOME` — папка Tomcat):
```bash
  rm -rf "$CATALINA_HOME/webapps/ROOT" "$CATALINA_HOME/webapps/ROOT.war"
  cp web/blog-rest/build/libs/blog-rest.war "$CATALINA_HOME/webapps/ROOT.war"
  "$CATALINA_HOME/bin/startup.sh"
```

Windows (PowerShell):
```powershell
  Remove-Item -Recurse -Force "$env:CATALINA_HOME\webapps\ROOT", "$env:CATALINA_HOME\webapps\ROOT.war" -ErrorAction SilentlyContinue
  Copy-Item web\blog-rest\build\libs\blog-rest.war "$env:CATALINA_HOME\webapps\ROOT.war"
  & "$env:CATALINA_HOME\bin\startup.bat"
```

### 3. Проверьте доступонсть сервиса
```bash
  curl "http://localhost:8080/api/posts?search=&pageNumber=1&pageSize=5"
```

Ожидается ответ `200` с JSON. База данных H2 хранится в памяти, поэтому после перезапуска Tomcat данные пропадают

## API
* Бэкенд предоставляет REST API: `http://localhost:8080/api/posts`

### Примеры запросов (cURL)

**1. Получить список постов (с пагинацией и поиском):**
```bash
  curl "http://localhost:8080/api/posts?search=&pageNumber=1&pageSize=5"
```

**2. Создать пост:**
```bash
  curl -X POST "http://localhost:8080/api/posts" \
     -H "Content-Type: application/json" \
     -d '{"title": "Мой пост", "text": "Текст поста...", "tags": ["java", "spring"]}'
```
**3. Получить пост по ID:**
```bash
  curl "http://localhost:8080/api/posts/1"
```

**4. Поставить лайк:**
```bash
  curl -X POST "http://localhost:8080/api/posts/1/likes"
```

**5. Добавить комментарий:**
```bash
  curl -X POST "http://localhost:8080/api/posts/1/comments" \
     -H "Content-Type: application/json" \
     -d '{"text": "Отличный пост!", "postId": 1}'
```