import re

with open('mentor-admin.html', 'r', encoding='utf-8') as f:
    content = f.read()

old_block = r'''        grid.innerHTML = data.map\(s => `
          <article class="card">
            <div class="card-head">
              <div class="avatar" style="background:\$\{s.color \|\| 'var\(--saffron\)'\}">\$\{initials\(s.studentName\)\}</div>'''

new_block = '''        grid.innerHTML = data.map(s => {
          let avatarHtml = `<div class="avatar" style="background:${s.color || 'var(--saffron)'}">${initials(s.studentName)}</div>`;
          if (s.photoName) {
            avatarHtml = `<img src="http://localhost:8080/uploads/${s.photoName}" alt="Photo" class="avatar" style="object-fit:cover; border-radius:50%; width:48px; height:48px;">`;
          }
          return `
          <article class="card">
            <div class="card-head">
              ${avatarHtml}'''

content = re.sub(old_block, new_block, content)

old_end = r'''              </div>
            </div>
          </article>
        `\)\.join\(''\);'''

new_end = '''              </div>
            </div>
          </article>
        `}).join('');'''

content = re.sub(old_end, new_end, content)

with open('mentor-admin.html', 'w', encoding='utf-8') as f:
    f.write(content)
