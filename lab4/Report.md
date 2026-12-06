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

## Вопросы
- Persistence Context — контекст одного EntityManager, не глобальный кэш приложения.
- `flush` синхронизирует изменения с БД внутри транзакции, commit фиксирует транзакцию; rollback отменяет её.
- Dirty checking работает для managed Entity; detached-объект больше не отслеживается.
- `merge` копирует состояние detached объекта в managed instance и возвращает именно managed instance.
- `clear` отсоединяет все managed objects; `detach` — один.
- Batch flush отправляет накопленные изменения, clear освобождает ссылки и снижает расход памяти.

## Проверка
`mvn clean package` и runtime эксперимент прошли на JDK 25 с target Java 21 и отдельной БД PostgreSQL 18 на порту 5434. Лог подтвердил один SELECT для двух find в одном context, новый SELECT после clear, UPDATE при dirty checking, отсутствие UPDATE после detach, managed result и detached source при merge, UPDATE при flush и откат после rollback, а также 5 batch INSERT. Контрольный SELECT после выполнения показал `total=213.00` (значение после merge; `999.00` после rollback не осталось) и 5 строк batch с ID 210–214. Docker volume и база этой лабораторной отделены от лабораторной 3.
