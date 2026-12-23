"""Validated resume document extraction."""

from pathlib import Path

from src.extraction.docx_extractor import extract_docx_text
from src.extraction.pdf_extractor import extract_text

SUPPORTED_EXTENSIONS = {".pdf", ".docx"}
DEFAULT_MAX_UPLOAD_BYTES = 10 * 1024 * 1024


def validate_document(path: str | Path, max_bytes: int = DEFAULT_MAX_UPLOAD_BYTES) -> Path:
    """Validate a resume document path, type, size, and readability."""
    document_path = Path(path)
    if not document_path.exists():
        raise FileNotFoundError(f"Document does not exist: {document_path}")
    if not document_path.is_file():
        raise ValueError("The upload path must point to a file")
    if document_path.suffix.lower() not in SUPPORTED_EXTENSIONS:
        raise ValueError("Only PDF and DOCX resume files are supported")
    if document_path.stat().st_size <= 0:
        raise ValueError("The resume file is empty")
    if document_path.stat().st_size > max_bytes:
        raise ValueError(f"Resume exceeds the {max_bytes} byte upload limit")
    return document_path


def extract_resume_text(
    path: str | Path,
    max_bytes: int = DEFAULT_MAX_UPLOAD_BYTES,
) -> str:
    """Extract text from a validated PDF or DOCX resume."""
    document_path = validate_document(path, max_bytes)
    extension = document_path.suffix.lower()

    if extension == ".pdf":
        text = extract_text(document_path)
        if text is None:
            raise ValueError("The PDF could not be read")
    else:
        text = extract_docx_text(document_path)

    if not text or not text.strip():
        raise ValueError("No extractable text was found; OCR may be required")
    return text
