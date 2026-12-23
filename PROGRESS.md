# ResumeIQ Progress

## Python MVP - 2026-12-23

### What was implemented

- Preserved the existing `src/extraction/pdf_extractor.py` public
  `extract_text(path)` function.
- Added validated PDF/DOCX extraction with a 10 MB default upload limit.
- Added modular lowercase, whitespace, tokenization, stopword removal, and
  deterministic lemmatization helpers.
- Added a structured JSON technical skill dictionary and boundary-aware
  case-insensitive extraction.
- Added transparent TF-IDF unigrams/bigrams and cosine similarity matching.
- Added configurable 60% skill coverage / 40% text similarity scoring.
- Added candidate ranking, missing skills, and suggested learning skills.
- Added FastAPI health, match, rank, and upload extraction endpoints.
- Added synthetic pytest coverage for extraction, preprocessing, skills,
  matching, ranking, and API behavior.

### Files created or modified

- `requirements.txt`
- `requirements-semantic.txt`
- `src/extraction/docx_extractor.py`
- `src/extraction/document_extractor.py`
- `src/preprocessing/text_cleaner.py`
- `src/matching/skills.json`
- `src/matching/skill_extractor.py`
- `src/matching/baseline_matcher.py`
- `src/matching/ranking.py`
- `src/api/main.py`
- `tests/test_document_extraction.py`
- `tests/test_preprocessing.py`
- `tests/test_skill_extraction.py`
- `tests/test_matching.py`
- `tests/test_ranking.py`
- `tests/test_api.py`

### Concepts used

- Context-managed PDF extraction with PyMuPDF
- DOCX paragraph/table extraction
- File type, existence, empty-file, and size validation
- Technical-term-aware tokenization
- Boundary-aware regex matching
- Shared-corpus TF-IDF vectorization
- Cosine similarity
- Weighted, normalized 0-100 scoring
- Transparent advisory explanations
- FastAPI request validation and multipart uploads

### Commands to run

```bash
cd ~/Projects/ResumeIQ
venv/bin/pip3.14 install -r requirements.txt
venv/bin/python3.14 -m pytest -q
venv/bin/python3.14 -m uvicorn src.api.main:app --reload
```

### Tests performed

- `venv/bin/python3.14 -m pytest -q`
- Result: **20 passed**, 1 FastAPI/TestClient deprecation warning.

### Dependency compatibility finding

The existing Python 3.14 environment initially had PyMuPDF 2.2 and supporting
packages. The first requirements install downgraded PyMuPDF to 1.28.2 and
created conflicts with `pymupdf4llm`/`pymupdf-layout`. The manifest was
corrected to require PyMuPDF 2.2 or newer, and the environment was restored
with compatible 2.3 packages. Core scikit-learn, FastAPI, pytest, python-docx,
and PyMuPDF packages were verified on Python 3.14.

### Remaining tasks

- React dashboard
- Optional Sentence Transformers semantic matching
- Synthetic ranking evaluation metrics
- Docker Compose and full documentation

## Spring Boot Backend - 2026-12-23

### What was implemented

- Added a Java 21 Maven project using Spring Boot 3.5.7.
- Added resume, job description, extracted skill, and match-result entities.
- Added repositories, DTOs, controller/service layers, and centralized errors.
- Added a timeout-aware `RestClient` integration with the Python NLP service.
- Added upload, job-description, match, rank, history, and delete endpoints.
- Added H2 test configuration and controller/context tests.

### Files created

- `backend/pom.xml`
- `backend/src/main/java/com/resumeiq/**`
- `backend/src/main/resources/application.yml`
- `backend/src/test/java/com/resumeiq/**`
- `backend/src/test/resources/application-test.yml`

### Commands to run

```bash
cd ~/Projects/ResumeIQ
mvn -f backend/pom.xml clean test
mvn -f backend/pom.xml spring-boot:run
```

### Tests performed

- `mvn -f backend/pom.xml clean test`
- Result: **3 tests passed** (context load, resume upload controller, job
  description controller).

### Remaining tasks

- React dashboard
- Optional Sentence Transformers semantic matching
- Synthetic ranking evaluation metrics
- Docker Compose and full documentation

## React Dashboard - 2026-12-23

### What was implemented

- Added Vite + React 19 dashboard with real backend API calls.
- Added resume upload, job description creation, match analysis, ranking,
  score visualization, matched/missing skills, history, and responsive states.
- Added backend CORS configuration through `FRONTEND_URL`.

### Validation

- Frontend dependencies installed with npm.
- Production build completed successfully from a Windows temporary directory:
  29 modules transformed.

## Semantic Matching and Evaluation - 2026-12-23

### What was implemented

- Added optional lazy Sentence Transformers matching with chunk overlap.
- Added explicit disabled/unavailable statuses with no fake fallback.
- Added `/semantic-match` FastAPI endpoint.
- Added synthetic Precision@K, Recall@K, and NDCG@K helpers.
- Added labeled synthetic relevance JSON.

### Tests performed

- `venv/bin/python3.14 -m pytest -q`
- Result: **25 passed**, 1 FastAPI/TestClient deprecation warning.

## Deployment and Documentation - 2026-12-23

### What was implemented

- Added Python, Spring Boot, and React Dockerfiles.
- Added PostgreSQL 18 Docker Compose orchestration.
- Added `.env.example`, `.dockerignore`, and `.gitignore` updates.
- Replaced README with setup, architecture, endpoints, testing, and limitations.
- Added beginner-friendly `LEARNING_GUIDE.md`.

### Remaining validation

- Run `docker compose config` when Docker Compose is available.
- Verify Docker image builds if Docker daemon access is available.
