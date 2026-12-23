"""Optional Sentence Transformers semantic matching."""

from __future__ import annotations

from typing import Any

import numpy as np
from sklearn.metrics.pairwise import cosine_similarity

from src.matching.baseline_matcher import match_resume_to_job

DEFAULT_MODEL = "all-MiniLM-L6-v2"


class SemanticUnavailableError(RuntimeError):
    """Raised when the optional semantic dependency or model is unavailable."""


def chunk_text(
    text: str,
    *,
    max_chars: int = 500,
    overlap: int = 100,
) -> list[str]:
    """Split long text into overlapping chunks."""
    if max_chars <= 0 or overlap < 0 or overlap >= max_chars:
        raise ValueError("Chunk sizes must be positive and overlap must be smaller")
    if not text.strip():
        return []

    chunks: list[str] = []
    start = 0
    while start < len(text):
        end = min(start + max_chars, len(text))
        chunk = text[start:end].strip()
        if chunk:
            chunks.append(chunk)
        if end == len(text):
            break
        start = end - overlap
    return chunks


def load_sentence_transformer(model_name: str = DEFAULT_MODEL) -> Any:
    """Load the optional model lazily so the core MVP remains usable."""
    try:
        from sentence_transformers import SentenceTransformer
    except ImportError as exc:
        raise SemanticUnavailableError(
            "sentence-transformers is not installed; use requirements-semantic.txt"
        ) from exc

    try:
        return SentenceTransformer(model_name)
    except Exception as exc:
        raise SemanticUnavailableError(
            f"Sentence Transformer model '{model_name}' could not be loaded"
        ) from exc


def semantic_similarity(
    resume_text: str,
    job_description: str,
    *,
    model_name: str = DEFAULT_MODEL,
    model: Any | None = None,
) -> float:
    """Calculate chunk-aware semantic similarity on a 0-100 scale."""
    resume_chunks = chunk_text(resume_text)
    job_chunks = chunk_text(job_description)
    if not resume_chunks or not job_chunks:
        raise ValueError("Resume and job description must contain text")

    semantic_model = model or load_sentence_transformer(model_name)
    embeddings = semantic_model.encode(
        resume_chunks + job_chunks,
        normalize_embeddings=True,
        show_progress_bar=False,
    )
    embeddings = np.asarray(embeddings)
    resume_embeddings = embeddings[: len(resume_chunks)]
    job_embeddings = embeddings[len(resume_chunks):]
    similarities = cosine_similarity(resume_embeddings, job_embeddings)
    return round(float(np.max(similarities)) * 100.0, 2)


def compare_semantic_and_baseline(
    resume_text: str,
    job_description: str,
    *,
    enabled: bool,
    model_name: str = DEFAULT_MODEL,
) -> dict:
    """Compare baseline and optional semantic results without fake fallback."""
    baseline = match_resume_to_job(resume_text, job_description)
    if not enabled:
        return {
            "baseline": baseline,
            "semantic_similarity_score": None,
            "semantic_status": "disabled",
        }

    try:
        semantic_score = semantic_similarity(
            resume_text,
            job_description,
            model_name=model_name,
        )
    except SemanticUnavailableError as exc:
        return {
            "baseline": baseline,
            "semantic_similarity_score": None,
            "semantic_status": "unavailable",
            "semantic_error": str(exc),
        }
    return {
        "baseline": baseline,
        "semantic_similarity_score": semantic_score,
        "semantic_status": "available",
    }
