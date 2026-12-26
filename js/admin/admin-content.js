async function renderStories() {
  const t = document.getElementById("storiesGrid"),
    e = document.getElementById("storiesEmpty");
  try {
    const o = await fetch(`${API_BASE}/api/stories/all`),
      n = await o.json(),
      r = n.filter((t) => !t.approved);
    if (
      ((document.getElementById("storyCount").textContent = r.length),
      !n.length)
    )
      return (
        (t.innerHTML = ""),
        (e.style.display = "block"),
        void (e.innerHTML =
          "<h3>No stories found</h3><p>There are no success stories submitted yet.</p>")
      );
    ((e.style.display = "none"),
      (t.innerHTML = n
        .map((t) => {
          let e = "";
          return (
            (e = t.videoName
              ? `<div style="margin-top: 16px; width: 100%; border-radius: 8px; overflow: hidden; background: #fff; text-align: center;"><video src="${API_BASE}/uploads/${t.videoName}" style="max-width: 100%; max-height: 400px; object-fit: contain;" controls></video></div>`
              : t.photoName
                ? `<div style="margin-top: 16px; width: 100%; border-radius: 8px; overflow: hidden;"><img src="${API_BASE}/uploads/${t.photoName}" style="width: 100%; max-height: 300px; object-fit: contain; background: #f3f4f6;" alt="Story media" loading="lazy"></div>`
                : '<div style="margin-top: 16px; width: 100%; padding: 30px; border-radius: 8px; background: #f8fafc; border: 1px dashed #cbd5e1; text-align: center; color: #64748b; font-size: 13px;">No video or photo attached</div>'),
            `\n        <article class="card">\n          <div class="card-head">\n            <div class="avatar" style="background:${t.color || "var(--saffron)"}">${initials(t.studentName)}</div>\n            <div class="card-title">\n              <h3>${t.studentName}</h3>\n              <div class="role">${t.studentDetails}</div>\n            </div>\n          </div>\n          <div class="tag-list" style="margin-top:12px;">\n            <span class="tag" style="background:rgba(16,185,129,0.1); color:#10b981;">⭐ ${t.achievementTag}</span>\n          </div>\n          ${e}\n          <p class="bio" style="font-style:italic;">"${t.story}"</p>\n          <div class="card-footer">\n            ${t.approved ? '<span class="status-pill" style="background:rgba(34,197,94,0.15); color:#4ade80;">Approved</span>' : '<span class="status-pill status-pending">Pending</span>'}\n            <div class="card-actions">\n              ${t.approved ? "" : `<button class="approve" onclick="handleStory(${t.id}, 'approve')">Approve</button>`}\n              <button class="reject" onclick="handleStory(${t.id}, 'reject')">Delete</button>\n            </div>\n          </div>\n        </article>\n        `
          );
        })
        .join("")));
  } catch (t) {
    (console.error(t), toast("Error loading stories"));
  }
}
async function updateStoryCount() {
  try {
    const t = await fetch(`${API_BASE}/api/stories/all`),
      e = (await t.json()).filter((t) => !t.approved).length;
    document.getElementById("storyCount").textContent = e;
  } catch (t) {
    console.error("Failed to get story count");
  }
}
async function handleStory(t, e) {
  const o = "approve" === e;
  if (
    confirm(`Are you sure you want to ${o ? "approve" : "delete"} this story?`)
  )
    try {
      const n = o
        ? `${API_BASE}/api/stories/${t}/approve`
        : `${API_BASE}/api/stories/${t}`;
      (await fetch(n, { method: o ? "PUT" : "DELETE" })).ok
        ? (toast(`✅ Story ${o ? "approved" : "deleted"} successfully`),
          renderStories())
        : toast(`❌ Failed to ${e} story`);
    } catch (t) {
      (console.error(t), toast("Network error"));
    }
}
let cachedActiveMentors = [];
let cachedToppers = [];
async function loadToppersAdmin() {
  try {
    const t = await fetch(`${API_BASE}/api/toppers`);
    const approvedToppers = await t.json();
    const o = document.getElementById("toppersList");
    
    if (!approvedToppers.length) {
      o.innerHTML = '<div style="padding:32px 20px; text-align:center; background:rgba(0,0,0,0.02); border-radius:12px; border:1px dashed var(--border);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.7;"><circle cx="12" cy="8" r="7"/><polyline points="8.21 13.89 7 23 12 20 17 23 15.79 13.88"/></svg><p style="color:var(--ink-soft); font-size:14px; margin:0;">No approved toppers published.</p></div>';
    } else {
      o.innerHTML = approvedToppers
        .map(
          (t) =>
            `\n        <div class="slot-item" style="padding:16px; border:1px solid var(--border); border-radius:12px; margin-bottom:12px; background:rgba(255,255,255,0.02); display:flex; gap:16px; align-items:center;">\n          <img src="${API_BASE}/uploads/${t.photoName}" style="width:60px; height:60px; border-radius:8px; object-fit:cover;" loading="lazy" />\n          <div style="flex:1;">\n            <div style="font-family:'Fraunces',serif; font-size:16px; color:#fff;">${t.studentName}${t.percentage ? ` <span style="font-size:14px;color:var(--muted)">(${t.percentage})</span>` : ""}</div>\n            <div style="font-size:13px; color:var(--saffron); font-weight:600;">${t.category}</div>\n            <div style="font-size:12px; color:var(--muted);">${t.location || t.college}</div>\n          </div>\n          <button class="del-slot" onclick="deleteTopper(${t.id})">Delete</button>\n        </div>\n      `,
        )
        .join("");
    }
        
    const p = await fetch(`${API_BASE}/api/toppers/pending`);
    const pendingToppers = await p.json();
    const pContainer = document.getElementById("pendingToppersList");
    
    if (!pendingToppers.length) {
        pContainer.innerHTML = '<div style="padding:16px; text-align:center; color:var(--muted); font-size:14px;">No pending approvals.</div>';
    } else {
        pContainer.innerHTML = pendingToppers
        .map(
          (t) =>
            `\n        <div class="slot-item" style="padding:16px; border:1px solid var(--border); border-radius:12px; margin-bottom:12px; background:rgba(255,255,255,0.02); display:flex; gap:16px; align-items:center;">\n          <img src="${API_BASE}/uploads/${t.photoName}" style="width:60px; height:60px; border-radius:8px; object-fit:cover;" loading="lazy" />\n          <div style="flex:1;">\n            <div style="font-family:'Fraunces',serif; font-size:16px; color:#fff;">${t.studentName}${t.percentage ? ` <span style="font-size:14px;color:var(--muted)">(${t.percentage})</span>` : ""}</div>\n            <div style="font-size:13px; color:var(--saffron); font-weight:600;">${t.category}</div>\n            <div style="font-size:12px; color:var(--muted);">${t.location || t.college}</div>\n          </div>\n          <button class="approve-btn" onclick="openTopperDrawer(${t.id})" style="background:var(--primary); color:#fff; border:none; padding:8px 12px; border-radius:6px; cursor:pointer;">Review Details</button>\n          <button class="del-slot" onclick="deleteTopper(${t.id})">Reject</button>\n        </div>\n      `,
        )
        .join("");
    }
    
    cachedToppers = [...approvedToppers, ...pendingToppers];
  } catch (t) {
    console.error(t);
    toast("Failed to load toppers");
  }
}

