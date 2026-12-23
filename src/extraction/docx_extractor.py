"""DOCX text extraction."""

from pathlib import Path

from docx import Document


def extract_docx_text(docx_path: str | Path) -> str:
    """Extract paragraph and table text from a DOCX file."""
    path = Path(docx_path)
    if not path.exists():
        raise FileNotFoundError(f"DOCX file does not exist: {path}")
    if path.suffix.lower() != ".docx":
        raise ValueError("File must have a .docx extension")

    try:
        document = Document(path)
    except Exception as exc:
        raise ValueError("The DOCX file is invalid or corrupted") from exc

    parts: list[str] = []
    for paragraph in document.paragraphs:
        if paragraph.text.strip():
            parts.append(paragraph.text.strip())

    for table in document.tables:
        for row in table.rows:
            cells = [cell.text.strip() for cell in row.cells if cell.text.strip()]
            if cells:
                parts.append(" | ".join(cells))

    return "\n".join(parts)
