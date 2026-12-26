const API_BASE = "http://localhost:8080";
let allStories = [];

async function fetchStories() {
  try {
    const e = await fetch(`${API_BASE}/api/stories`);
    allStories = await e.json();
    renderStories();
  } catch (e) {
    console.error("Failed to fetch stories", e);
    document.getElementById("storiesGrid").innerHTML = '<div class="no-results">Error loading success stories. Please try again later.</div>';
  }
}

function renderStories() {
  const e = document.getElementById("storiesGrid");
  if (!e) return;
  
  let t = allStories;
  const searchInput = document.getElementById("searchInput")?.value.toLowerCase() || "";
  
  if (searchInput) {
      t = t.filter(s => 
          (s.studentName && s.studentName.toLowerCase().includes(searchInput)) || 
          (s.story && s.story.toLowerCase().includes(searchInput))
      );
  }
  
  // We can just render them directly. The sorting logic isn't heavily needed here but we can leave it.
  
  const o = ["#E0832E", "#1C7A4D", "#16243F", "#3b82f6"];

  if (t && t.length !== 0) {
      e.innerHTML = t.map((s, index) => {
        let color = s.color || o[index % o.length];
        
        let mediaHtml = "";
        if (s.videoName) {
            mediaHtml = `
              <video src="${API_BASE}/uploads/${s.videoName}" class="insta-reel-media" style="width: 100%; height: 300px; object-fit: cover;" playsinline loop onclick="toggleReelVideo(this)"></video>
              <div class="insta-reel-play-btn" onclick="toggleReelVideo(this.previousElementSibling)" style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); cursor: pointer; color: white; opacity: 0.8; z-index: 2;">
                <svg viewBox="0 0 24 24" width="48" height="48" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
              </div>
            `;
        } else if (s.photoName) {
            mediaHtml = `<img src="${API_BASE}/uploads/${s.photoName}" alt="${s.studentName}" class="insta-reel-media" style="width: 100%; height: 300px; object-fit: cover;" loading="lazy">`;
        } else {
            mediaHtml = `<div class="insta-reel-media story-avatar" style="width: 100%; height: 300px; display: flex; align-items: center; justify-content: center; font-size: 5rem; color: #fff; background: ${color};">${(s.studentName || "S").charAt(0).toUpperCase()}</div>`;
        }

        return `
      <div class="story-card" style="background: #fff; border: 1px solid #e0e0e0; border-radius: 8px; overflow: hidden; position: relative; display: flex; flex-direction: column;">
        <div style="position: relative;">
            ${mediaHtml}
        </div>
        <div style="padding: 20px; text-align: left; flex: 1;">
          <span class="insta-reel-tag" style="background: ${color}; color: #fff; padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; display: inline-block; margin-bottom: 12px;">${s.achievementTag || "Success"}</span>
          <h3 style="color: var(--indigo-deep); margin-bottom: 8px; font-size: 20px;">${s.studentName}</h3>
          ${s.studentDetails ? `<p style="color: #666; font-size: 15px; margin-bottom: 12px; font-weight: 500;">${s.studentDetails}</p>` : ''}
          <div style="color: #444; font-size: 15px; font-style: italic; line-height: 1.5; margin-top: auto;">"${s.story}"</div>
        </div>
      </div>
    `;
      }).join("");
      document.getElementById("resultCount").textContent = `Showing ${t.length} Stories`;
  } else {
      e.innerHTML = '<div class="no-results">No stories found.</div>';
      document.getElementById("resultCount").textContent = "Showing 0 Stories";
  }
}

function toggleReelVideo(e) {
  const t = e.nextElementSibling;
  if (e.paused) {
    e.play();
    if (t && t.classList.contains("insta-reel-play-btn")) {
      t.style.opacity = "0";
      t.style.pointerEvents = "none";
    }
  } else {
    e.pause();
    if (t && t.classList.contains("insta-reel-play-btn")) {
      t.style.opacity = "1";
      t.style.pointerEvents = "auto";
    }
  }
}

document.addEventListener("DOMContentLoaded", fetchStories);