function openTopperDrawer(id) {
    const t = cachedToppers.find(x => x.id === id);
    if (!t) return;
    
    document.getElementById("drawerBody").innerHTML = `
      <div class="drawer-hero">
        <img class="drawer-avatar" src="${API_BASE}/uploads/${t.photoName}" />
        <div>
          <div class="drawer-name">${t.studentName}</div>
          <div class="drawer-sub">${t.category} • ${t.percentage}</div>
          <span class="drawer-badge badge-${t.approved ? 'verified' : 'pending'}">${t.approved ? 'Approved' : 'Pending'}</span>
        </div>
      </div>
      
      <div class="drawer-section">
        <div class="drawer-section-title">Academic Details</div>
        <div class="detail-grid">
          <div class="detail-pill">
            <div class="lbl">Institution</div>
            <div class="val">${t.college || t.location || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">Course/Class</div>
            <div class="val">${t.classOrCourse || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">Department</div>
            <div class="val">${t.department || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">Batch/Year</div>
            <div class="val">${t.batchOrYear || 'N/A'}</div>
          </div>
        </div>
      </div>
      
      <div class="drawer-section">
        <div class="drawer-section-title">Location & Extras</div>
        <div class="detail-grid">
          <div class="detail-pill">
            <div class="lbl">State</div>
            <div class="val">${t.state || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">District</div>
            <div class="val">${t.district || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">Achievements</div>
            <div class="val">${t.achievementDetails || 'N/A'}</div>
          </div>
          <div class="detail-pill">
            <div class="lbl">LinkedIn</div>
            <div class="val">${t.linkedInUrl ? `<a href="${t.linkedInUrl}" target="_blank" style="color:#60a5fa">Link</a>` : 'N/A'}</div>
          </div>
        </div>
      </div>
      
      <div class="drawer-section">
        <div class="drawer-section-title">Testimonial</div>
        <div class="detail-pill" style="grid-column: 1/-1">
          <div class="val" style="font-style: italic">"${t.testimonial || 'N/A'}"</div>
        </div>
        ${t.videoName ? `<div style="margin-top:16px; background:#fff; border-radius:12px; text-align:center; overflow:hidden;"><video src="${API_BASE}/uploads/${t.videoName}" controls style="max-width:100%; max-height:400px; object-fit:contain; vertical-align: middle;"></video></div>` : ''}
      </div>
    `;
    
    document.getElementById("drawerActions").innerHTML = `
       ${!t.approved ? `<button onclick="approveTopper(${t.id})" style="background:var(--emerald); color:#fff; border:none; padding:16px; border-radius:12px; cursor:pointer; width:100%; font-weight:bold; font-size:16px; margin-top:20px;">✅ Approve Topper Application</button>` : ''}
    `;
    
    openDrawer();
}

