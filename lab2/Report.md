# Отчёт — лабораторная работа 2: Spring Boot

## Цель
Исследовать, как Spring Boot упрощает запуск и настройку Spring-приложения: starter-зависимости, profiles, externalized configuration, `@ConfigurationProperties`, условные beans и исполняемый JAR.

## Реализация
Проект `lab2` переносит `OrderService` и зависимости в `com.example.orders.boot`. `OrderApplication` содержит только `@SpringBootApplication` и `SpringApplication.run`. `OrderDemoRunner` является `CommandLineRunner`, получает сервис и `DemoProperties` через constructor injection и отключается параметром `app.demo.enabled`. Параметры `app.demo.*` типизированы record `DemoProperties`; email/id/phone/subtotal вынесены из Java в properties.

`application-dev.properties` и `application-prod.properties` задают разные флаги и email. CLI property имеет более высокий приоритет, поэтому при `--spring.profiles.active=prod --app.demo.enabled=true` runner включается, хотя prod-файл задаёт false. Приоритет property sources выбирает значение свойства; он не определяет, какой conditional bean создаётся.

Уведомления вынесены в auto-configuration `NotificationAutoConfiguration`, зарегистрированную через `META-INF/spring/...AutoConfiguration.imports`. Если клиент SMS не объявлен, включается console fallback; профиль `sms` регистрирует собственный `SmsClient` и auto-config использует его; профиль `email` предоставляет пользовательский `NotificationSender`, поэтому default sender отступает из-за `@ConditionalOnMissingBean`.

## Сценарии проверки

```powershell
mvn clean package
java -jar target/lesson-02-spring-boot-1.0.0.jar --spring.profiles.active=dev
java -jar target/lesson-02-spring-boot-1.0.0.jar --spring.profiles.active=prod
java -jar target/lesson-02-spring-boot-1.0.0.jar --spring.profiles.active=prod --app.demo.enabled=true
java -jar target/lesson-02-spring-boot-1.0.0.jar --spring.profiles.active=sms
java -jar target/lesson-02-spring-boot-1.0.0.jar --spring.profiles.active=email
java -jar target/lesson-02-spring-boot-1.0.0.jar --debug --spring.profiles.active=dev
```

Ожидание: dev печатает demo; prod пропускает его; CLI override включает; sms использует пользовательский SMS client; email profile подменяет sender; `--debug` показывает condition evaluation. Проверить `mvn dependency:tree` для объяснения starter / dependency management / plugin. Дополнительно временный главный класс в глубоком package был запущен: он не нашёл `OrderService` (`outside the scanned package`); экспериментальный класс удалён, исходный `OrderApplication` восстановлен.

## Понятия
- Starter задаёт набор библиотек; dependency management согласует их версии; Maven plugin собирает/упаковывает/запускает проект.
- Spring Environment хранит property sources и активные profiles; deployment environment — среда процесса/инфраструктуры.
- Auto-configuration создаёт beans при выполнении условий и отступает при наличии пользовательского bean.
- Порядок property sources и back-off — разные механизмы.

## Письменный ответ
Spring Boot поверх Spring Framework стандартизирует создание `ApplicationContext`, подбор совместимых библиотек через starter и dependency management, типовую инфраструктуру через auto-configuration и внешнюю конфигурацию через properties/profiles. Это уменьшает ручную настройку и позволяет запускать один артефакт в разных окружениях, меняя внешние параметры, а не код.

## Результат проверки
`mvn clean package` и запуск JAR прошли на JDK 25 с target Java 21. Проверены `dev` (console fallback и demo), `prod` (demo отключён), `prod` с `--app.demo.enabled=true` (CLI-параметр включает demo), `sms` (SMS реализация) и `email` (пользовательский sender). Для dev/prod использовался один и тот же собранный JAR. `mvn dependency:tree` и `--debug` подтвердили цепочку условий; в condition report видны `NotificationAutoConfiguration#consoleSmsClient` и `#notificationSender`. Временный глубоко вложенный main-класс не нашёл `OrderService`, затем был удалён; стандартная сборка повторно прошла.

## Контрольные вопросы и ответы

- **Зачем нужен Spring Boot starter?** Он подключает набор совместимых библиотек для типового сценария, сокращая ручной выбор зависимостей.
- **Чем starter отличается от Maven plugin?** Starter добавляет библиотеки в приложение; Maven plugin выполняет задачи сборки, запуска и упаковки.
- **Что такое profile?** Именованный набор активируемой конфигурации и условных bean, например `dev`, `prod`, `sms` или `email`.
- **Почему параметр командной строки перекрывает `application-prod.properties`?** Источники настроек имеют порядок приоритета; аргументы командной строки располагаются выше файловых значений.
- **Что делает `@ConditionalOnMissingBean`?** Регистрирует значение по умолчанию, только если в контексте ещё нет bean требуемого типа.
- **Как отличаются externalized configuration и auto-configuration?** Первая задаёт значения параметров вне Java-кода, вторая условно создаёт инфраструктурные bean на основе классов и настроек.
