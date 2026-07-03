# Outfit Analyzer Backend

Spring Boot backend for local development.

## Configuration

The app listens on `http://localhost:8080` and reads PostgreSQL settings from environment variables:

- `POSTGRES_HOST` default: `localhost`
- `POSTGRES_PORT` default: `5432`
- `POSTGRES_DB` default: `outfit_analyzer`
- `POSTGRES_USER` default: `outfit_analyzer`
- `POSTGRES_PASSWORD` default: `outfit_analyzer`
- `FRONTEND_ORIGIN` default: `http://localhost:5173`

Development schema updates are handled by Hibernate with `spring.jpa.hibernate.ddl-auto=update`.

## Run

```powershell
.\gradlew.bat bootRun
```

Health endpoint:

```text
GET http://localhost:8080/api/health
```

