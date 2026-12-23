from src.matching.ranking import rank_resumes


def test_ranks_multiple_resumes_by_overall_score() -> None:
    job = "Python, SQL, Docker"
    resumes = [
        {"resume_id": "basic", "resume_text": "Python"},
        {"resume_id": "strong", "resume_text": "Python SQL Docker"},
        {"resume_id": "none", "resume_text": "Marketing"},
    ]

    result = rank_resumes(job, resumes)

    assert [item["resume_id"] for item in result] == [
        "strong",
        "basic",
        "none",
    ]
    assert [item["rank"] for item in result] == [1, 2, 3]
    assert result[0]["suggested_skills_to_learn"] == []
