# spring-security-app

Приложение из задания «Spring Data JPA» с ограничением доступа через Spring Security.

## Безопасность

Настройки — в `config/SecurityConfig.java`.

- Вход через стандартную форму логина Spring: `http://localhost:8080/login`
- **Без авторизации** доступен только `GET /persons/by-city?city=...`
- **Все остальные** endpoint — только после входа

Пользователи (хранятся в памяти, пароли — хеш BCrypt):

| Логин | Пароль |
|---|---|
| `user` | `password` |
| `admin` | `admin` |

`WebSecurityConfigurerAdapter` из условия задания удалён в Spring Security 6
(Spring Boot 3), поэтому вместо наследования от него использую бин
`SecurityFilterChain` 

## Запуск

1. `docker compose up -d` — PostgreSQL на порту 5433
2. Запустите `SpringDataJpaApplication`

## Проверка в браузере

1. `http://localhost:8080/persons/by-city?city=Moscow` — открывается сразу, без входа.
2. `http://localhost:8080/persons` — перенаправляет на форму `/login`.
3. Войдите как `user` / `password` — откроется список людей.
4. Выйти: `http://localhost:8080/logout`.

## Проверка в Postman

Импорт: `postman_collection.json`. Для коллекции настроена Basic-авторизация
(`user` / `password`)
