from src.matching.skill_extractor import extract_skills


def test_extracts_unique_skills_case_insensitively() -> None:
    text = "PYTHON, python, Java, Spring Boot, PostgreSQL"

    assert extract_skills(text) == ["Java", "PostgreSQL", "Python", "Spring Boot"]


def test_java_does_not_match_javascript() -> None:
    assert extract_skills("JavaScript and Java") == ["Java", "JavaScript"]
    assert extract_skills("JavaScript") == ["JavaScript"]


def test_c_does_not_match_other_words() -> None:
    assert extract_skills("C is used in C++ and C#") == ["C", "C#", "C++"]
    assert extract_skills("scikit-learn") == ["scikit-learn"]
