# Отчёт — лабораторная работа 5: JPA Relationships / Entity Associations

## Цель
Сопоставить реляционные PK/FK и кардинальности с owning/inverse сторонами JPA, синхронизацией двунаправленных связей, жизненным циклом сущностей, каскадами и SQL. Практика собрана в `RelationsDemo`.

## Модель и отображения
- `OrderEntity.customer` — owning `@ManyToOne`, FK `orders.customer_id`; у `CustomerEntity.orders` обратная сторона `@OneToMany(mappedBy="customer")`.
- `CustomerProfile.customer` — owning `@OneToOne` с уникальным FK; customer profile — inverse side.
- `OrderEntity.items` — `@OneToMany(mappedBy="order", cascade=ALL, orphanRemoval=true)`: элементы принадлежат заказу. Helper `addItem/removeItem` поддерживают обе стороны.
- `OrderItemEntity.product` — `@ManyToOne`: продукт самостоятельный и не удаляется вместе с заказом. OrderItem — отдельная Entity с quantity/unitPrice, поскольку у связи есть бизнес-данные.
- `OrderEntity.labels` — `@ManyToMany` через join table `order_labels`; Label имеет обратную сторону `mappedBy`. Это пример связи без атрибутов.
- `Address` — `@Embeddable`, встроен в Customer без собственного ID и отдельного жизненного цикла.

## Демонстрация SQL
`RelationsDemo` выполняет транзакционные опыты: создание клиента/профиля/заказа/позиции (persist cascade от Order к item); удаление позиции из коллекции и DELETE из-за orphanRemoval; назначение label и изменение join table; создание заказа клиенту и наблюдение FK со стороны owning поля. Схема изолированной учебной БД создаётся Hibernate в режиме `create-drop`; при завершении приложения таблицы удаляются.

```powershell
docker compose up -d
mvn clean package
mvn spring-boot:run
```

## Контрольные вопросы и ответы
- **Что указывает `mappedBy`?** Имя Java-поля владельца связи, а не имя FK-колонки.
- **Где обычно хранится FK для `@OneToMany`?** В строке дочерней таблицы на стороне `@ManyToOne`; изменение только inverse collection само по себе не задаёт FK.
- **Чем JPA cascade отличается от `ON DELETE CASCADE`?** Cascade распространяет операцию EntityManager на связанные Entity; `ON DELETE CASCADE` — правило внешнего ключа, исполняемое самой базой.
- **Что делает `orphanRemoval`?** Удаляет дочернюю Entity, когда она перестаёт принадлежать родительской коллекции.
- **Почему не следует каскадировать удаление заказа на клиента или продукт?** Клиент и продукт являются самостоятельными и могут использоваться другими заказами; удаление одного заказа не должно уничтожать общие записи.
- **Когда связь лучше представить отдельной Entity?** Когда у неё есть собственные поля, например количество, цена или статус; в этой модели так сделано для `OrderItem`.
- **Как отображаются one-to-one и embeddable value?** Для one-to-one нужен уникальный FK, чтобы один профиль не принадлежал нескольким клиентам; `@Embeddable` включается в таблицу владельца и не имеет собственного ID.
- **Как проверить, что маппинг связи работает?** Сопоставить SQL Hibernate и итоговые FK/строки join table в базе, а не ограничиваться чтением аннотаций.

## Проверка и ограничения результата
`mvn clean package` и запуск `RelationsDemo` прошли на JDK 25 с target Java 21 и PostgreSQL 18 на порту 5435. SQL подтвердил создание профиля и FK заказа, UPDATE FK при переносе заказа к другому клиенту через helpers, создание позиции через persist, DELETE позиции после удаления из коллекции и INSERT в `order_labels`. В логах `create-drop` таблицы удалены при закрытии приложения; база и volume отдельные. Повторный запуск создаст схему заново.
