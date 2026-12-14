from src.preprocessing.text_cleaner import clean_text

text = "HELLO!!! I am a Python Developer. I know Java & SQL."

result = clean_text(text)

print("Original Text:", text)
print("Cleaned Text:", result)