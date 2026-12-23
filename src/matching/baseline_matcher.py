"""Transparent TF-IDF and skill-coverage resume matching."""

from dataclasses import dataclass

from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

from src.matching.skill_extractor import extract_skills
from src.preprocessing.text_cleaner import preprocess_text


@dataclass(frozen=True)
class MatchWeights:
    """Weights used for the overall score."""

    skill_coverage: float = 0.60
    text_similarity: float = 0.40


def _validate_text(text: str, label: str) -> None:
    if not isinstance(text, str) or not text.strip():
        raise ValueError(f"{label} must contain non-empty text")


def calculate_text_similarity(resume_text: str, job_text: str) -> float:
    """Calculate TF-IDF cosine similarity on a shared corpus."""
    _validate_text(resume_text, "Resume")
    _validate_text(job_text, "Job description")

    vectorizer = TfidfVectorizer(
        ngram_range=(1, 2),
        lowercase=True,
        token_pattern=r"(?u)\b[\w+#.-]+\b",
    )
    matrix = vectorizer.fit_transform(
        [preprocess_text(job_text), preprocess_text(resume_text)]
    )
    similarity = cosine_similarity(matrix[0], matrix[1])[0][0]
    return round(float(similarity) * 100.0, 2)


def match_resume_to_job(
    resume_text: str,
    job_description: str,
    weights: MatchWeights = MatchWeights(),
) -> dict:
    """Match one resume against a job description."""
    _validate_text(resume_text, "Resume")
    _validate_text(job_description, "Job description")

    job_skills = set(extract_skills(job_description))
    resume_skills = set(extract_skills(resume_text))
    matched = sorted(job_skills & resume_skills)
    missing = sorted(job_skills - resume_skills)
    skill_coverage = (
        len(matched) / len(job_skills) * 100.0 if job_skills else 0.0
    )
    text_similarity = calculate_text_similarity(resume_text, job_description)
    overall = (
        weights.skill_coverage * skill_coverage
        + weights.text_similarity * text_similarity
    )

    if not job_skills:
        explanation = (
            "No recognized technical skills were found in the job description; "
            "the score is based on text similarity only."
        )
    elif matched:
        explanation = (
            f"The resume matches {len(matched)} of {len(job_skills)} "
            "recognized job skills and has a TF-IDF text similarity score."
        )
    else:
        explanation = (
            "No recognized job skills were found in the resume; "
            "the overall score reflects text similarity."
        )

    return {
        "overall_match_score": round(overall, 2),
        "text_similarity_score": text_similarity,
        "skill_coverage_percentage": round(skill_coverage, 2),
        "matched_skills": matched,
        "missing_skills": missing,
        "component_scores": {
            "skill_coverage": round(skill_coverage, 2),
            "tfidf_similarity": text_similarity,
        },
        "explanation": explanation,
        "score_formula": (
            "60% skill coverage + 40% TF-IDF cosine similarity"
        ),
        "limitations": (
            "The baseline is lexical and advisory; it may miss synonyms and "
            "does not assess experience quality or protected characteristics."
        ),
    }
