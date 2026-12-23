# ResumeIQ Learning Guide

This guide explains ResumeIQ in beginner-friendly terms. It is intended for
learning and interview preparation.

## 1. What happens when a resume is analyzed?

1. The React dashboard uploads a PDF or DOCX file.
2. Spring Boot receives the multipart upload.
3. Spring Boot sends the file to the FastAPI NLP service.
4. FastAPI validates the file and extracts text.
5. Spring Boot stores the extracted text and technical skills.
6. Spring Boot sends resume text and job description text to FastAPI.
7. FastAPI extracts skills, computes TF-IDF similarity, and builds an explanation.
8. Spring Boot stores the match result.
9. React displays the score, matched skills, missing skills, and history.

## 2. Why each technology is used

### Python

Python has mature NLP and machine-learning libraries. It is used for text
extraction, preprocessing, skill matching, TF-IDF, and optional embeddings.

### PyMuPDF

PyMuPDF reads PDF pages and extracts text in a context-managed document object.
The existing `extract_text()` function remains available.

### python-docx

python-docx reads paragraphs and tables from DOCX files.

### scikit-learn

scikit-learn provides `TfidfVectorizer` and cosine similarity. It is used for
the transparent lexical baseline.

### FastAPI

FastAPI exposes Python operations as internal HTTP endpoints with request
validation and clear JSON responses.

### Spring Boot

Spring Boot is the main application backend. It owns REST APIs, persistence,
validation, centralized error handling, and communication with Python.

### PostgreSQL

PostgreSQL stores application data. The test profile uses H2 so tests do not
require a running database.

### React and Vite

React renders the dashboard. Vite provides the development server and
production build.

## 3. Important Python functions

### `extract_resume_text`

Located in `src/extraction/document_extractor.py`. It validates file existence,
extension, empty content, size, and then calls PDF or DOCX extraction.

### `preprocess_text`

Located in `src/preprocessing/text_cleaner.py`. It lowercases, normalizes
whitespace, tokenizes, removes stopwords, and applies deterministic
lemmatization. Technical tokens are preserved.

### `extract_skills`

Located in `src/matching/skill_extractor.py`. It loads `skills.json`, creates
boundary-aware regular expressions, and returns unique canonical skill names.

For example, Java is not matched inside JavaScript because the alias boundary
requires that the next character is not alphanumeric.

### `match_resume_to_job`

Located in `src/matching/baseline_matcher.py`. It:

1. Extracts job and resume skills.
2. Calculates matched and missing skills.
3. Calculates skill coverage.
4. Calculates TF-IDF cosine similarity.
5. Calculates the weighted overall score.
6. Builds an explanation.

### `rank_resumes`

Located in `src/matching/ranking.py`. It compares each resume to the same job
description, sorts by overall score, and assigns ranks.

## 4. TF-IDF and cosine similarity

TF-IDF means Term Frequency-Inverse Document Frequency. It gives rare,
informative terms more weight than common terms.

The vectorizer is fitted on a shared corpus containing the job description and
resume. This keeps the vocabulary consistent.

Cosine similarity compares the angle between two vectors:

- 1.0 means identical direction.
- 0.0 means no shared direction.
- The implementation converts this to a 0-100 score.

The baseline is lexical: it understands matching words but not every synonym
or concept.

## 5. Skill extraction logic

The skill dictionary is JSON:

```json
{
  "Java": ["java", "java 8", "java 11"],
  "C++": ["c++", "cpp"]
}
```

The extractor:

- Matches aliases case-insensitively.
- Uses boundaries to avoid partial false positives.
- Returns canonical names.
- Removes duplicates.

This is maintainable because adding a skill usually means editing JSON, not
changing matching code.

## 6. Semantic embeddings

Sentence Transformers convert text to dense vectors. The optional
`all-MiniLM-L6-v2` model can compare semantic meaning.

ResumeIQ chunks long text and compares chunk embeddings. The maximum
resume/job chunk similarity is returned. This is an optional model-based
component, not a replacement for the baseline.

The model is not installed in the core requirements. It is in
`requirements-semantic.txt` and should use a separate Python 3.12 or 3.13
environment if Python 3.14 lacks compatible wheels.

## 7. Spring Boot and Python communication

`PythonNlpClient` uses Spring's `RestClient`. It:

- Sends multipart resume uploads.
- Sends JSON matching requests.
- Uses connect and read timeouts.
- Converts client failures to `NlpServiceException`.
- Avoids exposing private resume content in logs.

The controller/service/repository layers keep HTTP concerns, business logic,
and persistence separate.

## 8. Database relationships

```mermaid
erDiagram
    RESUME ||--o{ EXTRACTED_SKILL : has
    JOB_DESCRIPTION ||--o{ EXTRACTED_SKILL : has
    RESUME ||--o{ MATCH_RESULT : produces
    JOB_DESCRIPTION ||--o{ MATCH_RESULT : receives
    MATCH_RESULT ||--o{ MATCHED_SKILL : contains
    MATCH_RESULT ||--o{ MISSING_SKILL : contains
```

`ExtractedSkillEntity` can belong to a resume or a job description.
`MatchResultEntity` connects one resume and one job description.

Resume text is stored because it is needed for repeat matching. The project
does not store names, ages, gender, photographs, nationality, or other
protected characteristics.

## 9. Evaluation metrics

Precision@K answers: "How many of the top K results are relevant?"

Recall@K answers: "How many relevant items were found in the top K?"

NDCG@K rewards relevant items that appear near the top.

The repository's judgments are synthetic. They demonstrate metric behavior;
they do not prove real-world accuracy.

## 10. Interview questions and answers

### Why use both TF-IDF and semantic matching?

TF-IDF is transparent and fast. Semantic matching can understand paraphrases.
The project keeps the baseline available and reports semantic status explicitly.

### Why not use an automatic hiring decision?

Resume matching is not a complete hiring assessment. It can miss context,
experience quality, and evidence. ResumeIQ is advisory and does not use
protected characteristics.

### How do you avoid JavaScript matching Java?

The Java alias uses a boundary-aware regex. JavaScript contains an
alphanumeric character immediately after `java`, so the Java pattern does not
match.

### How do you handle a long resume?

The optional semantic matcher chunks text with overlap and compares all
resume/job chunk pairs, selecting the maximum similarity.

### Why are Python and Spring Boot separate?

Python has strong NLP libraries and Spring Boot is a mature application
backend. Separation keeps NLP code modular and allows independent scaling.

### How do you handle errors?

FastAPI uses HTTP status codes and Pydantic validation. Spring Boot centralizes
error responses. The Python client wraps service failures as
`NlpServiceException`.

### How do you prevent private resume content from leaking into logs?

The application does not log resume text or uploaded file contents. Errors
describe the failure category without including private text.

### What would you improve for production?

Add authentication, authorization, encryption, audit logging, object storage,
OCR, robust model caching, observability, and consent-based real-world
evaluation.
