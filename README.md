# ExportPathAI

**Export readiness checker for Indian MSMEs.** Select your product and destination, tick the documents you already hold, and get a weighted readiness score with a prioritized action plan.

**[Live Demo](https://exportpath-ai.vercel.app)** · Click **Try Demo** to run a sample assessment in one click.

`Java 21` · `Spring Boot` · `SQLite` · `React` · `Vite` · `Tailwind CSS` · `Gemini API`

## The Problem

First-time exporters often don't know which documents they need, which ones are missing, or what to do first. ExportPathAI turns that into a single score and a clear checklist.

## Features

- **Dynamic checklist** that adapts to product category and target country (e.g. *Cotton Garments → Germany* adds EU textile labelling and REACH requirements)
- **Readiness score (0–100)** with a category-wise breakdown
- **Prioritized gaps**, ordered from Critical to Low, each with a next step
- **AI score explanation** using Gemini, with a clearly labelled rule-based fallback if the API is unavailable
- **One-click demo** with a sample business, *Kovai Cotton Works* (55/100, Developing Readiness)

## How Scoring Works

`Score = round(held document weights / applicable document weights × 100)`

| Category | Points |
| :--- | :---: |
| Registration & Identity | 25 |
| Shipping & Customs | 30 |
| Quality & Compliance | 25 |
| Banking & Trade Finance | 20 |

**80–100** Export Ready · **50–79** Developing Readiness · **0–49** Early Stage

## Architecture

```mermaid
flowchart LR
    UI["React + Vite + Tailwind"] --> API["Spring Boot REST API"]
    API --> SVC["Service layer"]
    SVC --> DB[("SQLite")]
    SVC --> AI["Gemini API / rule-based fallback"]
```

## Engineering Highlights

- **Layered design:** controllers validate input, services hold business logic, repositories handle persistence
- **Data-driven rules:** product and country scopes replace hardcoded `if/else` branches
- **Tested core logic:** 14 JUnit 5 tests covering the scoring and explanation services
- **Secure AI integration:** the API key stays server-side and is sent in a request header
- **Reliable persistence:** a single-connection pool avoids `SQLITE_BUSY` locking errors

## Getting Started

**Prerequisites:** Java 21, Node.js 18+, Git. Commands are for Windows PowerShell.

```powershell
# Terminal 1: backend
cd backend
$env:GEMINI_API_KEY = "your-key"   # optional
.\mvnw.cmd spring-boot:run

# Terminal 2: frontend
cd frontend
npm.cmd install
npm.cmd run dev
```

Open http://localhost:5173. To run the tests, use `.\mvnw.cmd test` inside `backend`.

### Configuration

| Variable | Default | Purpose |
| :--- | :--- | :--- |
| `PORT` | `8080` | Backend port |
| `FRONTEND_URL` | `http://localhost:5173` | Allowed CORS origins |
| `SQLITE_DB_PATH` | `./data/exportpath.db` | Database file |
| `GEMINI_API_KEY` | *(empty)* | Enables AI explanations |
| `GEMINI_MODEL` | `gemini-3.5-flash-lite` | Gemini model |
| `GEMINI_TIMEOUT_SECONDS` | `15` | Gemini request timeout |
| `VITE_API_URL` | `http://localhost:8080` | Backend URL (frontend) |

## API

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Health check |
| `GET` | `/api/rules?product=...&targetCountry=...` | Tailored checklist |
| `GET` | `/api/demo` | Sample payload |
| `POST` | `/api/assessments` | Create and score an assessment |
| `GET` | `/api/assessments/{id}` | Fetch a saved report |
| `POST` | `/api/assessments/{id}/explain` | Explain the score |

## Deployment

- **Backend (Render):** Docker runtime, root directory `backend`, health check `/api/health`. Set `FRONTEND_URL` and, optionally, `GEMINI_API_KEY`.
- **Frontend (Vercel):** Vite preset, root directory `frontend`. Set `VITE_API_URL` to the backend URL.

Use URLs without trailing slashes. On free tiers without a persistent disk, saved assessments reset on restart.

## Disclaimer

All rules, weights and tips are **demo data** for educational purposes, not legal or customs advice. Verify requirements with DGFT, CBIC, ICEGATE, the relevant Export Promotion Council and destination-country customs authorities.


