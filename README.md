# Система аренды автомобилей на Spring Boot

Учебный проект по разработке приложения аренды автомобилей, вариант 19. Итоговая версия — `car-rental_lab9`: Spring Boot REST API с проверкой входных данных, централизованными HTTP-ошибками, входом по сессии, ролями USER/ADMIN и CSRF-защитой.

**Студент:** Иордатий Игнат · **Группа:** IA2403 · **Преподаватель:** Denis Negura

Репозиторий объединяет пять небольших практических проектов по темам уроков и четыре последовательных этапа развития одной системы аренды. Каждый этап хранится в собственной папке, поэтому можно изучать реализацию по шагам и запускать отдельные версии.

## Содержание проекта

### Итоговое приложение

Приложение ведёт каталог клиентов и автомобилей, справочник дополнительных опций и аренды. Оно проверяет доступность автомобиля и наличие пересекающихся активных аренд, срок действия водительского удостоверения до конца поездки и наличие выбранных опций. Аренда оформляется в транзакции: создаётся запись аренды, сохраняется связь с опциями, автомобиль переводится в статус `RENTED`.

Срок аренды составляет от 1 до 60 дней. При сроке от 14 дней включительно действует скидка 12% на базовую стоимость автомобиля; дополнительные опции в скидку не входят. Залог зависит от категории: ECONOMY — 200, COMFORT — 400, SUV — 600, PREMIUM — 1000 денежных единиц. Возврат переводит аренду в `COMPLETED`, а автомобиль — в `AVAILABLE`. Активную аренду удалить нельзя; после завершения удаление аренды не удаляет клиента, автомобиль или записи опций-справочников.

### Что происходит при оформлении аренды

1. Проверяется срок от 1 до 60 дней и дата начала.
2. По ID загружаются клиент и автомобиль. Автомобиль загружается с блокировкой строки, чтобы конкурентные операции не могли одновременно оформить его.
3. Проверяется, что водительское удостоверение действительно до даты завершения аренды.
4. Проверяются статус `AVAILABLE` и отсутствие пересекающихся активных аренд.
5. Проверяются запрошенные дополнительные опции; повторяющиеся ID не дублируют опцию.
6. Рассчитываются базовая цена, скидка, стоимость опций и залог.
7. В одной транзакции сохраняется аренда с опциями, а автомобиль переводится в `RENTED`.

Если проверка или запись завершается ошибкой, транзакция откатывает изменения. Так база не останется в частично обновлённом состоянии.

## Развитие проекта: лабораторные 6–9

Лабораторные 6–9 — последовательные версии одного приложения. Каждая следующая папка содержит продолжение предметной модели предыдущей работы.

### Лабораторная 6 — предметная модель и бизнес-слой

В [car-rental_lab6](car-rental_lab6) созданы Entity клиента, автомобиля, аренды и дополнительной опции, PostgreSQL-схема, Spring Data репозитории и сервисы. `ConsoleRunner` запускает сценарии без HTTP: создание данных, расчёт, отказы по правилам, возврат и удаление завершённой аренды.

На этом этапе Spring Data JPA и Hibernate нужны, чтобы связать Java-объекты с таблицами и выполнять запросы без ручного `ResultSet` mapping. Репозитории отвечают за загрузку/сохранение, сервисы — за целостную бизнес-операцию. Схема хранится явно в `schema.sql`, Hibernate проверяет её через `ddl-auto=validate`.

### Лабораторная 7 — REST API

В [car-rental_lab7](car-rental_lab7) добавлены Spring MVC, embedded Tomcat, контроллеры, DTO и mapper-классы. Теперь те же сервисные операции можно вызвать HTTP-клиентом. DTO отделяют внешний JSON-контракт от JPA Entity: изменение таблиц не обязано менять формат API, а внутренние поля сущностей не раскрываются клиенту.

Контроллеры возвращают подходящие HTTP-статусы: создание ресурса отвечает `201 Created` с заголовком `Location`, чтение — `200 OK`, удаление — `204 No Content`. Бизнес-правила остаются в сервисах, а не копируются в контроллеры.

### Лабораторная 8 — валидация и ошибки

В [car-rental_lab8](car-rental_lab8) подключён Jakarta Validation. Ограничения на DTO проверяют синтаксис и базовую корректность данных до входа в метод сервиса: обязательные поля, email, положительные ID, срок аренды и формат дат.

