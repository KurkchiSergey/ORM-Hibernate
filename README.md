# spring-method-security

Приложение из задания «Безопасное приложение», дополненное проверкой прав
на уровне методов.

## Пользователи

| Логин / пароль | Роли |
|---|---|
| `reader` / `reader` | READ |
| `writer` / `writer` | READ, WRITE |
| `deleter` / `deleter` | DELETE |
| `admin` / `admin` | READ, WRITE, DELETE |

## Включение аннотаций

В `SecurityConfig`:

```java
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
```

`@EnableMethodSecurity` — актуальная замена устаревшей `@EnableGlobalMethodSecurity`.

## Контроллер `MethodSecurityController`

| Endpoint | Аннотация | Кто имеет доступ |
|---|---|---|
| `GET /methods/read` | `@Secured("ROLE_READ")` | роль READ |
| `GET /methods/write` | `@RolesAllowed("WRITE")` | роль WRITE |
| `GET /methods/write-or-delete` | `@PreAuthorize("hasAnyRole('WRITE', 'DELETE')")` | роль WRITE или DELETE |
| `GET /methods/hello?username=...` | `@PreAuthorize("#username == authentication.name")` | только если `username` совпадает с именем вошедшего пользователя |

Если прав не хватает, ответ — **403 Forbidden**, если пользователь не вошёл — **401**
(для Basic) или перенаправление на форму `/login` (для браузера).

## Проверка

| | reader | writer | deleter | admin |
|---|---|---|---|---|
| `/methods/read` | 200 | 200 | 403 | 200 |
| `/methods/write` | 403 | 200 | 403 | 200 |
| `/methods/write-or-delete` | 403 | 200 | 200 | 200 |
| `/methods/hello?username=reader` | 200 | 403 | 403 | 403 |

Готовые запросы — в `postman_collection.json` (запросы M1–M9, у каждого свой пользователь).

## Запуск

1. `docker compose up -d` — PostgreSQL на порту 5433
2. Запустите `SpringDataJpaApplication`
