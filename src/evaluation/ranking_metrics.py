"""Ranking metrics for explicitly labeled synthetic judgments."""

import math


def precision_at_k(ranked_ids: list[str], relevant_ids: set[str], k: int) -> float:
    """Calculate precision at K."""
    if k <= 0:
        raise ValueError("K must be greater than zero")
    top_k = ranked_ids[:k]
    return sum(item in relevant_ids for item in top_k) / len(top_k) if top_k else 0.0


def recall_at_k(ranked_ids: list[str], relevant_ids: set[str], k: int) -> float:
    """Calculate recall at K."""
    if k <= 0:
        raise ValueError("K must be greater than zero")
    if not relevant_ids:
        return 0.0
    top_k = ranked_ids[:k]
    return sum(item in relevant_ids for item in top_k) / len(relevant_ids)


def ndcg_at_k(ranked_ids: list[str], relevant_ids: set[str], k: int) -> float:
    """Calculate NDCG at K with binary relevance judgments."""
    if k <= 0:
        raise ValueError("K must be greater than zero")
    dcg = sum(
        (1.0 / math.log2(index + 2))
        for index, item in enumerate(ranked_ids[:k])
        if item in relevant_ids
    )
    ideal_count = min(k, len(relevant_ids))
    ideal_dcg = sum(
        1.0 / math.log2(index + 2)
        for index in range(ideal_count)
    )
    return dcg / ideal_dcg if ideal_dcg else 0.0


def evaluate_ranking(
    ranked_ids: list[str],
    relevant_ids: set[str],
    k: int,
) -> dict[str, float]:
    """Return all supported metrics for one explicitly labeled ranking."""
    return {
        "precision_at_k": precision_at_k(ranked_ids, relevant_ids, k),
        "recall_at_k": recall_at_k(ranked_ids, relevant_ids, k),
        "ndcg_at_k": ndcg_at_k(ranked_ids, relevant_ids, k),
    }