`GlobalExceptionHandler` централизует ошибки: ошибки полей и некорректный JSON становятся `400`, отсутствующий ресурс — `404`, бизнес-конфликт — `409`. Неожиданная ошибка журналируется на сервере и возвращает клиенту нейтральный ответ `500` без SQL и stack trace.

### Лабораторная 9 — вход, роли и CSRF

В [car-rental_lab9](car-rental_lab9) добавлен Spring Security. Приложение использует серверную сессию `JSESSIONID`, форму `POST /login`, роли USER и ADMIN, кодирование паролей BCrypt и CSRF-токен для изменяющих запросов. USER и ADMIN могут читать и создавать данные; только ADMIN может выполнять PUT и DELETE. Выход инвалидирует сессию.

Пользователи хранятся в памяти приложения, поэтому после перезапуска их данные и сессии создаются заново. Это учебная конфигурация: она демонстрирует правила доступа, но не заменяет полноценное хранилище учётных записей для production.

## Почему в проекте используются эти технологии

| Технология | Зачем она добавлена |
|---|---|
| Java 21 | Основная версия языка и целевая версия компиляции; более новый совместимый JDK можно использовать локально благодаря `--release 21` |
| Maven | Управляет зависимостями, тестами, сборкой и запуском каждого независимого этапа |
| Spring Boot | Поднимает Spring-контекст и типовую инфраструктуру с минимальной ручной конфигурацией |
| Spring MVC | Преобразует HTTP-запросы в вызовы контроллеров и формирует HTTP-ответы |
| DTO и Mapper | Разделяют JSON-контракт API и внутреннюю модель хранения JPA |
| Spring Data JPA | Предоставляет репозитории и типовые операции с Entity без повторения шаблонного DAO-кода |
| Hibernate ORM | Реализует JPA, отслеживает Entity и формирует SQL-запросы к PostgreSQL |
| PostgreSQL | Хранит данные и поддерживает внешние ключи, уникальность, транзакции и блокировки строк |
| Jakarta Validation | Проверяет поля запросов на API-границе до выполнения бизнес-операции |
| Spring Security | Проверяет вход пользователя и права на маршруты и сервисные методы |
| BCrypt | Хеширует пароли так, чтобы приложение не хранило их в открытом виде |
| HTTP-сессия и CSRF | Сессия сохраняет состояние входа; CSRF-токен подтверждает легитимность изменяющего запроса с cookie-аутентификацией |
| Postman / REST Client | Отправляют реальные HTTP-запросы и позволяют проверить статус, заголовки и JSON-ответ |

### REST API

В версиях `car-rental_lab7`–`car-rental_lab9` приложение предоставляет маршруты:

| Ресурс | Маршруты |
|---|---|
| Клиенты | `GET /api/customers`, `GET /api/customers/{id}`, `POST /api/customers` |
| Автомобили | `GET /api/cars`, `GET /api/cars/{id}`, `POST /api/cars`; список можно фильтровать по `category` и `status` |
| Аренды | `GET /api/rentals`, `GET /api/rentals?customerId={id}` (активные аренды клиента), `GET /api/rentals/{id}`, `POST /api/rentals`, `PUT /api/rentals/{id}/return`, `DELETE /api/rentals/{id}` |

Например, создание аренды отправляется в JSON:

```json
{
  "customerId": 1,
  "carId": 1,
  "startDate": "2030-01-10",
  "days": 3,
  "options": []
}
```

Сервис рассчитывает сумму на сервере, поэтому клиент не передаёт стоимость или статус. Ответ включает ID, клиента, автомобиль, даты, срок, базовую сумму, скидку, цену опций, итог, залог и состояние аренды.

Запросы и ответы описаны отдельными DTO. Mapper преобразует DTO в Entity и обратно. Контроллеры отвечают за HTTP, сервисы — за бизнес-операции и транзакции, Spring Data репозитории — за запросы к PostgreSQL.

В `car-rental_lab8` добавлены Jakarta Validation и общий обработчик ошибок: некорректный ввод возвращает 400, отсутствующий ресурс — 404, конфликт с бизнес-состоянием — 409. Единый `ApiErrorResponse` содержит время, HTTP-статус, сообщение, URI и список ошибок полей. В `car-rental_lab9` чтение и создание доступны вошедшим пользователям USER и ADMIN; PUT и DELETE разрешены ADMIN. Удаление дополнительно ограничено аннотацией `@PreAuthorize` в сервисе.

