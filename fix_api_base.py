import os

directory = r'f:\Trust_Web'
html_files = [f for f in os.listdir(directory) if f.endswith('.html')]

for filename in html_files:
    filepath = os.path.join(directory, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # Fix const API_BASE
    content = content.replace("const API_BASE = '/api/mentors';", "const API_BASE_MENTORS = API_BASE + '/api/mentors';")
    content = content.replace("const API_BASE = API_BASE + '/api/mentors';", "const API_BASE_MENTORS = API_BASE + '/api/mentors';")
    
    # We might need to change any other uses of the old local API_BASE in those files. Let's just fix it globally if it exists.
    # We need to replace all uses of the old local API_BASE to API_BASE_MENTORS in mentor-profile.html and mentor-register.html
    # but wait, maybe they use API_BASE everywhere in that script? Let's check.
    
