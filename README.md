# QA Login Practice App

QA Login Practice App — это учебное приложение для практики тестирования логина и REST API.

## Run (local only)

Запуск через Docker Compose:

```bash
docker compose build
docker compose up
```

Откройте приложение в браузере:

```text
http://localhost:5000
```

Примечание: внутри контейнера приложение запускается через `waitress` на порту `80`,
поэтому в `docker-compose.yml` используется проброс порта `5000:80`.

## Возможности

### 1. UI: страница логина

Приложение содержит страницу логина и страницу с деталями пользователя после входа.

На странице входа:
- поле логина с `id="username"`
- поле пароля
- кнопка входа с классом `loginClass`

На странице пользователя отображаются:
- username
- имя и фамилия
- должность
- возраст
- баланс
- признак администратора
- описание
- статус блокировки
- кнопка выхода

### 2. REST API для работы с пользователями

API поддерживает создание, получение, обновление и удаление пользователей.

Базовый URL для локального запуска:

```text
http://127.0.0.1:5000
```

Доступ к `/api/*` выполняется с API-ключом в query-параметре:

```text
API_KEY=QASCHOOL
```

---

## Пример для Postman: создание пользователя (POST)

### Endpoint

```http
POST http://127.0.0.1:5000/api/users?API_KEY=QASCHOOL
```

### Настройка в Postman

- Method: `POST`
- URL: `http://127.0.0.1:5000/api/users?API_KEY=QASCHOOL`
- Headers:
  - `Content-Type: application/json`
- Body → `raw` → `JSON`:

```json
{
  "admin": true,
  "age": 40,
  "balance": 50.00,
  "description": "Лучший тестер в мире",
  "jobtitle": "Тестировщик",
  "name": "Автоматизатор Тестович",
  "password": "password123",
  "user_locked": false,
  "username": "testuser2"
}
```

Ожидаемый ответ при успешном создании:

- HTTP `201 Created`
- Body:

```json
{
  "message": "New user created."
}
```

Если пользователь с таким `username` уже существует:

- HTTP `400 Bad Request`
- Body:

```json
{
  "message": "User already exists."
}
```

---

## Другие эндпоинты API и что по ним можно получить

### 1) Получить данные пользователя

```http
GET /api/users/<username>?API_KEY=QASCHOOL
```

Пример:

```bash
curl "http://127.0.0.1:5000/api/users/testuser2?API_KEY=QASCHOOL"
```

Что возвращает:
- `username`
- `name`
- `jobtitle`
- `age`
- `description`
- `balance`
- `user_locked`
- `admin`

Успешный ответ: HTTP `200 OK`.

---

### 2) Обновить пользователя

```http
PUT /api/users/<username>?API_KEY=QASCHOOL
```

Пример (частичное обновление):

```bash
curl -X PUT "http://127.0.0.1:5000/api/users/testuser2?API_KEY=QASCHOOL" \
  -H "Content-Type: application/json" \
  -d '{
    "jobtitle": "Senior QA Automation Engineer",
    "balance": 150.75,
    "user_locked": true
  }'
```

Успешный ответ: HTTP `200 OK` и сообщение:

```json
{
  "message": "User updated."
}
```

---

### 3) Удалить пользователя

```http
DELETE /api/users/<username>?API_KEY=QASCHOOL
```

Пример:

```bash
curl -X DELETE "http://127.0.0.1:5000/api/users/testuser2?API_KEY=QASCHOOL"
```

Успешный ответ: HTTP `200 OK` и сообщение:

```json
{
  "message": "User deleted."
}
```

---

### 4) Swagger-спека API

```http
GET /api/spec
```

Пример:

```bash
curl "http://127.0.0.1:5000/api/spec"
```

Что можно найти:
- описание API
- доступные методы и параметры
- схемы входных/выходных данных
- требования по API-ключу

---

### 5) Веб-документация

```http
GET /docs
```

Открывает HTML-страницу с документацией внутри приложения.

---

### 6) Проверка здоровья сервиса

```http
GET /health
```

Пример:

```bash
curl "http://127.0.0.1:5000/health"
```

Ожидаемый ответ:

```json
{
  "status": "OK"
}
```

---

## Типичные ошибки

- `401 Unauthorized` — API key не передан или передан неверно.
- `404 Not Found` — пользователь не найден.
- `403 Forbidden` — попытка изменить/удалить readonly-пользователя.

## Поля пользователя

Основные поля пользователя:
- `username` (уникальное)
- `password`
- `name`
- `jobtitle`
- `age`
- `description`
- `balance`
- `admin`
- `user_locked`
