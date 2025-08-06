# 🏦 Bank Cards Management System

REST API для управления банковскими картами с системой безопасности и управления пользователями.

## 🚀 Возможности

### 👤 Пользователи
- **Администратор**: создание, блокировка, активация, удаление карт, управление пользователями
- **Пользователь**: просмотр своих карт, запрос блокировки, переводы между своими картами

### 💳 Банковские карты
- Номер карты (зашифрован, отображается маской: **** **** **** 1234)
- Владелец
- Срок действия
- Статус: Активна, Заблокирована, Истек срок
- Баланс

### 🔐 Безопасность
- Spring Security + JWT аутентификация
- Ролевой доступ (ADMIN, USER)
- Шифрование паролей
- Маскирование номеров карт

## 🛠 Технологии

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Security**
- **Spring Data JPA**
- **PostgreSQL**
- **Liquibase** (миграции БД)
- **JWT** (аутентификация)
- **Swagger/OpenAPI** (документация)
- **Docker Compose**

## 📋 Требования

- Java 17 или выше
- Maven 3.6+
- Docker и Docker Compose
- PostgreSQL (или используйте Docker)

## 🔧 Установка зависимостей

### Установка Java 17

#### Windows:
1. Скачайте OpenJDK 17 с [Adoptium](https://adoptium.net/)
2. Установите и добавьте в PATH
3. Проверьте: `java -version`

#### macOS:
```bash
brew install openjdk@17
```

#### Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

### Установка Maven

#### Windows:
1. Скачайте Maven с [официального сайта](https://maven.apache.org/download.cgi)
2. Распакуйте в папку (например, `C:\Program Files\Apache\maven`)
3. Добавьте в PATH: `C:\Program Files\Apache\maven\bin`
4. Проверьте: `mvn -version`

#### macOS:
```bash
brew install maven
```

#### Linux (Ubuntu/Debian):
```bash
sudo apt install maven
```

### Установка Docker

Скачайте и установите Docker Desktop с [официального сайта](https://www.docker.com/products/docker-desktop/)

## 🚀 Быстрый старт

### 1. Запуск базы данных

```bash
docker-compose up -d
```

### 2. Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

### 3. Документация API

Swagger UI: http://localhost:8080/api/swagger-ui.html

## 👥 Тестовые пользователи

### Администратор
- **Логин**: `admin`
- **Пароль**: `password`
- **Роль**: ADMIN

### Пользователи
- **Логин**: `user1`
- **Пароль**: `password`
- **Роль**: USER

- **Логин**: `user2`
- **Пароль**: `password`
- **Роль**: USER

## 🔑 Аутентификация

### 1. Получение JWT токена

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'
```

### 2. Использование токена

```bash
curl -X GET http://localhost:8080/api/cards \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📚 API Endpoints

### Аутентификация
- `POST /api/auth/login` - Вход в систему
- `POST /api/auth/register` - Регистрация пользователя

### Банковские карты
- `GET /api/cards` - Получить все карты (ADMIN)
- `POST /api/cards` - Создать карту (ADMIN)
- `GET /api/cards/{id}` - Получить карту по ID
- `GET /api/cards/user/{userId}` - Получить карты пользователя
- `PUT /api/cards/{id}/block` - Заблокировать карту
- `PUT /api/cards/{id}/activate` - Активировать карту
- `DELETE /api/cards/{id}` - Удалить карту (ADMIN)

### Транзакции
- `POST /api/transactions/transfer` - Перевод между картами
- `GET /api/transactions/user/{userId}` - Получить транзакции пользователя
- `GET /api/transactions/card/{cardId}` - Получить транзакции карты
- `GET /api/transactions/{id}` - Получить транзакцию по ID

## 🗄 База данных

### Структура
- **users** - Пользователи системы
- **bank_cards** - Банковские карты
- **transactions** - Транзакции между картами

### Миграции
Миграции выполняются автоматически при запуске приложения через Liquibase.

## 🧪 Тестирование

### Запуск тестов
```bash
mvn test
```

### Тестовые данные
В базе данных автоматически создаются тестовые пользователи и карты.

## 🔧 Конфигурация

Основные настройки в `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bank_cards_db
    username: postgres
    password: password

jwt:
  secret: your-secret-key
  expiration: 86400000 # 24 часа

server:
  port: 8080
```

## 📦 Сборка

```bash
mvn clean package
```

JAR файл будет создан в `target/bank-cards-1.0.0.jar`

## 🐳 Docker

### Сборка образа
```bash
docker build -t bank-cards .
```

### Запуск
```bash
docker run -p 8080:8080 bank-cards
```

## 🔒 Безопасность

- Все пароли хешируются с помощью BCrypt
- JWT токены имеют ограниченное время жизни
- Номера карт маскируются в ответах API
- Ролевой доступ к ресурсам
- Валидация входных данных

## 📝 Логирование

Логи приложения доступны в консоли с уровнем DEBUG для пакета `com.example.bankcards`.

## 🤝 Вклад в проект

1. Форкните репозиторий
2. Создайте ветку для новой функции
3. Внесите изменения
4. Создайте Pull Request

## 📄 Лицензия

MIT License

## 📞 Поддержка

По вопросам обращайтесь: support@bank.com
