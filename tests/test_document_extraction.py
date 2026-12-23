from pathlib import Path

import pymupdf
import pytest
from docx import Document

from src.extraction.document_extractor import extract_resume_text


def test_extract_pdf_text(tmp_path: Path) -> None:
    pdf_path = tmp_path / "resume.pdf"
    document = pymupdf.open()
    page = document.new_page()
    page.insert_text((72, 72), "Python developer with Docker experience")
    document.save(pdf_path)
    document.close()

    assert "Python" in extract_resume_text(pdf_path)


def test_extract_docx_text(tmp_path: Path) -> None:
    docx_path = tmp_path / "resume.docx"
    document = Document()
    document.add_paragraph("Java developer")
    document.add_table(rows=1, cols=2)
    document.tables[0].cell(0, 0).text = "Spring Boot"
    document.tables[0].cell(0, 1).text = "PostgreSQL"
    document.save(docx_path)

    text = extract_resume_text(docx_path)
    assert "Java developer" in text
    assert "Spring Boot" in text


def test_rejects_invalid_extension(tmp_path: Path) -> None:
    path = tmp_path / "resume.txt"
    path.write_text("not a resume", encoding="utf-8")

    with pytest.raises(ValueError, match="PDF and DOCX"):
        extract_resume_text(path)


def test_rejects_empty_document(tmp_path: Path) -> None:
    path = tmp_path / "resume.docx"
    path.write_bytes(b"")

    with pytest.raises(ValueError, match="empty"):
        extract_resume_text(path)
