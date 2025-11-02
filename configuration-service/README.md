
```properties
discovery.service.port=8081
discovery.service.url=http://localhost:8081/registry
spring.datasource.password=postgre
spring.datasource.url=jdbc:postgresql://localhost:5433/aston
spring.datasource.username=postgres
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.user-topic-name=user-event-topic
spring.mail.host=localhost
spring.mail.port=1025
spring.mail.username=mail.login@some.org
spring.mail.password=123
spring.mail.sender=notificator@example.org
```

-----

## 💻 README.md: Сервер Конфигураций

### Описание

Это **самостоятельно реализованный (self-implemented) Сервер Конфигураций** на основе **Spring Boot**. Он предназначен для централизованного хранения и предоставления конфигураций для других микросервисов в системе.

### 🛠️ Требования

Для запуска требуются:

* **Java 17** (или выше)
* **Maven** (для сборки)
* **PostgreSQL** (база данных)
* **Kafka** (брокер сообщений)
* **SMTP-сервер** (например, MailHog или другой локальный SMTP для тестирования)

Смотри [docker-compose.yml](..%2Fdocker-compose.yml) в корне проекта.

### Запуск

1.  **Сборка проекта:**
    ```bash
    mvn clean install
    ```
2.  **Запуск приложения:**
    ```bash
    java -jar target/<имя_файла>.jar
    ```
    Или через Maven:
    ```bash
    mvn spring-boot:run
    ```

### ⚙️ Конфигурация через Переменные Окружения

Для корректной работы сервиса необходимо установить следующие **переменные окружения**. 

| Переменная Окружения | Значение по умолчанию (из свойств) | Описание                                                              |
| :--- | :--- |:----------------------------------------------------------------------|
| `DISCOVERY_SERVICE_PORT` | `8081` | Порт, на котором будет запущен discovery-service.                     |
| `DISCOVERY_SERVICE_URL` | `http://localhost:8081/registry` | URL-адрес discovery-service, по которому регистрируются микросервисы. |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Имя пользователя для подключения к PostgreSQL.                        |
| `SPRING_DATASOURCE_PASSWORD` | `postgre` | Пароль для подключения к PostgreSQL.                                  |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5433/aston` | URL JDBC для подключения к базе данных PostgreSQL.                    |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Список брокеров Kafka.                                                |
| `SPRING_KAFKA_USER_TOPIC_NAME` | `user-event-topic` | Имя топика Kafka для событий, связанных с пользователями.             |
| `SPRING_MAIL_HOST` | `localhost` | Хост SMTP-сервера.                                                    |
| `SPRING_MAIL_PORT` | `1025` | Порт SMTP-сервера.                                                    |
| `SPRING_MAIL_USERNAME` | `mail.login@some.org` | Логин для аутентификации на почтовом сервере.                         |
| `SPRING_MAIL_PASSWORD` | `123` | Пароль для аутентификации на почтовом сервере.                        |
| `SPRING_MAIL_SENDER` | `notificator@example.org` | Адрес отправителя для микросервиса нотификаций.                       |
