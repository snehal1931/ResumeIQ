"""Text preprocessing helpers that preserve technical terms."""

import re

TECHNICAL_TOKEN_PATTERN = re.compile(
    r"(?:c\+\+|c#|\.net|node\.js|scikit-learn|"
    r"[a-z0-9]+(?:[.+#-][a-z0-9]+)*)",
    re.IGNORECASE,
)
STOPWORDS = {
    "a",
    "an",
    "and",
    "are",
    "as",
    "at",
    "be",
    "by",
    "for",
    "from",
    "in",
    "is",
    "it",
    "of",
    "on",
    "or",
    "that",
    "the",
    "to",
    "with",
}


def lowercase(text: str) -> str:
    """Convert text to lowercase."""
    return text.lower()


def normalize_whitespace(text: str) -> str:
    """Normalize whitespace without removing meaningful punctuation."""
    return re.sub(r"\s+", " ", text).strip()


def tokenize(text: str) -> list[str]:
    """Tokenize text while preserving technical terms containing punctuation."""
    return TECHNICAL_TOKEN_PATTERN.findall(lowercase(text))


def remove_stopwords(tokens: list[str]) -> list[str]:
    """Remove common English stopwords while retaining technical tokens."""
    return [token for token in tokens if token not in STOPWORDS]


def lemmatize_token(token: str) -> str:
    """Apply a small deterministic lemmatizer for common English suffixes."""
    if any(character in token for character in ".+#-"):
        return token
    if token.endswith("ies") and len(token) > 4:
        return token[:-3] + "y"
    if token.endswith("ing") and len(token) > 5:
        return token[:-3]
    if token.endswith("ed") and len(token) > 4:
        return token[:-2]
    if token.endswith("s") and len(token) > 3:
        return token[:-1]
    return token


def lemmatize(tokens: list[str]) -> list[str]:
    """Lemmatize a list of tokens."""
    return [lemmatize_token(token) for token in tokens]


def preprocess_text(
    text: str,
    *,
    remove_stop_words: bool = True,
    apply_lemmatization: bool = True,
) -> str:
    """Create processed text while keeping meaningful technical tokens."""
    if not isinstance(text, str):
        raise TypeError("Text must be a string")
    tokens = tokenize(normalize_whitespace(text))
    if remove_stop_words:
        tokens = remove_stopwords(tokens)
    if apply_lemmatization:
        tokens = lemmatize(tokens)
    return " ".join(tokens)


def clean_text(text: str) -> str:
    """Backward-compatible cleaner for existing callers."""
    return preprocess_text(text)