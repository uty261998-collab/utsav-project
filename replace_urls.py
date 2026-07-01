import os
import re

directory = r'f:\Trust_Web'
html_files = [f for f in os.listdir(directory) if f.endswith('.html')]

for filename in html_files:
    filepath = os.path.join(directory, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    original_content = content

    # Add const API_BASE to the top of the first script block if it's not already there
    # or just let it be defined where needed. Actually, let's inject it right after <script> tags that contain localhost
    
    if 'localhost:8080' in content:
        # replace backtick strings first: http://localhost:8080/something -> ${API_BASE}/something
        content = content.replace('http://localhost:8080/', '${API_BASE}/')
        
        # replace single quote strings: 'http://localhost:8080/something' -> API_BASE + '/something'
        content = content.replace("'http://localhost:8080/", "API_BASE + '/")
        
        # replace double quote strings: "http://localhost:8080/something" -> API_BASE + "/something"
        # Be careful about HTML attributes like action="http://localhost:8080..." 
        # For HTML attributes we cannot use JS variables easily without client-side JS manipulation.
        
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
