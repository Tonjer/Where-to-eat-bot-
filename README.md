# Where-to-eat-bot 🍽️

Telegram-бот «Где поесть?» на Java: помогает выбрать ресторан по кухне, блюдам и среднему чеку, а также собирать и модерировать отзывы о ресторанах.

## Возможности

- **Поиск и фильтрация ресторанов** — комбинация фильтров:
    - по кухне (`CuisineFilter`);
    - по блюдам (`DishFilter`);
    - по среднему чеку (`PriceFilter`);
    - композиция фильтров через `CompositeFilter`.
- **Отзывы**: пользователи оставляют отзывы, администраторы модерируют их (принять / отклонить).
- **Два режима хранения данных**:
    - Hibernate + PostgreSQL (`HibernateRestaurantRepository`, `HibernateReviewRepository`);
    - файловые репозитории с JSON (`InFileRestaurantRepository`, `InFileReviewRepository`).
- **Миграция данных**: загрузка `restaurant.json` в базу классами `RestaurantMigration` и `ReviewMigration`.
- **Интернационализация**: русский и английский языки, переключение командой `/language` (`ResourceBundle`, пакет `i18n`).
- **Логирование**: SLF4J + slf4j-simple (`simplelogger.properties`).

## Команды бота

| Команда | Описание |
|---|---|
| `/start` | Запустить бота |
| `/help` | Справка |
| `/all` | Все рестораны |
| `/filters` | Меню фильтров |
| `/cuisine` | Выбрать кухню |
| `/dish` | Выбрать блюдо |
| `/price` | Выбрать средний чек |
| `/search` | Найти рестораны |
| `/reviews` | Отзывы о ресторане |
| `/write_review` | Написать отзыв |
| `/reset` | Сбросить фильтры |
| `/cancel` | Отменить выбор |
| `/admin` | Панель администратора |
| `/language` | Изменить язык |

## Архитектура

```
bot.wheretoeat
├── telegram     — Telegram-бот (long polling), обработчики команд, сессии пользователей
├── service      — бизнес-логика (RestaurantService, ReviewService, команды Command)
├── filter       — фильтры ресторанов (кухня, блюда, цена, композиция)
├── repository   — интерфейсы и реализации (Hibernate/PostgreSQL, файлы JSON)
├── model        — сущности (Restaurant, Review, ReviewStatus)
├── config       — настройка Hibernate (HibernateUtil)
├── migration    — загрузка данных из JSON в БД
├── i18n         — локализация (ru/en)
└── util         — вспомогательные утилиты
```

## Требования

- JDK 25
- Maven
- PostgreSQL (для режима с базой данных)
- Токен Telegram-бота (@BotFather)

## Переменные окружения

| Переменная | Описание |
|---|---|
| `Telegram_Bot_Token` | Токен Telegram-бота, выданный @BotFather |
| `TELEGRAM_ADMIN_IDS` | ID ровно двух администраторов через запятую (например, `123456,654321`) |
| `DB_URL` | JDBC-URL базы данных PostgreSQL |
| `DB_USERNAME` | Пользователь БД |
| `DB_PASSWORD` | Пароль БД |

## Сборка и запуск

```bash
mvn clean package
java -jar target/Where-to-eat-bot-1.0-SNAPSHOT.jar
```

Или запустите класс `bot.wheretoeat.telegram.TelegramMain` напрямую из вашей IDE, предварительно задав переменные окружения.

Для загрузки данных о ресторанах и отзывах в базу один раз выполните классы `bot.wheretoeat.migration.RestaurantMigration` и `bot.wheretoeat.migration.ReviewMigration`.

## Тесты

Проект покрыт модульными тестами (JUnit 5): фильтры, парсинг команд, ответы бота, сессии пользователей.

```bash
mvn test
```

## Технологии

Java 25 · TelegramBots 6.9 · Hibernate 6.6 · PostgreSQL · Jackson · SLF4J · JUnit 5 · Maven

## Авторы

Студенты 2 курса направления «Компьютерная безопасность», Математико-механический факультет:

- Калиниченко Богдан Андреевич
- Кулаков Александр Максимович
