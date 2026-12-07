# Практические работы 1 и 2

Система управления библиотекой на Kotlin, Spring Boot 3.2.12 и Java 17.
Сборка выполняется Maven. В проекте реализованы сущности, репозитории
Spring Data JPA, сервисы и загрузчик учебных данных. Примеры Java
из методичек адаптированы к Kotlin.

## Запуск в IntelliJ IDEA

1. Открыть папку проекта и загрузить Maven-зависимости из `pom.xml`.
2. Выбрать JDK 17 в настройках Project SDK.
3. Запустить PostgreSQL через Postgres.app.
4. Открыть `src/main/kotlin/ru/etu/library/LibraryManagementApplication.kt`
   и нажать Run рядом с `fun main`.
5. Дождаться `Started LibraryManagementApplicationKt` в панели Run.
   Кнопка Stop завершает сервер.

Во второй работе журнал также содержит `Found 5 JPA repository interfaces`
и `Тестовые данные загружены успешно!`.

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
- `repository` содержит пять интерфейсов, наследующих `JpaRepository`.
- `service` содержит интерфейсы `BookService` и `UserService`,
  `service/impl` — их реализации с транзакциями.
- `config/DataLoader` загружает учебные данные при запуске.
- `controller` и `dto` подготовлены для третьей работы.

В модели включён `CascadeType.ALL` для коллекций по примеру методички.
Поле `password` соответствует примеру. Хеширование будет реализовано
в практической работе по безопасности.

## Проверка второй работы

После запуска DataLoader создаёт три категории, двух авторов, две книги
и двух пользователей по примеру методички. При повторном запуске он находит
существующие записи и добавляет только отсутствующие. Загрузка выполняется
в одной транзакции с блокировкой PostgreSQL на время инициализации.
Для запуска без учебных данных задать `app.demo-data.enabled=false`
в параметрах приложения.

В DBeaver обновить подключение `library_db`. Двойным щелчком открыть `books`
и выбрать вкладку «Данные». Ожидаются «Война и мир» и «Евгений Онегин».
В `authors` находятся Лев Толстой и Александр Пушкин,
в `categories` — три категории, в `users` — два учебных пользователя.

В SQL Editor выполнить запросы отдельно.

```sql
SELECT b.id, b.title, b.isbn, b.available_copies,
       a.first_name, a.last_name, c.name AS category
FROM books b
JOIN authors a ON a.id = b.author_id
JOIN categories c ON c.id = b.category_id
ORDER BY b.id;

SELECT title FROM books WHERE lower(title) LIKE '%война%';

SELECT title, available_copies FROM books WHERE available_copies > 0;

SELECT 'authors' AS entity, count(*) AS total FROM authors
UNION ALL SELECT 'categories', count(*) FROM categories
UNION ALL SELECT 'books', count(*) FROM books
UNION ALL SELECT 'users', count(*) FROM users
UNION ALL SELECT 'loans', count(*) FROM loans;
```

Сохранить скриншот журнала запуска с пятью репозиториями и сообщением
загрузчика, затем скриншот результата первого запроса с книгами и авторами.
Перезапустить приложение и повторить последний запрос. В текущей учебной
базе останется 2 автора, 3 категории, 2 книги, 2 пользователя и 0 выдач.

Запросы поиска просроченных книг и выдач выполнены через сущность Loan.
Это учитывает структуру модели первой работы. Для одной книги результат
findOverdueBooks содержит одну запись даже при нескольких просроченных выдачах.

Проверены CRUD-операции сервисов, все поисковые запросы репозиториев и
повторная загрузка. Дополнительные проверочные записи откатились транзакцией.
HTTP-контроллеры добавляются в третьей работе.

Для сдачи заполнить ФИО, группу, добавить скриншоты и ссылку на репозиторий
в Word-отчёте.
