# LinkVault - URL shortener (Base62)

Long URL in, short URL out:  `http://localhost:8080/shorturl/CB`

## How a short code is made
1. Save the original URL -> PostgreSQL gives it an auto-increment id (1, 2, 3, 4 ...)
2. Convert the id to Base62 (A-Z, a-z, 0-9): 1 -> `B`, 62 -> `BA`, 125 -> `CB`
3. Save that code on the same row and return `shorturl/{code}`

Opening `/shorturl/{code}` decodes the code back to the id, loads the row and redirects (302).

## Run it
1. Start Docker Desktop (wait for "Engine running"), then in this folder:
   `docker compose up -d`
2. Build and run (Windows):
   `.\mvnw.cmd clean install`
   `.\mvnw.cmd spring-boot:run`

The database login in `src/main/resources/application.properties` matches `compose.yml`
(user `linkvault`, password `local_dev_password`, database `linkvault`).

If you ran an older version of this project before, reset the old table once:
`docker compose down -v` then `docker compose up -d`.

## Try it (Postman)
- Sign up: `POST http://localhost:8080/api/auth/signup` with your username and password.
- Log in: `POST http://localhost:8080/api/auth/login`; the response includes a `token`.
- Send `Authorization: Bearer <token>` with requests to `/api/**` other than `/api/auth/**`.
  Missing, expired, or invalid tokens receive `401 Unauthorized`.
- Create: `POST http://localhost:8080/api/v1/urls`  body `{ "originalUrl": "https://www.google.com" }`  -> 201
- Open: `GET http://localhost:8080/shorturl/B` -> 302 redirect to the original URL
- Swagger UI: `http://localhost:8080/swagger-ui.html`

The short URL redirect and Swagger UI/OpenAPI endpoints are public. The configured
`jwt.secret` fallback is for local development only; set `JWT_SECRET` to a private
Base64-encoded key of at least 32 bytes outside development.

## Layers
Controller (HTTP) -> Service (rules) -> Repository (database) -> PostgreSQL.
Entity = the `urls` table, DTOs = request/response JSON, `util/Base62` = the converter.
