# Travail fait par Delambre Aeryn et Fournier Nathan

# Board accesible avec ce lien : https://github.com/users/Weamix/projects/5/views/2

# baseSpringBoot

A Spring Boot application using Java 21, Maven, and PostgreSQL. Docker Compose starts the application and its database together.

## Requirements

- Docker Engine or Docker Desktop
- Docker Compose (`docker-compose` command)

## Launch

Before launching with Docker Compose, configure a JWT secret and the initial administrator credentials in your environment. The JWT secret must be at least 32 bytes; the administrator password must be at least 12 characters and no more than 72 UTF-8 bytes. Do not commit these values.

In PowerShell, generate a random secret and set the initial account:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$env:BOOTSTRAP_ADMIN_USERNAME = "admin"
$env:BOOTSTRAP_ADMIN_PASSWORD = "replace-with-a-unique-password"
```

From the project root, run:

```bash
docker compose up
```

Compose builds the application image, starts PostgreSQL, waits for the database to become healthy, and then starts the application. On the first launch, building the image may take a few minutes.

Once the application has started, it is available at <http://localhost:8080>. PostgreSQL is exposed on `localhost:5433`.

To run the containers in the background instead, use `docker-compose up -d`. To stop them, run `docker-compose down` from the project root.

The Compose configuration uses a named volume (`postgres_data`) to retain database data when the containers are stopped.

Adminer is available at <http://localhost:8081/?pgsql=postgres&username=postgres&db=base_db> for managing the PostgreSQL database through a web interface.

## Authentication

`POST /auth/login` is public and accepts a username and password. It returns a JWT access token. Send that token as `Authorization: Bearer <token>` for all other API routes.

The configured bootstrap administrator is created on first startup if the account does not already exist. An administrator can create regular accounts with `POST /auth/users`; public account registration is disabled. User passwords are stored as BCrypt hashes. Tokens expire after one hour by default; configure `JWT_EXPIRATION_SECONDS` to change this.

## Reset the database

If the database is in a bad state and you want to start over, run:

```bash
docker compose down -v
docker compose up -d
```

The `-v` option deletes the database volume, so **all stored database data will be permanently removed**. The second command recreates the containers in the background.