### Аутентификация

`car-rental_lab9` использует серверную HTTP-сессию и cookie `JSESSIONID`, а не JWT. `GET /api/csrf` выдаёт CSRF-токен. Для `POST`, `PUT` и `DELETE` клиент передаёт его в заголовке `X-CSRF-TOKEN`. После выхода сессия инвалидируется.

Демонстрационные локальные пользователи:

| Логин | Пароль | Роль |
|---|---|---|
| `renter` | `renter123` | USER |
| `admin` | `admin123` | ADMIN |

Эти учётные данные заданы для учебной демонстрации и не предназначены для реального развёртывания.

| Операция | Без входа | USER | ADMIN |
|---|---:|---:|---:|
| `GET /api/**` | 401 | разрешено | разрешено |
| `POST /api/**` | 401 | разрешено | разрешено |
| `PUT /api/**` | 401 | 403 | разрешено |
| `DELETE /api/**` | 401 | 403 | разрешено |

Маршрут `GET /api/csrf` доступен без входа, чтобы клиент мог получить токен перед `POST /login`. Ошибка CSRF также может дать 403: коллекция тестов передаёт токен в запросах с изменением состояния, чтобы отличить отказ по роли от отказа из-за CSRF.

### Модель данных

Основные таблицы итогового приложения: `customers`, `cars`, `rental_options`, `car_rentals` и связующая таблица `car_rental_options`. Аренда ссылается на клиента и автомобиль через внешние ключи; связь аренды с дополнительными опциями — многие-ко-многим. Ограничения схемы обеспечивают уникальность идентификаторов и целостность связей.

![ER-диаграмма](er-diagram.png)

## Архитектура

```text
HTTP-клиент
    ↓
Spring Security filters → Spring MVC Controller → DTO/Mapper
                                              ↓
                                           Service
                                              ↓
                                  Spring Data Repository
                                              ↓
                                       Hibernate/JPA
                                              ↓
                                         PostgreSQL
```

В первой версии приложения бизнес-сценарии запускаются через `ConsoleRunner`. В REST-версиях консольный runner отключён, а клиент вызывает те же сервисные операции через HTTP. Правила аренды остаются в сервисном слое, поэтому транспортный слой не подменяет бизнес-логику.

Основной путь запроса выглядит так:

```text
HTTP request
  → Spring Security filter chain
  → DispatcherServlet и Controller
  → проверка DTO / преобразование Mapper
  → Service с бизнес-правилами и транзакцией
  → Spring Data Repository
  → Hibernate и JDBC
  → PostgreSQL
```

## Ключевые места реализации

### Расчёт стоимости

Правило находится в [`RentalPolicy`](car-rental_lab9/src/main/java/com/carrental/service/RentalPolicy.java) и используется сервисом аренды:

```java
public static PriceBreakdown calculatePrice(BigDecimal dailyRate, int days,
                                             BigDecimal optionsPricePerDay) {
    BigDecimal basePrice = dailyRate.multiply(BigDecimal.valueOf(days))
            .setScale(2, RoundingMode.HALF_UP);
    BigDecimal discount = days >= LONG_RENTAL_FROM_DAYS
            ? basePrice.multiply(LONG_RENTAL_DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO.setScale(2);
    BigDecimal optionsPrice = optionsPricePerDay.multiply(BigDecimal.valueOf(days))
            .setScale(2, RoundingMode.HALF_UP);
    BigDecimal totalPrice = basePrice.subtract(discount).add(optionsPrice);
    return new PriceBreakdown(basePrice, discount, optionsPrice, totalPrice);
}
```

В реальном методе значения округляются до двух знаков. Скидка применяется только к базовой цене автомобиля, а опции прибавляются отдельно. Категория автомобиля хранит размер залога в [`CarCategory`](car-rental_lab9/src/main/java/com/carrental/entity/CarCategory.java).

### Оформление аренды и транзакция

Ключевой метод — `RentalService.createRental` в [`RentalService.java`](car-rental_lab9/src/main/java/com/carrental/service/RentalService.java):

