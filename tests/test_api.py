from io import BytesIO

from fastapi.testclient import TestClient
from docx import Document

from src.api.main import app

client = TestClient(app)


def test_health_endpoint() -> None:
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_match_endpoint() -> None:
    response = client.post(
        "/match",
        json={
            "resume_text": "Python and SQL developer",
            "job_description": "Python, SQL, and Docker",
        },
    )

    assert response.status_code == 200
    assert response.json()["matched_skills"] == ["Python", "SQL"]


def test_rank_endpoint() -> None:
    response = client.post(
        "/rank",
        json={
            "job_description": "Python SQL",
            "resumes": [
                {"resume_id": "one", "resume_text": "Python"},
                {"resume_id": "two", "resume_text": "Python SQL"},
            ],
        },
    )

    assert response.status_code == 200
    assert response.json()["ranked_resumes"][0]["resume_id"] == "two"


def test_extract_upload_endpoint() -> None:
    document = Document()
    document.add_paragraph("Python developer")
    stream = BytesIO()
    document.save(stream)

    response = client.post(
        "/extract-upload",
        files={"file": ("resume.docx", stream.getvalue(), "application/docx")},
    )

    assert response.status_code == 200
    assert "Python" in response.json()["text"]


def test_semantic_match_can_be_explicitly_disabled() -> None:
    response = client.post(
        "/semantic-match",
        json={
            "resume_text": "Python",
            "job_description": "Python",
            "enabled": False,
        },
    )

    assert response.status_code == 200
    assert response.json()["semantic_status"] == "disabled"
