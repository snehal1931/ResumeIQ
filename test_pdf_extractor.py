# import pymupdf
# from src.extraction.pdf_extractor import extract_text

# # Create a sample PDF
# doc = pymupdf.open()

# page1 = doc.new_page()
# page1.insert_text((50, 50), "Page 1: Personal Details")

# page2 = doc.new_page()
# page2.insert_text((50, 50), "Page 2: Education and Skills")

# page3 = doc.new_page()
# page3.insert_text((50, 50), "Page 3: Projects and Experience")

# doc.save("sample.pdf")
# doc.close()

# # Extract text from all pages
# result = extract_text("sample.pdf")

# print("Extracted Resume Text:")
# print(result)


from src.extraction.pdf_extractor import extract_text

# Test 1: Missing file
print("\nTest 1: Missing PDF")
print(extract_text("missing.pdf"))

# Test 2: Wrong extension
print("\nTest 2: Wrong file type")
print(extract_text("resume.txt"))

# Test 3: Valid PDF
print("\nTest 3: Valid PDF")
print(extract_text("sample.pdf"))