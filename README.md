# spring-data-jpa

Приложение «Слой DAO с Hibernate», переписанное на Spring Data JPA:
репозиторий построен на методах-запросах, схема и тестовые данные
создаются миграциями Flyway, база запускается через docker-compose.

## Запуск

1. Запустите PostgreSQL:

   ```bash
   docker compose up -d
   ```

   База `netology_db` будет доступна на `localhost:5433`
   (пользователь и пароль — `netology`).

2. Запустите класс `SpringDataJpaApplication`. Flyway выполнит миграции
   из `src/main/resources/db/migration`:
   - `V1__create_persons_table.sql` — таблица `persons`
   - `V2__insert_test_persons.sql` — тестовые данные

3. Остановить базу: `docker compose down`.
   Удалить вместе с данными: `docker compose down -v`.

## Репозиторий

`PersonRepository extends JpaRepository<Person, PersonId>`:

| Метод | Что делает |
|---|---|
| `save`, `findById`, `findAll`, `existsById`, `deleteById` | CRUD из `JpaRepository` |
| `findByCityOfLivingIgnoreCase(String city)` | люди из города (без учёта регистра) |
| `findByAgeLessThanOrderByAgeAsc(Integer age)` | люди младше `age`, по возрастанию возраста |
| `findByNameAndSurname(String name, String surname)` | `Optional<Person>` по имени и фамилии |

## API

| Метод | URL | Ответ |
|---|---|---|
| GET | `/persons` | все люди |
| POST | `/persons` | 201 — создан, 409 — уже есть |
| PUT | `/persons` | 200 — обновлён, 404 — не найден |
| DELETE | `/persons?name=Ivan&surname=Ivanov&age=30` | 204 — удалён, 404 — не найден |
| GET | `/persons/by-city?city=Moscow` | люди из Москвы |
| GET | `/persons/by-age?age=30` | люди младше 30, по возрастанию |
| GET | `/persons/by-name-and-surname?name=Ivan&surname=Ivanov` | 200 — найден, 404 — нет |

Тело запроса для POST и PUT:

```json
{
  "name": "Sergey",
  "surname": "Volkov",
  "age": 28,
  "phoneNumber": "+79002223344",
  "cityOfLiving": "Kazan"
}
```

Готовые запросы для Postman — в файле `postman_collection.json`.

Первичный ключ составной: `name + surname + age`. PUT ищет человека по этим
трём полям и меняет `phoneNumber` и `cityOfLiving`.