async function approveTopper(id) {
    if (confirm("Are you sure you want to approve this topper application?")) {
        try {
            const res = await fetch(`${API_BASE}/api/toppers/${id}/approve`, { method: "PUT" });
            if (res.ok) {
                toast("✅ Topper approved successfully");
                loadToppersAdmin();
                closeDrawer();
            } else {
                toast("❌ Failed to approve topper");
            }
        } catch (e) {
            toast("Network error");
        }
    }
}
async function submitTopper(t) {
  t.preventDefault();
  const e = new FormData();
  e.append("studentName", document.getElementById("topperName").value);
  e.append("category", document.getElementById("topperCategory").value);
  e.append("location", document.getElementById("topperLocation").value);
  e.append("percentage", document.getElementById("topperPercentage").value);
  e.append(
    "classOrCourse",
    document.getElementById("topperClassOrCourse")?.value || "",
  );
  e.append(
    "batchOrYear",
    document.getElementById("topperBatchOrYear")?.value || "",
  );
  e.append(
    "testimonial",
    document.getElementById("topperTestimonial")?.value || "",
  );
  e.append("state", document.getElementById("topperState")?.value || "");
  e.append("district", document.getElementById("topperDistrict")?.value || "");
  e.append("college", document.getElementById("topperCollege")?.value || "");
  e.append(
    "department",
    document.getElementById("topperDepartment")?.value || "",
  );
  e.append(
    "achievementDetails",
    document.getElementById("topperAchievementDetails")?.value || "",
  );
  e.append(
    "linkedInUrl",
    document.getElementById("topperLinkedInUrl")?.value || "",
  );
  e.append("photo", document.getElementById("topperPhoto").files[0]);
  const videoFile = document.getElementById("topperVideo")?.files[0];
  if (videoFile) {
    e.append("video", videoFile);
  }
  try {
    (await fetch(`${API_BASE}/api/toppers`, { method: "POST", body: e })).ok
      ? (toast("✅ Topper added successfully!"),
        document.getElementById("topperForm").reset(),
        loadToppersAdmin())
      : toast("❌ Error adding topper");
  } catch (t) {
    toast("Network error while adding topper");
  }
}
async function deleteTopper(t) {
  if (confirm("Are you sure you want to delete this topper?"))
    try {
      (await fetch(`${API_BASE}/api/toppers/` + t, { method: "DELETE" })).ok
        ? (toast("✅ Topper deleted"), loadToppersAdmin())
        : toast("❌ Failed to delete topper");
    } catch (t) {
      toast("Network error");
    }
}
async function loadQuotesAdmin() {
  const t = document.getElementById("quotesAdminList");
  try {
    const e = await fetch(`${API_BASE}/api/quotes`),
      o = await e.json();
    if (!o || 0 === o.length)
      return void (t.innerHTML =
        '<div style="padding:32px 20px; text-align:center; background:rgba(0,0,0,0.02); border-radius:12px; border:1px dashed var(--border);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.7;"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg><p style="color:var(--ink-soft); font-size:14px; margin:0;">No quotes published yet.</p></div>');
    t.innerHTML = o
      .map(
        (t) =>
          `\n        <div class="slot-item" style="flex-direction:column; align-items:flex-start; position:relative;">\n          <div style="font-size:13px; font-weight:700; color:var(--text); margin-bottom:4px;">${t.author}</div>\n          <div style="font-size:12px; color:var(--muted); font-style:italic;">"${t.text}"</div>\n          <button class="del-slot" onclick="deleteQuote('${t.id}')" style="position:absolute; top:12px; right:12px;">✕</button>\n        </div>\n      `,
      )
      .join("");
  } catch (e) {
    t.innerHTML =
      '<div style="padding:32px 20px; text-align:center; background:rgba(239,68,68,0.05); border-radius:12px; border:1px dashed rgba(239,68,68,0.3);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.8;"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg><p style="color:#ef4444; font-size:14px; margin:0;">Error loading quotes.</p></div>';
  }
}
async function submitQuote(t) {
  t.preventDefault();
  const e = {
    author: document.getElementById("quoteAuthor").value,
    text: document.getElementById("quoteText").value,
  };
  try {
    (
      await fetch(`${API_BASE}/api/quotes`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(e),
      })
    ).ok
      ? (toast("✅ Quote added successfully!"),
        document.getElementById("quoteForm").reset(),
        loadQuotesAdmin())
      : toast("❌ Error adding quote");
  } catch (t) {
    toast("Network error while adding quote");
  }
}
async function deleteQuote(t) {
  if (confirm("Are you sure you want to delete this quote?"))
    try {
      (await fetch(`${API_BASE}/api/quotes/` + t, { method: "DELETE" })).ok
        ? (toast("✅ Quote deleted"), loadQuotesAdmin())
        : toast("❌ Failed to delete quote");
    } catch (t) {
      toast("Network error");
    }
}
let cachedStudents = [];
async function loadStudentsAdmin() {
  try {
    const t = await fetch(`${API_BASE}/api/admin/mentors/students`);
    ((cachedStudents = await t.json()),
      (document.getElementById("studentCount").textContent =
        cachedStudents.length),
      renderStudentsAdmin());
  } catch (t) {
    (console.error(t), toast("Error loading students"));
  }
}
function renderStudentsAdmin() {
  const t = document.getElementById("studentGrid"),
    e = document.getElementById("studentEmptyState");
  if (!t) return;
  const o = document
      .getElementById("studentSearchInput")
      .value.trim()
      .toLowerCase(),
    n = cachedStudents.filter((t) => {
      const e = t.name || "",
        n = t.email || "",
        r = t.studentPhone || "",
        a = t.schoolCollege || "";
      return (
        e.toLowerCase().includes(o) ||
        n.toLowerCase().includes(o) ||
        r.includes(o) ||
        a.toLowerCase().includes(o)
      );
    });
  if (!n.length) return ((t.innerHTML = ""), void (e.style.display = "block"));
  ((e.style.display = "none"),
    (t.innerHTML = n
      .map(
        (t) =>
          `\n      <article class="card">\n        <div class="card-head">\n          <div class="avatar" style="overflow: hidden; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #3b82f6, #1d4ed8);">\n            ${t.photoName ? `<img src="${API_BASE}/uploads/${t.photoName}" style="width:100%; height:100%; object-fit:cover; border-radius:18px;" loading="lazy">` : initials(t.name)}\n          </div>\n          <div class="card-title">\n            <h3>${t.name}</h3>\n            <div class="role">${t.email}</div>\n          </div>\n        </div>\n        <p class="bio">\n          <strong>College/School:</strong> ${t.schoolCollege || "N/A"}<br>\n          <strong>Class:</strong> ${t.classLevel || "N/A"}<br>\n          <strong>Phone:</strong> ${t.studentPhone || "N/A"}<br>\n          <strong>Referral Code:</strong> ${t.referCode || "N/A"}\n        </p>\n        <div class="card-footer">\n          <span class="status-pill status-approved" style="background:#e0f2fe; color:#0369a1; padding:4px 8px; border-radius:6px; font-size:11px; font-weight:700;">Student</span>\n          <div class="card-actions">\n            <button class="reject" style="background:#ef4444; color:white; border:none; padding:6px 12px; border-radius:6px; font-size:12px; font-weight:600; cursor:pointer;" onclick="deleteStudentProfile(${t.id})">Delete Profile</button>\n          </div>\n        </div>\n      </article>\n    `,
      )
      .join("")));
}
async function deleteStudentProfile(t) {
  if (
    confirm(
      "⚠️ Are you sure you want to delete this student's profile? This will permanently delete their account, bookings, and data.",
    )
  )
    try {
      const e = await fetch(`${API_BASE}/api/admin/mentors/students/${t}`, {
        method: "DELETE",
      });
      if (e.ok)
        (toast("✅ Student profile deleted successfully"), loadStudentsAdmin());
      else {
        const t = await e.json();
        toast("❌ Error: " + (t.message || "Failed to delete student"));
      }
    } catch (t) {
      (console.error(t), toast("Network error"));
    }
}
window.refreshAll = function() {
  if (document.getElementById("tab-bookings") && document.getElementById("tab-bookings").style.display !== "none") loadBookings();
  if (document.getElementById("tab-stories") && document.getElementById("tab-stories").style.display !== "none") updateStoryCount();
  if (document.getElementById("tab-mentors") && document.getElementById("tab-mentors").style.display !== "none") renderMentors();
  if (document.getElementById("tab-admission-updates") && document.getElementById("tab-admission-updates").style.display !== "none") loadAdmUpdates();
  if (document.getElementById("tab-toppers") && document.getElementById("tab-toppers").style.display !== "none") loadToppersAdmin();
  if (document.getElementById("tab-quotes") && document.getElementById("tab-quotes").style.display !== "none") loadQuotesAdmin();
  if (document.getElementById("tab-students") && document.getElementById("tab-students").style.display !== "none") loadStudentsAdmin();
};
