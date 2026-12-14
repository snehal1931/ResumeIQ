import pymupdf
from pathlib import Path


def extract_text(pdf_path):

    pdf_path = Path(pdf_path)

    # Check whether file exists
    if not pdf_path.exists():
        print("Error: File does not exist.")
        return None

    # Check file extension
    if pdf_path.suffix.lower() != ".pdf":
        print("Error: File must be a PDF.")
        return None

    try:
        extracted_text = ""

        with pymupdf.open(pdf_path) as doc:
            for page in doc:
                extracted_text += page.get_text()

        # Check whether PDF contains extractable text
        if not extracted_text.strip():
            print("Warning: No extractable text found. PDF may be scanned.")
            return ""

        return extracted_text

    except Exception as e:
        print(f"Error extracting PDF: {e}")
        return None