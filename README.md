# 🗓️ SuperPlanningApp

**SuperPlanningApp** — десктопное приложение для планирования и повышения продуктивности, построенное на **JavaFX**.  
Включает Trello-подобные доски, трекер привычек и AI-ассистент на базе **Google Gemini**.

---

## ✨ Возможности

- 🔐 **Регистрация и авторизация** — безопасный вход с хешированием паролей (BCrypt)
- 📋 **Trello-доски** — создание досок, списков и карточек для управления задачами
- 🎯 **Трекер привычек** — отслеживание и формирование полезных привычек
- 🤖 **AI-чат** — встроенный ассистент на основе Google Gemini 2.0 Flash
- 🎨 **Современный UI** — адаптивный интерфейс с JavaFX и ControlsFX

---

## 🛠️ Технологический стек

| Компонент        | Технология                         |
| ---------------- | ---------------------------------- |
| **Язык**         | Java 17                            |
| **UI**           | JavaFX 21, ControlsFX, BootstrapFX |
| **Сборка**       | Maven                              |
| **БД**           | PostgreSQL (Amazon RDS)            |
| **ORM/Pool**     | HikariCP                           |
| **AI**           | Google Gemini API                  |
| **Безопасность** | jBCrypt                            |

---

## 📋 Требования

- **Java 17+** (JDK)
- **Maven 3.8+**
- **PostgreSQL** (локально или облачно)
- **Google Gemini API Key** — [получить здесь](https://aistudio.google.com/apikey)

---

## 🚀 Быстрый старт

### 1. Клонируйте репозиторий

```bash
git clone https://github.com/your-username/SuperPlanningApp.git
cd SuperPlanningApp
```

### 2. Настройте окружение

Скопируйте шаблон переменных окружения и заполните своими значениями:

```bash
cp .env.example .env
```

Откройте `.env` и укажите ваши данные:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=superapp_db
DB_USER=postgres
DB_PASSWORD=your_password

GEMINI_API_KEY=your_gemini_api_key_here
```

### 3. Запустите приложение

```bash
mvn clean javafx:run
```

---

## 📁 Структура проекта

```
SuperPlanningApp/
├── src/main/java/com/example/superplanningapp/
│   ├── HelloApplication.java    # Точка входа
│   ├── LoginScene.java          # Экран авторизации
│   ├── RegisterScene.java       # Экран регистрации
│   ├── MenuScene.java           # Главное меню
│   ├── ChatScene.java           # AI-чат
│   ├── AIService.java           # Интеграция с Gemini API
│   ├── DatabaseConnection.java  # Подключение к БД (HikariCP)
│   ├── User.java                # Модель пользователя
│   ├── UserDAO.java             # DAO для пользователей
│   ├── habits/                  # Модуль трекера привычек
│   │   ├── Habit.java
│   │   ├── HabitDAO.java
│   │   └── HabitTrackerScene.java
│   └── trello/                  # Модуль Trello-досок
│       ├── Board.java
│       ├── Card.java
│       ├── TrelloList.java
│       ├── TrelloDAO.java
│       ├── TrelloBoardScene.java
│       └── TrelloHomeScene.java
├── .env.example                 # Шаблон переменных окружения
├── .gitignore
├── pom.xml                      # Maven конфигурация
└── README.md
```

---

## ⚙️ Переменные окружения

| Переменная       | Описание               | Пример          |
| ---------------- | ---------------------- | --------------- |
| `DB_HOST`        | Хост базы данных       | `localhost`     |
| `DB_PORT`        | Порт базы данных       | `5432`          |
| `DB_NAME`        | Имя базы данных        | `superapp_db`   |
| `DB_USER`        | Пользователь БД        | `postgres`      |
| `DB_PASSWORD`    | Пароль БД              | `your_password` |
| `GEMINI_API_KEY` | Ключ Google Gemini API | `AIzaSy...`     |

---

## 🔒 Безопасность

- Все секреты хранятся в файле `.env`, который **не попадает в репозиторий** (указан в `.gitignore`)
- Пароли пользователей хешируются с помощью **BCrypt**
- Файл `.env.example` содержит шаблон без реальных данных

---

## 📄 Лицензия

Этот проект создан в образовательных целях.
