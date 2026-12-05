# Практическая работа 1

Система управления библиотекой на Kotlin, Spring Boot 3.2.12 и Java 17.
Сборка выполняется Maven. Сущности и интерфейсы сервисов соответствуют
первому этапу методички, примеры Java адаптированы к Kotlin.

## Запуск в IntelliJ IDEA

1. Открыть папку проекта и загрузить Maven-зависимости из `pom.xml`.
2. Выбрать JDK 17 в настройках Project SDK.
3. Запустить PostgreSQL через Postgres.app.
4. Открыть `src/main/kotlin/ru/etu/library/LibraryManagementApplication.kt`
   и нажать Run рядом с `fun main`.
5. Дождаться `Started LibraryManagementApplicationKt` в панели Run.
   Кнопка Stop завершает сервер.

В этой конфигурации используется база `library_db` на `localhost:5432`,
пользователь `nikita`. База уже создана на этом компьютере.
Настройки подключения находятся в `src/main/resources/application.properties`.
Для другой установки задать `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
в Environment variables конфигурации Run. Пароль по умолчанию пустой,
это проверено для текущей локальной установки Postgres.app.

## Сборка из терминала

```bash
./mvnw package
java -jar target/library-management-0.0.1-SNAPSHOT.jar
```

Maven Wrapper перенесён из скачанного проекта Spring Initializr
`library-management`. При первом вызове он загружает Maven.

## Проверка базы

В DBeaver создать подключение PostgreSQL к `localhost`, порт `5432`,
база `library_db`, пользователь `nikita`, пароль пустой.
После запуска приложения открыть схему `public` и список таблиц.
Ожидаются `authors`, `books`, `categories`, `loans`, `users`.

В SQL Editor выполнить запросы отдельно.

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

SELECT count(*) AS foreign_keys
FROM pg_constraint
WHERE contype = 'f' AND connamespace = 'public'::regnamespace;
```

Первый запрос возвращает пять таблиц, второй — четыре внешних ключа.
Настройка `ddl-auto=update` сохраняет таблицы и данные после остановки.
Скриншот успешного запуска и скриншот таблиц можно вставить в отчёт.

## Структура

- `entity` содержит `Author`, `Book`, `Category`, `User`, `Loan`, `LoanStatus`.
- `service` содержит интерфейсы `BookService` и `UserService`.
- `controller`, `repository`, `dto`, `config` подготовлены для следующих работ.

В модели включён `CascadeType.ALL` для коллекций по примеру методички.
Поле `password` соответствует примеру. Хеширование будет реализовано
в практической работе по безопасности.

Проверены сборка, запуск веб-сервера с PostgreSQL, запись и чтение сущностей,
связи и каскадные операции. Проверочные записи откатились транзакцией.
Репозитории и реализации сервисов добавляются во второй работе,
HTTP-контроллеры — в третьей.

Для сдачи заполнить ФИО, группу, добавить скриншоты и ссылку на репозиторий
в Word-отчёте.
