# User Creation and Management System

A Java web application for administrator-managed user accounts, email and mobile verification, and audit logging.

## Technology

- Java 17
- Spring Boot 4
- Spring MVC and JSP
- Spring Data JPA
- MySQL
- Maven

## Local setup

### Requirements

- JDK 17
- MySQL server
- Git

The Maven Wrapper is included, so a separate Maven installation is not required. The first wrapper run needs network access to download Maven if it is not already cached.

### Configure

Clone the repository, then create a local environment file from the template:

```bash
cp .env.example .env
```

Set the database and SMTP values in `.env`. The database must be available before starting the application. The default database name is `user_creation_system`; create it if your MySQL account cannot create databases automatically.

The environment variables are `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `EMAIL_USERNAME`, and `EMAIL_PASSWORD`. The default SMTP host and port are configured in `src/main/resources/application.properties`.

Spring Boot does not load `.env` by itself. In Linux or macOS, load it into the current shell before running Maven:

```bash
set -a
source .env
set +a
```

Do not commit `.env` or use real credentials in tracked configuration files.

### Run, test, and package

Start the application:

```bash
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). Email verification requires working SMTP credentials. To run the tests or create the executable WAR, keep the MySQL database configured and available; the Spring context test connects to the configured database.

```bash
./mvnw test
./mvnw clean package
java -jar target/usercreation-0.0.1-SNAPSHOT.war
```

## Before deployment

The application currently seeds a development administrator account and uses Hibernate schema updates. Review the bootstrap account, authentication/authorization settings, and database migration strategy before exposing the application publicly. Supply credentials through the hosting platform's secret-management mechanism.