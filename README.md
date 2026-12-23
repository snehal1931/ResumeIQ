# ResumeIQ

ResumeIQ is an NLP-powered resume analysis and job-description matching
project. It extracts PDF/DOCX resume text, identifies technical skills,
calculates transparent match scores, explains matched/missing skills, and
ranks multiple resumes.

> ResumeIQ is decision-support software. It does not make automatic hiring or
> rejection decisions and does not score protected characteristics.

## Architecture

```mermaid
flowchart LR
    Browser[React dashboard] -->|fetch /api| Backend[Spring Boot API]
    Backend -->|JPA| PostgreSQL[(PostgreSQL)]
    Backend -->|timeout-aware REST| NLP[FastAPI NLP service]
    NLP --> Extract[PDF / DOCX extraction]
    NLP --> Skills[Skill extraction]
    NLP --> Match[TF-IDF matching]
    NLP --> Rank[Candidate ranking]
    NLP -. optional .-> Semantic[Sentence Transformers]
```

The React frontend is a client of Spring Boot. Spring Boot owns application
APIs and persistence. FastAPI owns extraction and NLP operations. PostgreSQL
stores only application-necessary resume text, job descriptions, skills, and
match results.

## Feature list

- PDF and DOCX resume extraction
- Validated file type, empty-file, corrupted-file, and 10 MB size handling
- Technical-term-aware preprocessing
- JSON-maintained skill dictionary and boundary-aware aliases
- TF-IDF unigrams/bigrams and cosine similarity
- 60% skill coverage / 40% text similarity overall score
- Matched/missing skills and human-readable explanations
- Multiple-resume ranking and suggested learning skills
- FastAPI extraction, match, rank, skills, and semantic comparison endpoints
- Spring Boot controllers, services, repositories, DTOs, entities, and errors
- PostgreSQL persistence and H2 test configuration
- React dashboard with upload, job description, analysis, ranking, history,
  loading, empty, and error states
- Optional Sentence Transformers semantic matching
- Synthetic Precision@K, Recall@K, and NDCG@K evaluation helpers
- Docker Compose deployment

## Technology stack

- Python 3.14 core environment: PyMuPDF, python-docx, scikit-learn, FastAPI,
  Uvicorn, pytest
- Java 21: Spring Boot 3.5.7, Spring Web, Spring Data JPA, Bean Validation
- PostgreSQL 18
- React 19 + Vite 7
- Maven 3.9.12
- Docker and Docker Compose

## Folder structure

```text
ResumeIQ/
├── src/
│   ├── api/                 FastAPI application
│   ├── extraction/          PDF/DOCX extraction
│   ├── preprocessing/       text normalization
│   ├── matching/            skills, TF-IDF, ranking, semantic
│   └── evaluation/          synthetic metrics
├── tests/                   Python pytest suite
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/resumeiq/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── entity/
│       ├── dto/
│       ├── client/
│       └── exception/
├── frontend/
│   └── src/
│       ├── components/
│       ├── api.js
│       └── App.jsx
├── docs/
├── sample_data/
├── Dockerfile
├── docker-compose.yml
├── IMPLEMENTATION_PLAN.md
├── PROGRESS.md
└── LEARNING_GUIDE.md
```

## Python 3.14 compatibility

The existing Python 3.14 environment was checked. Core packages including
PyMuPDF 2.3, python-docx, scikit-learn 1.10, FastAPI, pytest, and Uvicorn
installed and were tested successfully.

Sentence Transformers and PyTorch may not have compatible wheels for every
Python 3.14 release. Do not silently replace the system interpreter. For
semantic matching, use a separate Python 3.12 or 3.13 virtual environment:

```bash
python3.12 -m venv venv-semantic
venv-semantic/bin/pip install -r requirements-semantic.txt
```

The semantic endpoint is opt-in and returns an explicit `disabled` or
`unavailable` status. It never substitutes a fake score.

## Local setup on WSL Ubuntu

### 1. Create the core Python environment

