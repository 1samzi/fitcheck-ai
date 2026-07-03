# FitCheck AI / Outfit Analyzer

Local monorepo for an MVP outfit analyzer app. A user can upload one outfit image, store it locally, run a server-side vision analysis, view history, and save corrections without overwriting the original AI response.

## Apps

- `backend`: Spring Boot 3, Java 21, Gradle, PostgreSQL
- `frontend`: React, Vite, TypeScript

## Local Database

Create a PostgreSQL database named `outfit_analyzer`.

With Docker installed:

```bash
docker compose up -d postgres
```

The backend reads these environment variables:

- `POSTGRES_HOST` default: `localhost`
- `POSTGRES_PORT` default: `5432`
- `POSTGRES_DB` default: `outfit_analyzer`
- `POSTGRES_USER` default: `outfit_analyzer`
- `POSTGRES_PASSWORD` default: `outfit_analyzer`
- `AI_API_KEY` optional for live vision analysis
- `AI_MODEL` default: `gpt-4o-mini`
- `UPLOAD_DIR` default: `../uploads`

If `AI_API_KEY` is blank, uploads still work and the backend saves a development fallback analysis noting that the key is not configured.

## API

- `POST /api/images/upload`: multipart upload with field name `file`
- `POST /api/images/{imageId}/analyze`: analyzes a stored image
- `GET /api/images`: history with thumbnail URL, upload date, and latest summary
- `GET /api/images/{imageId}`: image metadata, latest analysis, and latest correction
- `POST /api/analyses/{analysisId}/correction`: saves a user correction separately from the original analysis
- `GET /api/uploads/{filename}`: serves locally stored uploaded images

## Run

Backend:

```bash
cd backend
./gradlew bootRun
```

Windows PowerShell:

```powershell
cd backend
.\gradlew.bat bootRun
```

Frontend:

```bash
cd frontend
pnpm install
pnpm run dev
```

Health checks:

- Backend: http://localhost:8080/api/health
- Frontend: http://localhost:5173

If you use npm instead of pnpm, `npm install` and `npm run dev` also work with the same `package.json`.
