const API_BASE = "http://localhost:8080";
let allToppers = [];

async function fetchToppers() {
  try {
    const e = await fetch(`${API_BASE}/api/toppers`);
    allToppers = await e.json();
    populateDropdowns();
    renderToppers();
  } catch (e) {
    console.error("Failed to fetch toppers", e);
    document.getElementById("toppersGrid").innerHTML = '<div class="no-results">Error loading toppers. Please try again later.</div>';
  }
}

function populateDropdowns() {
    const states = new Set();
    const districts = new Set();
    const colleges = new Set();

    allToppers.forEach(t => {
        if (t.state) states.add(t.state);
        if (t.district) districts.add(t.district);
        if (t.college) colleges.add(t.college);
    });

    const stateSelect = document.getElementById("filterState");
    const districtSelect = document.getElementById("filterDistrict");
    const collegeSelect = document.getElementById("filterCollege");

    stateSelect.innerHTML = '<option value="">All States</option>';
    districtSelect.innerHTML = '<option value="">All Districts</option>';
    collegeSelect.innerHTML = '<option value="">All Colleges/Schools</option>';

    Array.from(states).sort().forEach(state => {
        stateSelect.innerHTML += `<option value="${state}">${state}</option>`;
    });

    Array.from(districts).sort().forEach(district => {
        districtSelect.innerHTML += `<option value="${district}">${district}</option>`;
    });

    Array.from(colleges).sort().forEach(college => {
        collegeSelect.innerHTML += `<option value="${college}">${college}</option>`;
    });
}

function applyDropdownFilters() {
    renderToppers();
}

function renderToppers() {
  const e = document.getElementById("toppersGrid");
  let t = allToppers;
  
  const selectedCategory = document.getElementById("filterCategory")?.value || "All";
  if (selectedCategory !== "All") {
      t = t.filter(e => e.category === selectedCategory);
  }

  const selectedState = document.getElementById("filterState")?.value || "";
  const selectedDistrict = document.getElementById("filterDistrict")?.value || "";
  const selectedCollege = document.getElementById("filterCollege")?.value || "";

  if (selectedState) {
      t = t.filter(e => e.state === selectedState);
  }
  if (selectedDistrict) {
      t = t.filter(e => e.district === selectedDistrict);
  }
  if (selectedCollege) {
      t = t.filter(e => e.college === selectedCollege);
  }

  if (t.length !== 0) {
      e.innerHTML = t.map(e => `
      <div class="team-card" onclick="openTopperModal(${e.id})">
        ${e.photoName ? `<img src="${API_BASE}/uploads/${e.photoName}" alt="${e.studentName}" style="position:absolute; inset:0; width:100%; height:100%; object-fit:cover; z-index:1;" loading="lazy">` : `<div style="position:absolute; inset:0; width:100%; height:100%; background:linear-gradient(135deg,var(--saffron),var(--indigo-deep)); z-index:1; display:flex; align-items:center; justify-content:center; font-size:80px; font-weight:700; color:rgba(255,255,255,0.5); font-family:'Fraunces',serif;">${e.studentName.charAt(0).toUpperCase()}</div>`}
        <div class="team-card-overlay">
          <h4 style="font-family:'Fraunces',serif; font-size:24px; margin:0 0 8px 0; text-shadow:0 2px 4px rgba(0,0,0,0.5);">${e.studentName}</h4>
          <div style="display:flex; align-items:center; justify-content:center; gap:12px; font-size:14px; font-weight:600; margin-bottom:16px; color:rgba(255,255,255,0.9);">
            <span>🎓 ${e.location}</span>
          </div>
          <div style="width:100%; height:1px; background:rgba(255,255,255,0.2); margin-bottom:16px;"></div>
          <div style="display:flex; align-items:center; justify-content:center; gap:8px; font-size:13px; font-weight:600;">
            <span style="color:rgba(255,255,255,0.8);">${e.category}</span>
            ${e.percentage ? `<span style="background:var(--saffron); color:var(--indigo-deep); padding:6px 12px; border-radius:20px; font-weight:700;">${e.percentage}</span>` : ""}
          </div>
        </div>
      </div>
    `).join("");
  } else {
      e.innerHTML = '<div class="no-results">No toppers found in this category yet.</div>';
  }
}

function openTopperModal(id) {
  const t = allToppers.find(e => e.id === id);
  if (!t) return;
  document.getElementById("modalName").textContent = t.studentName;
  document.getElementById("modalCategory").textContent = t.category;
  
  document.getElementById("modalLocation").textContent = t.college || t.location || "";
  document.getElementById("containerLocation").style.display = (t.college || t.location) ? "flex" : "none";
  
  document.getElementById("modalScore").textContent = t.percentage || "";
  document.getElementById("containerScore").style.display = t.percentage ? "flex" : "none";
  
  document.getElementById("modalDepartment").textContent = t.department || "";
  document.getElementById("containerDepartment").style.display = t.department ? "flex" : "none";
  
  document.getElementById("modalAchievement").textContent = t.achievementDetails || "";
  document.getElementById("containerAchievement").style.display = t.achievementDetails ? "flex" : "none";
  
  document.getElementById("modalCourse").textContent = t.classOrCourse || "";
  document.getElementById("containerCourse").style.display = t.classOrCourse ? "flex" : "none";
  
  document.getElementById("modalBatch").textContent = t.batchOrYear || "";
  document.getElementById("containerBatch").style.display = t.batchOrYear ? "flex" : "none";
  
  document.getElementById("modalVerified").style.display = "flex";

  const linkedin = document.getElementById("modalLinkedIn");
  if (t.linkedInUrl) {
      linkedin.href = t.linkedInUrl;
      linkedin.style.display = "flex";
  } else {
      linkedin.style.display = "none";
  }

  const avatar = document.getElementById("modalAvatar");
  if (t.photoName) {
      avatar.src = `${API_BASE}/uploads/${t.photoName}`;
      avatar.style.display = "block"
  } else {
      avatar.style.display = "none"
  }
  
  const videoContainer = document.getElementById("modalVideoContainer");
  const video = document.getElementById("modalVideo");
  if (t.videoName) {
      video.src = `${API_BASE}/uploads/${t.videoName}`;
      videoContainer.style.display = "block";
  } else {
      video.src = "";
      videoContainer.style.display = "none";
  }

  const testimonial = document.getElementById("modalTestimonial");
  if (t.testimonial) {
      testimonial.textContent = t.testimonial;
      testimonial.style.display = "block"
  } else {
      testimonial.style.display = "none"
  }
  document.getElementById("topperModal").classList.add("open");
  document.body.style.overflow = "hidden"
}

function closeTopperModal(e) {
  if (e && e.target !== document.getElementById("topperModal")) return;
  const video = document.getElementById("modalVideo");
  if (video) video.pause();
  document.getElementById("topperModal").classList.remove("open");
  document.body.style.overflow = "auto"
}
document.addEventListener("DOMContentLoaded", fetchToppers);