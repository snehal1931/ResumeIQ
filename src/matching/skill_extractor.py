"""Boundary-aware technical skill extraction."""

import json
import re
from pathlib import Path

SKILLS_PATH = Path(__file__).with_name("skills.json")


def load_skill_dictionary(path: str | Path = SKILLS_PATH) -> dict[str, list[str]]:
    """Load canonical skill names and aliases from JSON."""
    with Path(path).open("r", encoding="utf-8") as skill_file:
        skills = json.load(skill_file)
    if not isinstance(skills, dict):
        raise ValueError("Skill dictionary must be a JSON object")
    return skills


def _boundary_pattern(alias: str) -> re.Pattern[str]:
    escaped = re.escape(alias.lower())
    trailing_exclusion = r"[a-z0-9+#]" if alias.lower() == "c" else r"[a-z0-9]"
    return re.compile(
        rf"(?<![a-z0-9]){escaped}(?!{trailing_exclusion})",
        re.IGNORECASE,
    )


def extract_skills(
    text: str,
    dictionary: dict[str, list[str]] | None = None,
) -> list[str]:
    """Extract unique canonical skills using case-insensitive boundary matching."""
    if not isinstance(text, str):
        raise TypeError("Text must be a string")
    dictionary = dictionary or load_skill_dictionary()
    found: set[str] = set()

    for canonical_name, aliases in dictionary.items():
        if any(_boundary_pattern(alias).search(text) for alias in aliases):
            found.add(canonical_name)

    return sorted(found)
