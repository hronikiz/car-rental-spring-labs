# Car Rental Spring Project

Учебный Spring-проект по аренде автомобилей, вариант 19. Каждая лабораторная продолжает предыдущую и находится в отдельной папке, чтобы можно было сравнить этапы и сохранить исходные версии.

## Структура репозитория

| Папка | Этап | Отчёт |
|---|---|---|
| `lab1` | Maven, SOLID, ручное DI и Spring Context | [Отчёт](lab1/Report.md) |
| `lab2` | Spring Boot, profiles, properties и auto-configuration | [Отчёт](lab2/Report.md) |
| `lab3` | JDBC, PostgreSQL, JPA и Hibernate | [Отчёт](lab3/Report.md) |
| `lab4` | Transactions и Persistence Context | [Отчёт](lab4/Report.md) |
| `lab5` | JPA relationships и associations | [Отчёт](lab5/Report.md) |
| `car-rental_lab6` | Исходная JPA-модель, сущности и вариант 19 | [Отчёт](car-rental_lab6/Report.md) |
| `car-rental_lab7` | REST API: контроллеры, DTO, Mapper, HTTP-маршруты | [Отчёт](car-rental_lab7/Report.md) |
| `car-rental_lab8` | Jakarta Validation и единая обработка ошибок | [Отчёт](car-rental_lab8/Report.md) |
| `car-rental_lab9` | Spring Security: сессии, роли, CSRF | [Отчёт](car-rental_lab9/Report.md) |

## Предметная область и правила варианта 19

Система управляет клиентами, автомобилями, арендой и дополнительными опциями. Срок аренды — от 1 до 60 дней; на базовую стоимость аренды от 14 дней применяется скидка 12%. Аренда возможна, если автомобиль доступен и нет пересекающейся активной аренды, а водительские права действуют до окончания аренды. Залог зависит от категории машины. Возврат переводит аренду в `COMPLETED`, а автомобиль — в `AVAILABLE`. Удаление аренды не удаляет опции-справочники.

![ER-диаграмма](er-diagram.png)

## Архитектура

```text
HTTP client → Spring MVC Controller → Service → Spring Data Repository → Hibernate/JPA → PostgreSQL
```

Контроллеры работают с DTO и вызывают сервисы. Бизнес-правила и транзакции сосредоточены в сервисах. JPA-сущности не используются как внешний API-контракт.

## Требования

- JDK 21 или совместимый более новый JDK для компиляции с `--release 21`.
- Maven.
- PostgreSQL.

## Настройка и запуск

1. Создайте учебную БД `car_rental` в PostgreSQL.
2. Для локального запуска используются переменные `DB_USERNAME` и `DB_PASSWORD`; по умолчанию это `postgres`/`postgres`. Для другой базы задайте их перед запуском. Пример PowerShell:

   ```powershell
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "ваш-пароль"
   ```

   Параметры подключения также можно изменить в `src/main/resources/application.properties` выбранной лабораторной папки.
3. Откройте нужную папку лабораторной как Maven-проект и запустите:

   ```powershell
   mvn spring-boot:run
   ```

4. Запускайте `http/api.http` в VS Code с расширением REST Client либо используйте свою коллекцию Postman. В VS Code ID клиента, автомобиля и аренды задаются переменными вверху HTTP-файла: сверяйте значения с ответами POST и корректируйте их.

Проверка:

```powershell
mvn clean test
```

## Важное предупреждение о схеме БД

Во всех учебных версиях настроен запуск `schema.sql`, который удаляет и пересоздаёт таблицы при старте. Используйте отдельную учебную базу: данные в ней будут сбрасываться при каждом запуске.

## Security-версия

В `car-rental_lab9` используются демонстрационные пользователи:

| Логин | Пароль | Роль |
|---|---|---|
| `renter` | `renter123` | USER |
| `admin` | `admin123` | ADMIN |

Пароли хранятся в памяти в BCrypt-кодированном виде. Получите CSRF-токен через `GET /api/csrf` и отправляйте его вместе с POST/PUT/DELETE. Эти демонстрационные учётные данные предназначены только для локальной учебной проверки.
