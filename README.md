# ToDo-App

Webanwendung zur Verwaltung von ToDos mit Prioritäten, Fälligkeitsdaten und Kategorien.
Praxistransfer-Projekt, Rheinische Hochschule Köln.

## Technik
- Java 25, Spring Boot, Thymeleaf
- PostgreSQL 18
- Docker Compose

## Starten

Voraussetzung: Docker Desktop läuft.

```
docker compose up --build -d
```

Danach im Browser öffnen:
- App: http://localhost:8080
- Datenbank (Adminer): http://localhost:8081
  (System: PostgreSQL, Server: `db`, Benutzer: `todo_user`, Passwort: `todo_password`, Datenbank: `todo_app`)

## Stoppen

```
docker compose down
```

Die Daten bleiben im Volume `postgres_data` erhalten.
`docker compose down -v` löscht zusätzlich alle Daten.