import re

with open('website.html', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Remove the "Submit Your Success Story" button block
btn_pattern = r'<div style="text-align:center; margin-top:40px;">\s*<a href="\./submit-story\.html".*?</a>\s*</div>'
content = re.sub(btn_pattern, '', content, flags=re.DOTALL)

# 2. Update loadStories to handle photoName
old_render = r'''let initial = \(s\.studentName \|\| 'S'\)\.charAt\(0\)\.toUpperCase\(\);.*?<div style="width:48px;height:48px;border-radius:50%;background:rgba\(0,0,0,0\.05\);color:\$\{color\};display:flex;align-items:center;justify-content:center;font-weight:700;font-size:18px;border:1px solid \n\$\{color\};">\$\{initial\}</div>'''

new_render = '''let initial = (s.studentName || 'S').charAt(0).toUpperCase();
            let avatarHtml = `<div style="width:48px;height:48px;border-radius:50%;background:rgba(0,0,0,0.05);color:${color};display:flex;align-items:center;justify-content:center;font-weight:700;font-size:18px;border:1px solid ${color};">${initial}</div>`;
            if (s.photoName) {
                avatarHtml = `<img src="http://localhost:8080/uploads/${s.photoName}" style="width:48px;height:48px;border-radius:50%;object-fit:cover;border:1px solid ${color};" />`;
            }'''

# Replace the specific avatar HTML chunk inside the template literal
content = content.replace(
'''<div style="width:48px;height:48px;border-radius:50%;background:rgba(0,0,0,0.05);color:${color};display:flex;align-items:center;justify-content:center;font-weight:700;font-size:18px;border:1px solid 
${color};">${initial}</div>''', 
'''${avatarHtml}''')

content = content.replace(
'''let initial = (s.studentName || 'S').charAt(0).toUpperCase();''',
new_render)

with open('website.html', 'w', encoding='utf-8') as f:
    f.write(content)