```java
@Transactional
public RentalReceipt createRental(Long customerId, Long carId, LocalDate startDate,
                                  int days, Collection<Long> optionIds) {
    RentalPolicy.requireValidDays(days);
    if (startDate == null || startDate.isBefore(LocalDate.now())) {
        throw new BusinessRuleViolationException("Дата начала аренды не может быть в прошлом");
    }
    LocalDate endDate = startDate.plusDays(days);
    CustomerEntity customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Клиент", customerId));
    CarEntity car = carRepository.findByIdForUpdate(carId)
            .orElseThrow(() -> new ResourceNotFoundException("Автомобиль", carId));
    if (!customer.isLicenseValidOn(endDate)) {
        throw new BusinessRuleViolationException(
                "Водительское удостоверение клиента %s действует до %s, а аренда заканчивается %s"
                        .formatted(customer.getFullName(), customer.getDriverLicenseValidUntil(), endDate));
    }
    fleetAvailabilityService.assertCarAvailable(car, startDate, endDate);
    List<RentalOptionEntity> options = loadOptions(optionIds);
    BigDecimal optionsPerDay = options.stream().map(RentalOptionEntity::getPricePerDay)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    RentalPolicy.PriceBreakdown price = RentalPolicy.calculatePrice(
            car.getDailyRate(), days, optionsPerDay);
    CarRentalEntity rental = new CarRentalEntity(customer, car, startDate, days,
            price.basePrice(), price.discount(), price.optionsPrice(), car.getCategory().getDeposit());
    options.forEach(rental::addOption);
    car.setStatus(CarStatus.RENTED);
    return toReceipt(rentalRepository.save(rental));
}
```

`@Transactional` делает оформление атомарным: либо вместе сохраняются аренда, её опции и занятость машины, либо при исключении транзакция откатывается. Для проверки пересечений [`CarRentalRepository`](car-rental_lab9/src/main/java/com/carrental/repository/CarRentalRepository.java) выбирает активные аренды, где `r.startDate < :endDate` и `r.endDate > :startDate`. Это сравнение периодов `[startDate, endDate)` позволяет начать следующую аренду в день завершения предыдущей.

### REST-слой и статусы HTTP

В `RentalController` объект запроса валидируется и передаётся сервису; созданный ресурс возвращается с `201 Created` и `Location`:

```java
@PostMapping
public ResponseEntity<RentalResponse> create(@Valid @RequestBody CreateRentalRequest request) {
    RentalReceipt created = rentalService.createRental(request.customerId(), request.carId(),
            request.startDate(), request.days(), request.options() == null ? List.of()
                    : request.options().stream().map(option -> option.optionId()).toList());
    RentalResponse response = rentalMapper.toResponse(created);
    return ResponseEntity.created(URI.create("/api/rentals/" + response.id())).body(response);
}
```

Полная реализация расположена в [`RentalController.java`](car-rental_lab9/src/main/java/com/carrental/controller/RentalController.java). Mapper отделяет публичный ответ `RentalResponse` от `CarRentalEntity` и `RentalReceipt`.

### Проверка запроса до бизнес-слоя

[`CreateRentalRequest`](car-rental_lab9/src/main/java/com/carrental/dto/request/CreateRentalRequest.java) задаёт ограничения входных данных:

```java
public record CreateRentalRequest(
        @NotNull @Positive Long customerId,
        @NotNull @Positive Long carId,
        @NotNull @FutureOrPresent LocalDate startDate,
        @Min(1) @Max(60) int days,
        List<@NotNull @Valid RentalOptionRequest> options) {
}
```

Контроллер использует `@Valid`. Нарушения формата перехватывает [`GlobalExceptionHandler`](car-rental_lab9/src/main/java/com/carrental/exception/GlobalExceptionHandler.java) с `@RestControllerAdvice`; ошибки получают одинаковую JSON-структуру `ApiErrorResponse`.

### Авторизация и защита маршрутов

Фрагмент из [`SecurityConfig`](car-rental_lab9/src/main/java/com/carrental/config/SecurityConfig.java):

```java
http.csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()));
http.authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.GET, "/api/csrf").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("USER", "ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/**").hasAnyRole("USER", "ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
        .anyRequest().denyAll());
```

`RentalService.deleteRental` дополнительно помечен `@PreAuthorize("hasRole('ADMIN')")`. Поэтому важная операция защищена не только правилом HTTP-маршрута, но и на уровне сервиса. GET `/api/csrf` выдаёт токен, который клиент передаёт в `X-CSRF-TOKEN` для POST/PUT/DELETE.

## Структура репозитория

