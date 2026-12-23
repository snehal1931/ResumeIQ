import pytest

from src.matching.baseline_matcher import (
    MatchWeights,
    calculate_text_similarity,
    match_resume_to_job,
)


def test_match_returns_normalized_scores_and_skills() -> None:
    job = "We need Python, SQL, and Docker experience."
    resume = "Python developer with SQL experience."

    result = match_resume_to_job(resume, job)

    assert result["matched_skills"] == ["Python", "SQL"]
    assert result["missing_skills"] == ["Docker"]
    assert result["skill_coverage_percentage"] == pytest.approx(66.67, rel=0.01)
    assert 0 <= result["overall_match_score"] <= 100
    assert 0 <= result["text_similarity_score"] <= 100


def test_empty_input_is_rejected() -> None:
    with pytest.raises(ValueError, match="non-empty"):
        match_resume_to_job("", "Python")


def test_no_recognized_job_skills_has_zero_coverage() -> None:
    result = match_resume_to_job("A general resume", "A general job")

    assert result["skill_coverage_percentage"] == 0
    assert result["matched_skills"] == []
    assert result["missing_skills"] == []


def test_custom_weights_are_used() -> None:
    result = match_resume_to_job(
        "Python",
        "Python",
        weights=MatchWeights(skill_coverage=1.0, text_similarity=0.0),
    )

    assert result["overall_match_score"] == 100


def test_similarity_is_between_zero_and_one_hundred() -> None:
    score = calculate_text_similarity(
        "Python SQL Docker",
        "Python SQL Docker",
    )

    assert score == 100
