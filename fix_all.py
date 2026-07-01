import os
import re

directory = r'f:\Trust_Web'
html_files = [f for f in os.listdir(directory) if f.endswith('.html')]

injection = '\n  <script>var API_BASE = window.API_BASE_URL || "https://api.utsavpath.org";</script>\n'

for filename in html_files:
    filepath = os.path.join(directory, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # Inject into <head> right before </head>
    if 'var API_BASE =' not in content:
        content = content.replace('</head>', injection + '</head>')
        
    # Fix the const API_BASE = ... issue
    # Since we injected var API_BASE, we can't redefine API_BASE with const in the same scope easily if it's top level,
    # but since it's a separate script block, let's just rename it to MENTOR_API_BASE
    content = content.replace("const API_BASE = '/api/mentors';", "const MENTOR_API_BASE = API_BASE + '/api/mentors';")
    content = content.replace("const API_BASE = API_BASE + '/api/mentors';", "const MENTOR_API_BASE = API_BASE + '/api/mentors';")
    
    # We must also replace the usage of API_BASE in those files if they meant MENTOR_API_BASE
    # In mentor-profile.html:
    if 'mentor-profile.html' in filename or 'mentor-register.html' in filename:
        # replace fetch(${API_BASE}/something) with fetch(${MENTOR_API_BASE}/something) where it was previously using the local API_BASE?
        # Actually, in mentor-register.html, the old code was: fetch(${API_BASE}/verify-otp)
        # So we should replace ${API_BASE} with ${MENTOR_API_BASE} BUT we don't want to replace it for things that shouldn't use it.
        # Let's just manually replace those lines.
        content = content.replace("fetch(${API_BASE}/", "fetch(${MENTOR_API_BASE}/")
        # Wait, if they do ${API_BASE}/api/quotes, that would become MENTOR_API_BASE/api/quotes which is wrong.
        # But mentor-register.html only hits mentor API endpoints! Same for mentor-profile.html (except maybe uploads, but I'll check).
        
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
