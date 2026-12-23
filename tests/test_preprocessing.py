from src.preprocessing.text_cleaner import clean_text, preprocess_text, tokenize


def test_preserves_technical_terms() -> None:
    text = "I use C++, C#, .NET, Node.js and scikit-learn."
    result = clean_text(text)

    assert "c++" in result
    assert "c#" in result
    assert ".net" in result
    assert "node.js" in result
    assert "scikit-learn" in result


def test_removes_stopwords_and_normalizes_whitespace() -> None:
    result = preprocess_text("  The Python developer is working   with APIs ")

    assert result == "python developer work api"


def test_tokenization_handles_punctuation() -> None:
    assert tokenize("Python, JavaScript; Spring Boot") == [
        "python",
        "javascript",
        "spring",
        "boot",
    ]
