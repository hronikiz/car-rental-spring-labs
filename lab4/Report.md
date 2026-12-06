# Отчёт — лабораторная работа 4: Transactions и Persistence Context

## Цель
На одной Entity наблюдать состояния new/managed/detached/removed, транзакции, identity map (first-level cache), dirty checking, `clear`, `detach`, `merge`, `flush` и batch-паттерн. Используется PostgreSQL из Compose и profile `jpa`.

## Реализация
`PersistenceContextDemo` запускает эксперименты с `EntityManagerFactory`. До начала должен существовать order id=201; schema создаёт его при первом старте. Для изоляции выключен обычный demo runner.

| Эксперимент | Операция | Что наблюдать |
|---|---|---|
| Повторный find | два `find(OrderEntity.class,201L)` в одном EM | одинаковая ссылка, один SELECT |
| clear | `clear()` и повторный find | первая ссылка detached, новый managed object и новый SELECT |
| Dirty checking | изменить total managed Entity и commit | UPDATE без вызова save/merge |
| detach | `detach(order)`, изменить total, commit | изменение Java-объекта не синхронизируется |
| merge | изменить detached объект, `merge` в другом EM | merge возвращает managed-копию; исходный объект остаётся detached |
| flush + rollback | изменить total, flush, rollback | SQL может быть отправлен, но итоговое состояние БД прежнее |
| batch | persist группы, периодически flush/clear | ограничение размера Persistence Context; объекты после clear detached |

## Запуск

```powershell
docker compose up -d
mvn clean package
java -jar target/lesson-04-persistence-context-1.0.0.jar --spring.profiles.active=jpa
```

После демонстрации проверить `SELECT total FROM orders WHERE id=201` в psql. Зафиксировать для каждого опыта: начальное состояние, вызов, конечное состояние, SQL. В batch-фрагменте показан flush/clear каждые два объекта; для повторного запуска очистить ранее добавленные demo id 210–214 либо изменить диапазон ID.

## Контрольные вопросы и ответы
- **Что такое Persistence Context?** Контекст одного EntityManager, который отслеживает загруженные и созданные Entity; это не глобальный кэш приложения.
- **Чем `flush` отличается от commit?** `flush` синхронизирует изменения с БД внутри незавершённой транзакции; commit фиксирует транзакцию, rollback откатывает её.
- **Для каких объектов работает dirty checking?** Для managed Entity, привязанных к текущему Persistence Context; detached-объекты автоматически не отслеживаются.
- **Что возвращает `merge`?** Новый или найденный managed instance со скопированным состоянием; исходный detached объект остаётся detached.
- **Чем `clear` отличается от `detach`?** `clear` отсоединяет все managed objects данного EntityManager, `detach` — один указанный объект.
- **Зачем в batch-обработке чередовать `flush` и `clear`?** `flush` отправляет накопленные изменения, а `clear` освобождает объекты из контекста и ограничивает расход памяти.

## Проверка
`mvn clean package` и runtime эксперимент прошли на JDK 25 с target Java 21 и отдельной БД PostgreSQL 18 на порту 5434. Лог подтвердил один SELECT для двух find в одном context, новый SELECT после clear, UPDATE при dirty checking, отсутствие UPDATE после detach, managed result и detached source при merge, UPDATE при flush и откат после rollback, а также 5 batch INSERT. Контрольный SELECT после выполнения показал `total=213.00` (значение после merge; `999.00` после rollback не осталось) и 5 строк batch с ID 210–214. Docker volume и база этой лабораторной отделены от лабораторной 3.
