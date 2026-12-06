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

## Вопросы
- `mappedBy` — имя Java-поля владельца, не имя FK-колонки.
- FK обычно расположен на стороне `@ManyToOne`; изменение inverse collection само по себе не управляет FK.
- `CascadeType.PERSIST` распространяет persist; `REMOVE` распространяет удаление; cascade не равно DB `ON DELETE CASCADE`.
- orphanRemoval удаляет дочернюю запись, когда она перестаёт принадлежать родителю; это не просто синоним каскада remove.
- Нельзя бездумно каскадировать удаление от заказа к Customer/Product, потому что они самостоятельные и переиспользуются.
- Если join table имеет quantity/price/status, моделируйте её отдельной Entity как OrderItem.
- One-to-one обычно требует unique FK. Embeddable value не имеет самостоятельной identity.
- Связи нужно проверять по фактическим SQL и состоянию БД, а не только по аннотациям.

## Проверка и ограничения результата
`mvn clean package` и запуск `RelationsDemo` прошли на JDK 25 с target Java 21 и PostgreSQL 18 на порту 5435. SQL подтвердил создание профиля и FK заказа, UPDATE FK при переносе заказа к другому клиенту через helpers, создание позиции через persist, DELETE позиции после удаления из коллекции и INSERT в `order_labels`. В логах `create-drop` таблицы удалены при закрытии приложения; база и volume отдельные. Повторный запуск создаст схему заново.
