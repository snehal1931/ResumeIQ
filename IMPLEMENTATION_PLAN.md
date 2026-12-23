# ResumeIQ Implementation Plan

## Goal

Build a portfolio-ready ResumeIQ MVP that extracts resume text, preprocesses
text, identifies technical skills, compares resumes with job descriptions,
ranks candidates, exposes an internal Python API, persists results through a
Spring Boot backend, and presents results in a React dashboard.

The project is decision-support software. It must not use protected
characteristics or present an automatic hiring decision.

## Existing Repository Findings

- `src/extraction/pdf_extractor.py` already extracts PDF text with PyMuPDF and
  preserves the existing public `extract_text(path)` function.
- `src/preprocessing/text_cleaner.py` contains a basic cleaner that removes
  punctuation and technical symbols.
- `requirements.txt` is empty.
- The repository has no Java, React, test, Docker, or application
  configuration files.
- The existing Python 3.14 virtual environment has PyMuPDF and supporting
  packages, but not pytest, scikit-learn, python-docx, FastAPI, or NLTK/spaCy.
- The Git worktree is clean.

## Architecture

```mermaid
flowchart LR
    User[User] --> Frontend[React + Vite]
    Frontend -->|REST JSON / multipart| Spring[Spring Boot API]
    Spring -->|JPA| DB[(PostgreSQL)]
    Spring -->|Internal REST| Python[FastAPI NLP Service]
    Python --> Extract[PDF / DOCX Extraction]
    Python --> NLP[Preprocessing + Skill Extraction]
    Python --> Match[TF-IDF + Optional Semantic Matching]
    Python --> Rank[Ranking + Explanations]
```

### Python NLP service

- Keep extraction and preprocessing modular.
- Preserve raw text separately from processed text.
- Use structured JSON skill definitions with aliases and normalized names.
- Implement a transparent baseline:
  `overall = 60% * skill_coverage + 40% * TF-IDF_similarity`.
- Add optional Sentence Transformers matching only when the model is available.
- Expose FastAPI endpoints for extraction, matching, ranking, and health.

### Spring Boot backend

- Use controller, service, repository, entity, and DTO layers.
- Store resume metadata, job descriptions, extracted skills, and match results.
- Avoid storing protected characteristics or unnecessary personal information.
- Configure PostgreSQL and Python service URLs through environment variables.
- Call Python through a timeout-aware REST client.
- Centralize validation and error handling.

### React frontend

- Use Vite with JavaScript.
- Provide dashboard, upload, job-description input, analysis, score breakdown,
  matched/missing skills, candidate ranking, and loading/empty/error states.
- Consume real backend responses only.

## Task Sequence

1. **Foundation and plan**
   - Add project configuration and test dependencies.
   - Create `IMPLEMENTATION_PLAN.md`.
2. **PDF/DOCX extraction**
   - Preserve `extract_text()` behavior.
   - Add DOCX extraction, file validation, size limits, and tests.
3. **Preprocessing**
   - Add modular lowercase, whitespace, tokenization, stopword, punctuation,
     and lemmatization helpers without stripping technical terms.
4. **Skill extraction**
   - Add JSON skill definitions and boundary-aware alias matching.
5. **Baseline matching**
   - Add TF-IDF unigrams/bigrams, cosine similarity, skill coverage,
     explainability, empty-input handling, and tests.
6. **Ranking**
   - Rank multiple resumes and provide missing skills and learning suggestions.
7. **Python API**
   - Add FastAPI endpoints, request schemas, upload limits, and error handling.
8. **Spring Boot backend**
   - Add Maven project, entities, repositories, services, controllers, DTOs,
     Python client, PostgreSQL configuration, and integration tests.
9. **React dashboard**
   - Add Vite app and API integration.
10. **Optional semantic matching**
    - Add chunked Sentence Transformers matching behind an opt-in flag.
11. **Evaluation**
    - Add synthetic labeled relevance judgments and Precision@K, Recall@K,
      NDCG@K comparison helpers.
12. **Deployment and documentation**
    - Add Dockerfiles, compose, README, architecture, learning guide,
      progress notes, `.env.example`, and `.gitignore` updates.

## Dependency Compatibility

Python 3.14 is a very new runtime. The existing environment currently supports
PyMuPDF, but scikit-learn, sentence-transformers, and some scientific packages
may not yet publish compatible wheels for Python 3.14. Do not silently replace
the system interpreter or alter the existing virtual environment.

- Use the current Python 3.14 environment for the extraction and API MVP only
  when package compatibility is confirmed.
- For ML and Sentence Transformers, recommend a separate Python 3.12 or 3.13
  environment. Python 3.12 is the safest baseline for broad package support.
- Keep semantic matching optional and disabled unless a compatible model
  environment is available.

## Validation Strategy

- Run targeted pytest tests after each Python module.
- Run Maven tests after backend modules.
- Run frontend build and tests after UI changes.
- Run Docker Compose configuration validation when Docker is available.
- Report unavailable tools and unverified behavior explicitly.

## Out-of-Scope for the Initial MVP

- Automatic hiring/rejection decisions
- Protected-characteristic scoring
- OCR for image-only PDFs
- Production authentication/authorization
- Real-world accuracy claims
- Large model weights in Git
