# Отчёт — лабораторная работа 3: от JDBC к JPA/Hibernate

## Цель и окружение
Провести одну операцию сохранения/чтения заказа через PostgreSQL сначала с ручным JDBC mapping, затем через JPA/Hibernate. Сравнить SQL и объектное отображение. Проект использует Docker Compose, Spring Boot, JdbcTemplate и EntityManager.

## Модель и схема
`docker-compose.yml` запускает PostgreSQL 18 на host port 5433 с Compose volume `orders_pg18_data` (Docker создаёт volume с префиксом проекта, обычно `lab3_orders_pg18_data`). `schema.sql` создаёт `orders` с ID, email, phone и total и оставляет демонстрационную строку 201 при повторном старте. Изменение схемы Hibernate не генерирует: `ddl-auto=validate`.

`OrderStore` задаёт контракт `save/findById`. `JdbcOrderStore` под profile `jdbc` исполняет SQL через `JdbcTemplate`; mapper в `RowMapper` преобразует `ResultSet` в record `Order`. `JpaOrderStore` под profile `jpa` открывает `EntityManager`, выполняет `merge` в транзакции и закрывает контекст. `OrderEntity` отображает таблицу `orders`. Runner записывает id 202 и читает id 201 и 202.

## Запуск и эксперименты

```powershell
docker compose up -d
docker compose ps
docker compose exec postgres psql -U orders -d orders
mvn clean package
java -jar target/lesson-03-jdbc-jpa-1.0.0.jar --spring.profiles.active=jdbc
java -jar target/lesson-03-jdbc-jpa-1.0.0.jar --spring.profiles.active=jpa
```

В psql вручную выполнить `SELECT * FROM orders`; перед повтором очистить demo id 202, если нужно наблюдать INSERT без конфликта. Сопоставить ручной SQL JDBC с SQL Hibernate. Для `ddl-auto=validate` временно указать неверное `@Table`, увидеть ошибку старта и вернуть `orders`. Перезапустить приложение, затем контейнер без удаления volume и снова проверить строку; `docker compose down -v` удаляет volume и данные.

## Цепочка данных

```text
Runner → OrderStore → JdbcTemplate/JPA EntityManager → JDBC driver → PostgreSQL
                                  ↘ JDBC ResultSet mapping / Hibernate ORM mapping
```

## Контрольные вопросы и ответы
- **Что происходит с объектом в heap и строкой в PostgreSQL после остановки приложения?** Объект исчезает вместе с JVM, а строка остаётся в базе на диске.
- **Чем JDBC отличается от JPA/Hibernate?** В JDBC разработчик пишет SQL и вручную отображает `ResultSet`; JPA описывает ORM-контракт через Entity, а Hibernate генерирует SQL как реализация JPA.
- **Что такое `ddl-auto=validate`?** Hibernate сверяет маппинг Entity со схемой БД и завершает запуск ошибкой при несовпадении; сам схему он не меняет.
- **Как связаны `EntityManager` и транзакция?** EntityManager управляет Persistence Context, а транзакция задаёт атомарную границу фиксации или отката изменений.
- **Что сохраняет named volume?** Данные PostgreSQL переживают удаление контейнера; `docker compose down -v` дополнительно удаляет Compose volume.

## Результаты
`mvn clean package` прошла на JDK 25 с target Java 21. Контейнер PostgreSQL 18 запущен на порту 5433 с volume `lab3_orders_pg18_data`. Через psql вручную созданы `orders`, строка 201 вставлена и прочитана. Профили `jdbc` и `jpa` успешно сохранили/прочитали order 202; Hibernate показал SELECT. После `docker compose down` без `-v` и повторного `up -d` строки 201 и 202 сохранились. Временная замена `@Table(name="orders")` на `orders_wrong` при `ddl-auto=validate` дала ожидаемую ошибку `missing table [orders_wrong]`; mapping восстановлен, чистая сборка после восстановления прошла.
