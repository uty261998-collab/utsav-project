import os
path = r'f:\Trust_Web\website.html'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()
idx = content.find('Login <span class="caret">')
if idx != -1:
    print(content[idx-100:idx+300])
else:
    print("Not found")