```bash
cd ~/Projects/ResumeIQ
python3.14 -m venv venv
venv/bin/pip install -r requirements.txt
```

### 2. Configure environment variables

```bash
cp .env.example .env
```

Edit `.env` only for local credentials. Never commit `.env`.

### 3. Start PostgreSQL

For local PostgreSQL, create a database and user matching `DB_URL`,
`DB_USERNAME`, and `DB_PASSWORD`. The Docker Compose route is simpler:

```bash
docker compose up -d postgres
```

### 4. Start the Python NLP service

```bash
venv/bin/python -m uvicorn src.api.main:app --reload --port 8000
```

### 5. Start Spring Boot

```bash
mvn -f backend/pom.xml spring-boot:run
```

### 6. Start the React dashboard

```bash
cd frontend
npm install
npm run dev
```

If Windows Node/npm is used through the WSL UNC path, run the frontend from
Windows PowerShell so `cmd.exe` can map the UNC directory:

```powershell
& $env:ComSpec /d /s /c 'pushd "\\wsl.localhost\Ubuntu\home\snehal\Projects\ResumeIQ\frontend" && npm install && npm run dev'
```

Open `http://localhost:5173`.

## Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

Services:

- `postgres`: PostgreSQL 18
- `python-nlp`: FastAPI on port 8000
- `backend`: Spring Boot on port 8080
- `frontend`: Nginx-hosted React on port 5173

Stop:

```bash
docker compose down
```

Remove the local database volume:

```bash
docker compose down -v
```

## Python API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/health` | Service health |
| POST | `/extract-upload` | Extract PDF/DOCX text |
| POST | `/skills` | Extract technical skills |
| POST | `/match` | Match one resume and job |
| POST | `/rank` | Rank multiple resumes |
| POST | `/semantic-match` | Compare baseline and optional semantic |

## Spring Boot API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/resumes/upload` | Upload and extract a resume |
| GET | `/api/resumes/{id}` | Retrieve resume metadata |
| DELETE | `/api/resumes/{id}` | Delete resume and associated results |
| POST | `/api/job-descriptions` | Create job description |
| GET | `/api/job-descriptions/{id}` | Retrieve job description |
| POST | `/api/matches` | Match one resume/job pair |
| POST | `/api/matches/rank` | Rank multiple resumes |
| GET | `/api/matches/{id}` | Retrieve a match result |
| GET | `/api/matches` | Retrieve previous match results |

## Scoring

The baseline overall score is:

```text
60% skill coverage + 40% TF-IDF cosine similarity
```

All component scores are normalized to 0-100. If no recognized job skills
exist, skill coverage is zero and the explanation states this. If job or resume
text is empty, the API rejects the request.

The baseline is lexical and advisory. It may miss synonyms, context, experience
quality, and the importance of skills. It does not assess protected
characteristics.

## Testing

```bash
venv/bin/python -m pytest -q
mvn -f backend/pom.xml clean test
cd frontend && npm run build
```

The frontend build was verified from a Windows temporary directory because
the Windows Node/npm process cannot reliably execute npm scripts through the
UNC WSL path. The repository source is unchanged by that validation method.

## Evaluation limitations

The repository includes synthetic labeled relevance judgments and metrics:

- Precision@K
- Recall@K
- NDCG@K

These examples demonstrate the metric implementation only. They are not
real-world accuracy claims and should not be used for hiring decisions.

## Current limitations

- OCR is not implemented for image-only PDFs.
- Semantic matching requires an optional separate environment and model download.
- Authentication and authorization are not implemented.
- Resume text is stored because it is necessary for repeat matching.
- No protected-characteristic features are used.
- The UI is a dashboard MVP, not a production identity or access-control system.

## Future improvements

- OCR fallback for image-only PDFs
- Semantic model caching and model-size controls
- Better section-aware resume parsing
- Authentication and role-based access
- Retrieval of existing resume/job data in the React dashboard
- More robust synthetic and real consent-based evaluation datasets
