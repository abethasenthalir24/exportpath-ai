# ExportPathAI

An export readiness checker for **Indian MSMEs** built with **Java 21, Spring Boot, SQLite** (`/backend`) and **React, Vite, Tailwind CSS** (`/frontend`).

**Live App:** [https://exportpath-ai.vercel.app](https://exportpath-ai.vercel.app)

> **Demo Compliance Rules Disclaimer:** All document requirements, weights, priority tags, and next-step tips in this project are **demo data** for educational and portfolio purposes only. They are not official legal or customs advice. Always verify current requirements with DGFT, CBIC, ICEGATE, Export Promotion Councils, and destination-country customs authorities.

---

## Features

1. **Assessment Form** — Enter company name, product category, target country, and currently held export documents. The checklist updates dynamically based on product/country rules (e.g., *Cotton Garments → Germany* highlights EU Textile Labeling & REACH Declaration).
2. **Weighted Readiness Score (0–100)** — Displays the overall score, readiness level (`Early Stage`, `Developing Readiness`, or `Export Ready`), and a category-by-category weighted breakdown.
3. **Prioritized Missing Documents** — Lists missing documents sorted by priority (`CRITICAL` → `HIGH` → `MEDIUM` → `LOW`) and weight, each with a practical next step.
4. **"Explain my score" (Gemini AI + Fallback)** — Calls the **Gemini API** from the backend using environment variables (`GEMINI_API_KEY`, `GEMINI_MODEL`). If the key is missing or the API call fails, it seamlessly returns a **rule-based fallback** explanation and clearly labels the source.
5. **"Try Demo" Button** — Pre-fills **Kovai Cotton Works** (*Cotton Garments → Germany*) and runs the assessment in one click (`55/100 · Developing Readiness`).

## Scoring Formula

Each applicable compliance rule (matching `ALL` plus any product/country-specific overrides) carries a point weight totaling **100 points** across four categories:

- **Registration & Identity:** 25 pts (`IEC`, `GST_REG`, `RCMC`)
- **Shipping & Customs:** 30 pts (`COMMERCIAL_INVOICE`, `PACKING_LIST`, `CERTIFICATE_OF_ORIGIN`, `HS_CODE`)
- **Quality & Compliance:** 25 pts (`PRODUCT_SAFETY_LABEL` tailored by product/country, `QUALITY_INSPECTION`)
- **Banking & Trade Finance:** 20 pts (`AD_CODE`, `LUT`)

```text
Score = round((sum of held document weights / sum of applicable document weights) × 100)
```

Readiness levels: **`80–100`** Export Ready · **`50–79`** Developing Readiness · **`0–49`** Early Stage.  
Missing documents are sorted by **priority** (`CRITICAL` → `HIGH` → `MEDIUM` → `LOW`), then **weight** (highest first), then **document name**. Duplicate or unknown document codes are ignored so scores cannot be inflated.

---

## Architecture

```mermaid
flowchart LR
    UI["React + Vite + Tailwind (/frontend)"] -->|"VITE_API_URL (CORS via FRONTEND_URL)"| API["Spring Boot REST API (/backend)"]
    API --> SVC["Services (ScoringService, AssessmentService, ExplanationService)"]
    SVC --> DB[("SQLite (demo rules + saved reports)")]
    SVC -->|"x-goog-api-key (env var)"| AI["Gemini API (with rule-based fallback)"]
```

### Folder Structure

```text
exportpath-ai/
├── backend/
│   ├── Dockerfile                 # Multi-stage Java 21 build & slim JRE runtime
│   ├── .env.example               # Backend environment variable template
│   ├── mvnw / mvnw.cmd            # Maven Wrapper (no global Maven install needed)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/exportpathai/
│       │   ├── config/            # CorsConfig, DataSeeder (demo rules)
│       │   ├── controller/        # AssessmentController, HealthController
│       │   ├── dto/               # Validated Java 21 record DTOs
│       │   ├── exception/         # GlobalExceptionHandler (clean JSON errors)
│       │   ├── model/             # ComplianceRule, Assessment entities
│       │   ├── repository/        # Spring Data JPA repositories
│       │   └── service/           # ScoringService, AssessmentService, ExplanationService
│       └── test/java/com/exportpathai/service/
│           ├── ScoringServiceTest.java
│           └── ExplanationServiceTest.java
├── frontend/
│   ├── .env.example               # Frontend environment variable template
│   ├── tailwind.config.js         # Custom navy & brass theme
│   └── src/
│       ├── api/client.js          # Centralized fetch wrapper (VITE_API_URL)
│       └── components/            # Header, AssessmentForm, ScoreCard, ScoreExplanation,
│                                  # CategoryBreakdown, MissingDocuments
├── .gitignore
└── README.md
```

---

## Environment Variables

### Backend (`/backend`)

| Variable | Default | Purpose |
| :--- | :--- | :--- |
| `PORT` | `8080` | HTTP port Spring Boot listens on |
| `FRONTEND_URL` | `http://localhost:5173` | Allowed CORS origin(s) (comma-separated, no trailing slash) |
| `SQLITE_DB_PATH` | `./data/exportpath.db` | Path to SQLite database file (auto-created on startup) |
| `GEMINI_API_KEY` | *(empty)* | Server-side Gemini API key (triggers rule-based fallback if empty) |
| `GEMINI_MODEL` | `gemini-3.5-flash-lite` | Gemini model name used by `/api/assessments/{id}/explain` |
| `GEMINI_TIMEOUT_SECONDS` | `15` | HTTP timeout for Gemini requests |

### Frontend (`/frontend`)

| Variable | Default | Purpose |
| :--- | :--- | :--- |
| `VITE_API_URL` | `http://localhost:8080` | Base URL of the Spring Boot backend (no trailing slash) |

---

## Run Locally (Windows PowerShell)

**Prerequisites:** Java 21, Node.js 18+, Git. (Tip: if PowerShell blocks `npm`, use `npm.cmd` or run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` once.)

### 1. Start Backend
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
Optional — enable real Gemini AI explanations in that terminal session:
```powershell
$env:GEMINI_API_KEY = "your-gemini-api-key"
$env:GEMINI_MODEL   = "gemini-3.5-flash-lite"
.\mvnw.cmd spring-boot:run
```

### 2. Run Unit Tests
```powershell
cd backend
.\mvnw.cmd test
```
Runs 14 JUnit 5 tests (`ScoringServiceTest` + `ExplanationServiceTest`).

### 3. Start Frontend
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
Open **http://localhost:5173** and click **Try Demo (Kovai Cotton Works)**.

---

## API Endpoints

| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Health check (`{"status":"UP"}`) |
| `GET` | `/api/rules?product=...&targetCountry=...` | Products, countries, and tailored demo checklist |
| `GET` | `/api/demo` | Returns *Kovai Cotton Works* demo payload |
| `POST` | `/api/assessments` | Validates input, scores, saves to SQLite, returns report |
| `GET` | `/api/assessments/{id}` | Retrieves a saved assessment report |
| `POST` | `/api/assessments/{id}/explain` | Calls Gemini API (or rule-based fallback) for the report |

---

## Deployment Guide

### Option A: Deploy Backend on Render (Docker)
1. Push this repo to **GitHub**.
2. In Render, click **New → Web Service** and connect your repository.
3. Configure:
   - **Root Directory:** `backend`
   - **Runtime:** `Docker` (uses `backend/Dockerfile`)
   - **Health Check Path:** `/api/health`
4. Add Environment Variables:
   - `FRONTEND_URL` = your deployed frontend URL (e.g. `https://exportpath-ai.vercel.app`) — *no trailing slash*
   - `GEMINI_API_KEY` = your Gemini API key *(optional — fallback works without it)*
   - `GEMINI_MODEL` = `gemini-3.5-flash-lite`
   - `SQLITE_DB_PATH` = `/app/data/exportpath.db`
5. Note for free tiers: container disks are ephemeral, so SQLite demo rules are automatically re-seeded on every restart (saved assessments reset unless you attach a persistent disk).

### Option B: Deploy Frontend on Vercel (or Netlify)
1. Import the same GitHub repo in **Vercel**.
2. Configure:
   - **Root Directory:** `frontend`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
3. Add Environment Variable:
   - `VITE_API_URL` = your deployed backend URL (e.g. `https://exportpath-backend.onrender.com`) — *no trailing slash*
4. Deploy, then double-check that Render's `FRONTEND_URL` matches the exact Vercel URL (CORS requires an exact origin match).

---

## Interview Talking Points

- **Clean Layered Architecture:** `Controller` handles HTTP + Bean Validation (`@Valid`), `Service` holds scoring and AI logic, `Repository` handles SQLite persistence via Spring Data JPA.
- **Data-Driven Rule Overrides:** Instead of hardcoding `if/else` per country, `ComplianceRule` uses `productScope` and `countryScope`, so *Cotton Garments → Germany* cleanly overrides generic safety rules with EU Textile Labeling & REACH Declaration.
- **Fast, Isolated Unit Tests:** `ScoringService` has zero DB/HTTP dependencies, so all boundary, deduplication, override, and priority-sorting tests run in milliseconds without booting Spring.
- **Resilient & Secure AI Integration:** `GEMINI_API_KEY` stays strictly server-side (sent via `x-goog-api-key` header, never in URLs or React code). If the API is unconfigured or fails, `ExplanationService` falls back cleanly and honestly tags the response (`"ai"` vs `"fallback"`).
- **SQLite Concurrency Safety:** `spring.datasource.hikari.maximum-pool-size=1` prevents `SQLITE_BUSY` locking errors in a single-file database.
- **Startup Determinism:** `DataSeeder` implements `SmartInitializingSingleton` so demo rules are guaranteed to exist before Tomcat begins accepting HTTP requests.
