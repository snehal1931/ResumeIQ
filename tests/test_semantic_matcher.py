from src.matching.semantic_matcher import (
    SemanticUnavailableError,
    chunk_text,
    compare_semantic_and_baseline,
)


def test_chunk_text_preserves_overlap() -> None:
    chunks = chunk_text("abcdefghij", max_chars=6, overlap=2)

    assert chunks == ["abcdef", "efghij"]


def test_disabled_semantic_returns_explicit_status() -> None:
    result = compare_semantic_and_baseline(
        "Python",
        "Python",
        enabled=False,
    )

    assert result["semantic_status"] == "disabled"
    assert result["semantic_similarity_score"] is None


def test_unavailable_semantic_does_not_replace_baseline() -> None:
    result = compare_semantic_and_baseline(
        "Python",
        "Python",
        enabled=True,
    )

    assert result["semantic_status"] == "unavailable"
    assert result["semantic_similarity_score"] is None
    assert result["baseline"]["overall_match_score"] == 100
