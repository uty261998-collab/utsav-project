import re

with open('student-dashboard.html', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Remove the rogue block in the middle of renderBookings (lines 356 to 394)
# The block starts with "  function submitStory() {" and ends with "\n\n\n\n\n    const statusMap = {"
rogue_pattern = r'  function submitStory\(\) \{.*?</script>\s*</body>\s*</html>\s*'
content = re.sub(rogue_pattern, '', content, count=1, flags=re.DOTALL)

# 2. Add the real submitStory() at the end, replacing the old one
real_submit_story = """
  async function submitStory() {
    const photoInput = document.getElementById('storyPhoto');
    const name = document.getElementById('storyName').value.trim();
    const details = document.getElementById('storyDetails').value.trim();
    const achievement = document.getElementById('storyAchievement').value.trim();
    const text = document.getElementById('storyText').value.trim();

    if(!name || !details || !achievement || !text) {
      alert('Please fill out all required fields.');
      return;
    }

    const btn = document.getElementById('storySubmitBtn');
    btn.disabled = true;
    btn.innerText = 'Submitting...';

    const formData = new FormData();
    formData.append('studentName', name);
    formData.append('studentDetails', details);
    formData.append('achievementTag', achievement);
    formData.append('story', text);
    
    if (photoInput.files.length > 0) {
      formData.append('photo', photoInput.files[0]);
    }

    const token = localStorage.getItem('vpt_student_token');

    try {
      const res = await fetch('http://localhost:8080/api/stories/submit', {
        method: 'POST',
        headers: {
          'Authorization': 'Bearer ' + token
        },
        body: formData
      });

      if(res.ok) {
        document.getElementById('storyMsg').style.display = 'block';
        document.getElementById('storyMsg').innerText = '? Story submitted successfully! It will appear on the homepage once approved.';
        document.getElementById('storyMsg').style.color = 'var(--emerald)';
        
        // clear fields
        document.getElementById('storyName').value = '';
        document.getElementById('storyDetails').value = '';
        document.getElementById('storyAchievement').value = '';
        document.getElementById('storyText').value = '';
        if (photoInput) photoInput.value = '';
      } else {
        document.getElementById('storyMsg').style.display = 'block';
        document.getElementById('storyMsg').innerText = '? Failed to submit story. Please try again.';
        document.getElementById('storyMsg').style.color = 'red';
      }
    } catch (e) {
      console.error(e);
      document.getElementById('storyMsg').style.display = 'block';
      document.getElementById('storyMsg').innerText = '? Network error.';
      document.getElementById('storyMsg').style.color = 'red';
    } finally {
      btn.disabled = false;
      btn.innerText = 'Submit Story';
    }
  }
</script>
</body>
</html>
"""

# Replace the last submitStory function and the end tags
old_submit_story = r'  function submitStory\(\) \{.*?</script>\s*</body>\s*</html>'
content = re.sub(old_submit_story, real_submit_story.strip(), content, flags=re.DOTALL)

with open('student-dashboard.html', 'w', encoding='utf-8') as f:
    f.write(content)
