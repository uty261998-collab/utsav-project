import os

directory = r'f:\Trust_Web'
html_files = [f for f in os.listdir(directory) if f.endswith('.html')]

for filename in html_files:
    filepath = os.path.join(directory, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # Replace '${API_BASE} with API_BASE + '
    content = content.replace("'" + "${API_BASE}", "API_BASE + '")
    
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
