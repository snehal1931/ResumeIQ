"""FastAPI endpoints for the ResumeIQ NLP service."""

import os
import tempfile
from pathlib import Path

from fastapi import FastAPI, File, HTTPException, UploadFile
from pydantic import BaseModel, Field

from src.extraction.document_extractor import (
    DEFAULT_MAX_UPLOAD_BYTES,
    SUPPORTED_EXTENSIONS,
    extract_resume_text,
)
from src.matching.baseline_matcher import match_resume_to_job
from src.matching.ranking import rank_resumes
from src.matching.semantic_matcher import compare_semantic_and_baseline
from src.matching.skill_extractor import extract_skills

app = FastAPI(
    title="ResumeIQ NLP Service",
    description="Resume extraction, matching, and ranking API",
)
MAX_UPLOAD_BYTES = int(
    os.getenv("MAX_UPLOAD_BYTES", str(DEFAULT_MAX_UPLOAD_BYTES))
)


class MatchRequest(BaseModel):
    resume_text: str = Field(min_length=1)
    job_description: str = Field(min_length=1)


class ResumeInput(BaseModel):
    resume_id: str = Field(min_length=1)
    resume_text: str = Field(min_length=1)


class RankRequest(BaseModel):
    job_description: str = Field(min_length=1)
    resumes: list[ResumeInput] = Field(min_length=1)


class SkillsRequest(BaseModel):
    text: str = Field(min_length=1)


class SemanticMatchRequest(MatchRequest):
    enabled: bool = False
    model_name: str = "all-MiniLM-L6-v2"


@app.get("/health")
def health() -> dict[str, str]:
    """Return service health."""
    return {"status": "ok", "service": "resumeiq-nlp"}


@app.post("/match")
def match_resume(request: MatchRequest) -> dict:
    """Match one resume against one job description."""
    try:
        return match_resume_to_job(
            request.resume_text,
            request.job_description,
        )
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc


@app.post("/skills")
def extract_technical_skills(request: SkillsRequest) -> dict:
    """Extract canonical technical skills from text."""
    return {"skills": extract_skills(request.text)}


@app.post("/semantic-match")
def semantic_match(request: SemanticMatchRequest) -> dict:
    """Compare baseline matching with optional semantic matching."""
    try:
        return compare_semantic_and_baseline(
            request.resume_text,
            request.job_description,
            enabled=request.enabled,
            model_name=request.model_name,
        )
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc


@app.post("/rank")
def rank_candidates(request: RankRequest) -> dict:
    """Rank multiple resumes against one job description."""
    try:
        results = rank_resumes(
            request.job_description,
            [resume.model_dump() for resume in request.resumes],
        )
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
    return {"ranked_resumes": results}


@app.post("/extract-upload")
async def extract_upload(
    file: UploadFile = File(...),
) -> dict:
    """Extract text from an uploaded PDF or DOCX resume."""
    filename = file.filename or ""
    extension = Path(filename).suffix.lower()
    if extension not in SUPPORTED_EXTENSIONS:
        raise HTTPException(
            status_code=400,
            detail="Only PDF and DOCX resume files are supported",
        )

    with tempfile.TemporaryDirectory(prefix="resumeiq-") as temporary_dir:
        destination = Path(temporary_dir) / f"resume{extension}"
        written = 0
        with destination.open("wb") as destination_file:
            while chunk := await file.read(1024 * 1024):
                written += len(chunk)
                if written > MAX_UPLOAD_BYTES:
                    raise HTTPException(
                        status_code=413,
                        detail=f"Resume exceeds the {MAX_UPLOAD_BYTES} byte limit",
                    )
                destination_file.write(chunk)

        try:
            text = extract_resume_text(destination, MAX_UPLOAD_BYTES)
        except (FileNotFoundError, ValueError) as exc:
            raise HTTPException(status_code=400, detail=str(exc)) from exc

    return {
        "text": text,
        "character_count": len(text),
        "ocr_required": False,
    }
