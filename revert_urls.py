import os

directory = r'f:\Trust_Web'
html_files = [f for f in os.listdir(directory) if f.endswith('.html')]

for filename in html_files:
    filepath = os.path.join(directory, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 1. Remove the injected script
    content = content.replace('<script>var API_BASE = window.API_BASE_URL || "https://api.utsavpath.org";</script>\n', '')
    content = content.replace('<script>var API_BASE = window.API_BASE_URL || "https://api.utsavpath.org";</script>', '')

    # 2. Revert backticks: `${API_BASE}` to `http://localhost:8080`
    content = content.replace('${API_BASE}', 'http://localhost:8080')
    
    # 3. Revert API_BASE + ' to 'http://localhost:8080
    content = content.replace("API_BASE + '", "'http://localhost:8080")
    content = content.replace('API_BASE + "', '"http://localhost:8080')
    
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
