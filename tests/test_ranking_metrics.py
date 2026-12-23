from src.evaluation.ranking_metrics import evaluate_ranking


def test_synthetic_ranking_metrics() -> None:
    metrics = evaluate_ranking(
        ["strong", "weak", "medium"],
        {"strong", "medium"},
        k=3,
    )

    assert metrics["precision_at_k"] == 2 / 3
    assert metrics["recall_at_k"] == 1
    assert 0 <= metrics["ndcg_at_k"] <= 1
