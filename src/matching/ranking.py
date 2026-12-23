"""Candidate ranking and explainability."""

from src.matching.baseline_matcher import match_resume_to_job


def rank_resumes(
    job_description: str,
    resumes: list[dict],
) -> list[dict]:
    """Rank resumes against one job description."""
    ranked: list[dict] = []
    for resume in resumes:
        if "resume_id" not in resume or "resume_text" not in resume:
            raise ValueError("Each resume requires resume_id and resume_text")
        match = match_resume_to_job(resume["resume_text"], job_description)
        ranked.append(
            {
                "resume_id": resume["resume_id"],
                "rank": 0,
                "overall_match_score": match["overall_match_score"],
                "matched_skills": match["matched_skills"],
                "missing_skills": match["missing_skills"],
                "suggested_skills_to_learn": match["missing_skills"],
                "component_scores": match["component_scores"],
                "explanation": match["explanation"],
            }
        )

    ranked.sort(
        key=lambda item: (
            -item["overall_match_score"],
            str(item["resume_id"]),
        )
    )
    for index, item in enumerate(ranked, start=1):
        item["rank"] = index
    return ranked