| Каталог | Содержание | Отчёт |
|---|---|---|
| `lab1` | Maven, SOLID, ручное внедрение зависимостей и Spring Context | [Отчёт lab1](lab1/Report.md) |
| `lab2` | Spring Boot, profiles, внешние свойства и auto-configuration | [Отчёт lab2](lab2/Report.md) |
| `lab3` | JDBC, PostgreSQL, JPA и Hibernate | [Отчёт lab3](lab3/Report.md) |
| `lab4` | Транзакции и Persistence Context | [Отчёт lab4](lab4/Report.md) |
| `lab5` | JPA-связи, owning/inverse side, cascade и orphan removal | [Отчёт lab5](lab5/Report.md) |
| `car-rental_lab6` | JPA-модель и бизнес-правила аренды, вариант 19 | [Отчёт lab6](car-rental_lab6/Report.md) |
| `car-rental_lab7` | REST API, контроллеры, DTO, mapper и HTTP-запросы | [Отчёт lab7](car-rental_lab7/Report.md) |
| `car-rental_lab8` | Jakarta Validation и общий формат ошибок | [Отчёт lab8](car-rental_lab8/Report.md) |
| `car-rental_lab9` | Spring Security, сессии, роли и CSRF | [Отчёт lab9](car-rental_lab9/Report.md) |

Папки `lab1`–`lab5` — отдельные практические проекты по урокам. Папки `car-rental_lab6`–`car-rental_lab9` — последовательные версии предметного приложения аренды.

Основные каталоги внутри `car-rental_lab9`:

| Путь | Роль |
|---|---|
| `src/main/java/com/carrental/entity` | JPA Entity, перечисления статусов и категорий |
| `src/main/java/com/carrental/repository` | Spring Data интерфейсы и специальные запросы к данным |
| `src/main/java/com/carrental/service` | Бизнес-правила, расчёты, транзакции и доступность автопарка |
| `src/main/java/com/carrental/controller` | HTTP-маршруты в версиях REST API |
| `src/main/java/com/carrental/dto` | Формы входных запросов, ответов и ошибок API |
| `src/main/java/com/carrental/mapper` | Преобразование DTO, Entity и результатов сервисов |
| `src/main/java/com/carrental/exception` | Доменные исключения и глобальный обработчик HTTP-ошибок |
| `src/main/java/com/carrental/config` | Конфигурация Spring Security в lab9 |
| `src/main/resources/application.properties` | Подключение к PostgreSQL и настройки Spring/Hibernate |
| `src/main/resources/schema.sql` | Создание учебной схемы PostgreSQL |
| `src/main/java/com/carrental/runner/ConsoleRunner.java` | Консольные сценарии начальной JPA-версии lab6 |
| `src/test/java/com/carrental/service/RentalPolicyTest.java` | Unit-тесты срока аренды и расчёта цены |

## Технологии

- Java 21 (Maven компилирует через `--release 21`; локально можно использовать совместимый более новый JDK).
- Spring Boot, Spring MVC, Spring Data JPA, Spring Security и Jakarta Validation.
- Hibernate ORM и PostgreSQL.
- Maven для сборки и запуска.
- Postman либо VS Code REST Client для ручной проверки HTTP API.

## Настройка и запуск итоговой версии

1. Установите JDK 21 или более новый совместимый JDK, Maven и PostgreSQL.
2. Создайте учебную базу данных `car_rental` и проверьте, что PostgreSQL принимает подключения на `localhost:5432`.
3. По умолчанию проекты `car-rental_lab6`–`car-rental_lab9` используют пользователя и пароль `postgres`. Их можно задать для текущего PowerShell-окна:

   ```powershell
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "ваш-пароль"
   ```

4. Запустите итоговую версию из её каталога:

   ```powershell
   cd D:\spring_ll\car-rental_lab9
   mvn clean test
   mvn spring-boot:run
   ```

5. Проверяйте API через Postman или через файл `car-rental_lab9/http/api.http` в VS Code с расширением REST Client. Для lab9 последовательность включает получение CSRF-токена, login, использование сессии и logout.

## Проверка

В каталоге любого проекта выполните:

```powershell
mvn clean test
```

Для `car-rental_lab6`–`car-rental_lab9` это запускает unit-тесты бизнес-правил расчёта. Ручные HTTP-сценарии проверяются отдельно через Postman или REST Client; сборка сама по себе не подтверждает прохождение каждого маршрута или сценария безопасности.
