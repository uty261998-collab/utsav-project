const API_BASE = "http://localhost:8080",
  d = new Date();
function switchView(e, t) {
  (document
    .querySelectorAll(".view-section")
    .forEach((e) => e.classList.remove("active")),
    document.getElementById("view-" + e).classList.add("active"),
    document
      .querySelectorAll(".nav-link")
      .forEach((e) => e.classList.remove("active")),
    t && t.classList.add("active"));
  const n = t ? t.querySelector("span").textContent : "Dashboard";
  ((document.getElementById("pageTitle").textContent = n),
    "students" === e
      ? renderMyStudentsView()
      : "reviews" === e && renderReviewsView());
}
function togglePassword() {
  const e = document.getElementById("loginPassword"),
    t = event.currentTarget.querySelector("i");
  "password" === e.type
    ? ((e.type = "text"), (t.className = "ti ti-eye-off"))
    : ((e.type = "password"), (t.className = "ti ti-eye"));
}
let toastTimer;
function toast(e) {
  const t = document.getElementById("toast");
  ((t.textContent = e),
    t.classList.add("show"),
    clearTimeout(toastTimer),
    (toastTimer = setTimeout(() => t.classList.remove("show"), 2500)));
}
function openModal(e) {
  document.getElementById(e).classList.add("active");
}
function closeModal(e) {
  document.getElementById(e).classList.remove("active");
}
function handleAvatarUpload(e) {
  if (e.files && e.files[0]) {
    const t = new FileReader();
    ((t.onload = (e) => {
      ((document.getElementById("profileInitials").style.display = "none"),
        (document.getElementById("profileImgPreview").src = e.target.result),
        (document.getElementById("profileImgPreview").style.display = "block"),
        (document.getElementById("removeAvatarBtn").style.display = "flex"),
        closeModal("avatarModal"),
        toast("Profile picture updated ✓"));
    }),
      t.readAsDataURL(e.files[0]));
  }
}
function removeAvatar() {
  ((document.getElementById("profileInitials").style.display = "block"),
    (document.getElementById("profileImgPreview").style.display = "none"),
    (document.getElementById("profileImgPreview").src = ""),
    (document.getElementById("removeAvatarBtn").style.display = "none"),
    closeModal("avatarModal"),
    toast("Profile picture removed"));
}
function handleVideoUpload(e) {
  if (e.files && e.files[0]) {
    const t = URL.createObjectURL(e.files[0]);
    document.getElementById("videoPlaceholder").style.display = "none";
    const n = document.getElementById("videoPreview");
    ((n.src = t),
      (n.style.display = "block"),
      n.play(),
      (document.getElementById("removeVideoBtn").style.display = "flex"),
      closeModal("videoModal"),
      toast("Intro video updated ✓"));
  }
}
function removeVideo() {
  document.getElementById("videoPlaceholder").style.display = "block";
  const e = document.getElementById("videoPreview");
  ((e.style.display = "none"),
    e.pause(),
    (e.src = ""),
    (document.getElementById("removeVideoBtn").style.display = "none"),
    closeModal("videoModal"),
    toast("Intro video removed"));
}
document.getElementById("dashDate").textContent = d.toLocaleDateString(
  "en-US",
  { weekday: "long", year: "numeric", month: "long", day: "numeric" },
);
const DAYS_LONG = [
    "Sunday",
    "Monday",
    "Tuesday",
    "Wednesday",
    "Thursday",
    "Friday",
    "Saturday",
  ],
  MONS = [
    "Jan",
    "Feb",
    "Mar",
    "Apr",
    "May",
    "Jun",
    "Jul",
    "Aug",
    "Sep",
    "Oct",
    "Nov",
    "Dec",
  ];
let currentMentorId = null,
  currentToken = localStorage.getItem("vpt_mentor_token"),
  cachedSlots = [],
  cachedBookings = [];
function fmtKey(e) {
  return `${e.getFullYear()}-${String(e.getMonth() + 1).padStart(2, "0")}-${String(e.getDate()).padStart(2, "0")}`;
}
function parseKey(e) {
  if (e.includes("/")) {
    return new Date(e);
  }
  const [t, n, o] = e.split("-").map(Number);
  return new Date(t, n - 1, o);
}
function initials(e) {
  return (e || "VP")
    .split(" ")
    .map((e) => e[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();
}
async function loginMentor() {
  const e = document.getElementById("loginEmail").value.trim(),
    t = document.getElementById("loginPassword").value.trim(),
    n = document.getElementById("loginMsg");
  if (!e || !t)
    return (
      (n.textContent = "Please enter email and password."),
      void (n.style.display = "block")
    );
  try {
    const o = await fetch(`${API_BASE}/api/auth/mentor/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: e, password: t }),
      }),
      s = await o.json();
    if (s.success) {
      localStorage.setItem("vpt_mentor_token", s.token);
      currentToken = s.token;
      initDashboard();
    } else if (s.requireSetPassword) {
      document.getElementById("loginTabEmail").style.display = "none";
      document.getElementById("loginTabSetPassword").style.display = "block";
      document.getElementById("loginMsg").style.display = "none";
    } else {
      let e = s.message || "Login failed";
      if (
        e.toLowerCase().includes("no mentor found") ||
        e.toLowerCase().includes("not exist")
      ) {
        e +=
          '<br><a href="mentor-register.html" style="color:var(--saffron); font-weight:600; text-decoration:none; display:inline-block; margin-top:8px;">Sign up as Mentor</a>';
      }
      n.innerHTML = e;
      n.style.display = "block";
    }
  } catch (e) {
    n.textContent = "Server error. Is the backend running?";
    n.style.display = "block";
  }
}

function switchLoginTab(tab) {
  document.getElementById("loginMsg").style.display = "none";
  if (tab === "otp") {
    document.getElementById("loginTabOtp").style.display = "block";
    document.getElementById("loginTabEmail").style.display = "none";
    document.getElementById("loginTabSetPassword").style.display = "none";
    
    document.getElementById("tabOtp").style.background = "var(--saffron)";
    document.getElementById("tabOtp").style.color = "#fff";
    document.getElementById("tabEmail").style.background = "transparent";
    document.getElementById("tabEmail").style.color = "var(--ink-soft)";
  } else {
    document.getElementById("loginTabOtp").style.display = "none";
    document.getElementById("loginTabEmail").style.display = "block";
    document.getElementById("loginTabSetPassword").style.display = "none";
    
    document.getElementById("tabEmail").style.background = "var(--saffron)";
    document.getElementById("tabEmail").style.color = "#fff";
    document.getElementById("tabOtp").style.background = "transparent";
    document.getElementById("tabOtp").style.color = "var(--ink-soft)";
  }
}

async function sendMentorOtp() {
  const phone = document.getElementById("loginPhone").value.trim();
  const msg = document.getElementById("loginMsg");
  if (!phone || phone.length < 10) {
    msg.textContent = "Enter a valid 10-digit mobile number.";
    msg.style.display = "block";
    return;
  }
  msg.style.display = "none";
  try {
    const res = await fetch(`${API_BASE}/api/auth/mentor/send-otp`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ phone }),
    });
    const data = await res.json();
    if (data.success) {
      document.getElementById("otpStep1").style.display = "none";
      document.getElementById("otpStep2").style.display = "block";
      msg.style.display = "none";
    } else {
      msg.textContent = data.message || "Failed to send OTP.";
      msg.style.display = "block";
    }
  } catch (err) {
    msg.textContent = "Server error.";
    msg.style.display = "block";
  }
}

async function verifyMentorOtp() {
  const phone = document.getElementById("loginPhone").value.trim();
  const otp = document.getElementById("loginOtp").value.trim();
  const msg = document.getElementById("loginMsg");
  if (!otp || otp.length < 6) {
    msg.textContent = "Enter a valid 6-digit OTP.";
    msg.style.display = "block";
    return;
  }
  try {
    const res = await fetch(`${API_BASE}/api/auth/mentor/verify-otp`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ phone, otp }),
    });
    const data = await res.json();
    if (data.success) {
      localStorage.setItem("vpt_mentor_token", data.token);
      currentToken = data.token;
      initDashboard();
    } else {
      msg.textContent = data.message || "Invalid OTP.";
      msg.style.display = "block";
    }
  } catch (err) {
    msg.textContent = "Server error.";
    msg.style.display = "block";
  }
}

async function setMentorPassword() {
  const email = document.getElementById("loginEmail").value.trim();
  const newPassword = document.getElementById("newPassword").value.trim();
  const msg = document.getElementById("loginMsg");
  if (!newPassword || newPassword.length < 6) {
    msg.textContent = "Password must be at least 6 characters.";
    msg.style.display = "block";
    return;
  }
  try {
    const res = await fetch(`${API_BASE}/api/auth/mentor/set-password`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, newPassword }),
    });
    const data = await res.json();
    if (data.success) {
      localStorage.setItem("vpt_mentor_token", data.token);
      currentToken = data.token;
      initDashboard();
    } else {
      msg.textContent = data.message || "Failed to set password.";
      msg.style.display = "block";
    }
  } catch (err) {
    msg.textContent = "Server error.";
    msg.style.display = "block";
  }
}
function logoutMentor() {
  (localStorage.removeItem("vpt_mentor_token"), location.reload());
}
async function initDashboard() {
  if (currentToken)
    try {
      const e = await fetch(`${API_BASE}/api/mentors/me`, {
        headers: { Authorization: "Bearer " + currentToken },
      });
      if (401 === e.status || 403 === e.status) return void logoutMentor();
      const t = await e.json();
      ((currentMentorId = t.id),
        (document.getElementById("loginWrap").style.display = "none"),
        (document.getElementById("dashboardWrap").style.display = "block"),
        (document.getElementById("dashName").textContent =
          t.fullName || "Mentor"),
        (document.getElementById("statRating").textContent =
          (t.avgRating || 0).toFixed(1) + " ⭐"),
        (document.getElementById("profName").value = t.fullName || ""),
        (document.getElementById("profPhone").value = t.phone || ""),
        (document.getElementById("profEmail").value = t.email || ""),
        (document.getElementById("profLocation").value = t.location || ""),
        (document.getElementById("profBio").value = t.bio || ""));
      const n = new Date();
      n.setDate(n.getDate() + 1);
      const o = n.getFullYear(),
        s = String(n.getMonth() + 1).padStart(2, "0"),
        a = String(n.getDate()).padStart(2, "0");
      if (
        ((document.getElementById("slotDate").value = `${o}-${s}-${a}`),
        t.photoName)
      ) {
        const e = `${API_BASE}/uploads/${t.photoName}`;
        ((document.getElementById("profileInitials").style.display = "none"),
          (document.getElementById("profileImgPreview").src = e),
          (document.getElementById("profileImgPreview").style.display =
            "block"),
          (document.getElementById("removeAvatarBtn").style.display = "flex"));
      } else
        t.fullName &&
          (document.getElementById("profileInitials").textContent = initials(
            t.fullName,
          ));
      const d = t.videoUrl || t.videoFileName;
      if (d) {
        const e = d.startsWith("http") ? d : `${API_BASE}/uploads/${d}`;
        document.getElementById("videoPlaceholder").style.display = "none";
        const t = document.getElementById("videoPreview");
        ((t.src = e),
          (t.style.display = "block"),
          (document.getElementById("removeVideoBtn").style.display = "flex"));
      }
      (loadBookingsFromAPI(), loadSlotsFromAPI());
    } catch (e) {
      toast("Error connecting to server.");
    }
}
function loadSlotsFromAPI() {
  fetch(`${API_BASE}/api/slots/mentor/${currentMentorId}`, {
    headers: { Authorization: "Bearer " + currentToken },
  })
    .then((e) => e.json())
    .then((e) => {
      ((cachedSlots = e), renderSlots());
    })
    .catch(() => toast("Could not load slots."));
}
function renderSlots() {
  const now = new Date();
  const validSlots = cachedSlots.filter((e) => {
    try {
      const slotDate = parseKey(e.date);
      const [h, m] = e.time.split(":").map(Number);
      slotDate.setHours(h, m, 0, 0);
      return slotDate.getTime() > now.getTime();
    } catch (err) {
      return false;
    }
  });
  const e = validSlots
    .map(
      (e) =>
        `<div class="slot-item"><span>${e.date} | ${e.time}</span> <button class="btn-outline" style="padding:4px 8px; color:#ef4444;" onclick="deleteSlot('${e.id}')">✕</button></div>`,
    )
    .join("");
  document.getElementById("slotsList").innerHTML =
    e || "<p>No slots found.</p>";
}
function addSlot() {
  const e = document.getElementById("slotDate").value;
  if (!e) return void alert("Please select a date");
  const t = new Date(e);
  t.setHours(0, 0, 0, 0);
  const n = new Date();
  if ((n.setHours(0, 0, 0, 0), t < n)) {
    alert(
      "Error: Cannot generate slots in the past. Please select a future date.",
    );
    return;
  }
  const o = [
      "Sunday",
      "Monday",
      "Tuesday",
      "Wednesday",
      "Thursday",
      "Friday",
      "Saturday",
    ][t.getDay()],
    s = document.getElementById("slotStart").value,
    a = document.getElementById("slotEnd").value,
    d = parseInt(document.getElementById("slotDur").value),
    i = fmtKey(t),
    [l, c] = s.split(":").map(Number),
    [r, u] = a.split(":").map(Number);
  let m = 60 * l + c;
  const p = 60 * r + u;

  if (m >= p) {
    alert("Error: End time must be after the start time.");
    return;
  }

  let g = [];
  for (; m + d <= p;) {
    if (t.getTime() === n.getTime()) {
      const nowReal = new Date();
      const currentMins = nowReal.getHours() * 60 + nowReal.getMinutes();
      if (m <= currentMins) {
        m += d;
        continue;
      }
    }
    const hStr = String(Math.floor(m / 60)).padStart(2, "0");
    const mStr = String(m % 60).padStart(2, "0");
    const timeStr = `${hStr}:${mStr}`;
    const slotId = `${currentMentorId}-${i}-${timeStr}`;
    cachedSlots.find((slot) => slot.id === slotId) ||
      g.push({
        id: slotId,
        day: o,
        date: i,
        time: timeStr,
        duration: d,
        booked: !1,
      });
    m += d;
  }
  g.length > 0
    ? fetch(`${API_BASE}/api/slots/mentor/${currentMentorId}/batch`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + currentToken,
        },
        body: JSON.stringify(g),
      })
        .then((e) => e.json())
        .then((e) => {
          e.success
            ? (toast("Slots generated"), loadSlotsFromAPI())
            : toast("Failed to save slots: " + (e.message || ""));
        })
    : alert(
        "Error: No valid future slots could be generated in the selected time range. Please ensure the time range is in the future.",
      );
}
function deleteSlot(e) {
  fetch(`${API_BASE}/api/slots/${e}`, {
    method: "DELETE",
    headers: { Authorization: "Bearer " + currentToken },
  })
    .then((e) => e.json())
    .then((e) => {
      e.success && (toast("Slot deleted"), loadSlotsFromAPI());
    });
}
function loadBookingsFromAPI() {
  fetch(`${API_BASE}/api/bookings/mentor/${currentMentorId}`, {
    headers: { Authorization: "Bearer " + currentToken },
  })
    .then((e) => e.json())
    .then((e) => {
      ((cachedBookings = e),
        renderBookingsTable("all"),
        checkCancellationNotifications(e),
        renderNotificationsSection(e));
    })
    .catch((e) => console.error(e));
}
function checkCancellationNotifications(e) {
  const t = document.getElementById("cancellationNotificationPanel"),
    n = document.getElementById("cancellationNotificationList");
  if (!t || !n) return;
  const o = e.filter((e) => "CANCELLED" === e.status || "REJECTED" === e.status);
  0 !== o.length
    ? ((n.innerHTML = o
        .map(
          (e) =>
            `\n        <li style="margin-bottom: 6px;">\n          Student <strong>${e.studentName}</strong> cancelled the session scheduled for <strong>${e.scheduledDate}</strong> at <strong>${e.scheduledTime}</strong>.\n          ${e.cancellationReason ? ` <span style="font-style:italic; color:#7f1d1d;">(Reason: "${e.cancellationReason}")</span>` : ""}\n        </li>\n      `,
        )
        .join("")),
      (t.style.display = "block"))
    : (t.style.display = "none");
}
function renderNotificationsSection(e) {
  const t = document.getElementById("cancellationNotificationListSection");
  if (!t) return;
  const n = e.filter((e) => "CANCELLED" === e.status || "REJECTED" === e.status);
  0 !== n.length
    ? (t.innerHTML =
        '<div style="display:flex; flex-direction:column; gap:12px;">' +
        n
          .map(
            (e) =>
              `\n        <div style="background:#fee2e2; border:1px solid #fca5a5; padding:16px; border-radius:8px; color:#991b1b; display:flex; justify-content:space-between; align-items:center;">\n          <div>\n            <strong>Session Cancelled by Student</strong><br>\n            <span style="font-size:14px;">Student: ${e.studentName} | Date: ${e.scheduledDate} | Time: ${e.scheduledTime}</span>\n            ${e.cancellationReason ? `<br><span style="font-size:13px; font-style:italic; opacity:0.8;">Reason: "${e.cancellationReason}"</span>` : ""}\n          </div>\n        </div>\n      `,
          )
          .join("") +
        "</div>")
    : (t.innerHTML =
        '<p style="color:var(--muted); font-size:14px;">📅 No cancellation alerts or booking updates.</p>');
}
function renderBookingsTable(e) {
  const t = document.getElementById("sessionsTableBody"),
    n = cachedBookings.filter(
      (t) =>
        "all" === e ||
        ("pending" === e
          ? "PENDING" === t.status
          : "completed" !== e || "COMPLETED" === t.status),
    );
  t.innerHTML = n
    .map(
      (e) =>
        `<tr>\n        <td>${e.studentName}</td>\n        <td>${e.scheduledDate} ${e.scheduledTime}</td>\n        <td>${e.duration} min</td>\n        <td><span class="status-dot ${
        "APPROVED" === e.status || "COMPLETED" === e.status
          ? "s-confirmed"
          : "PENDING" === e.status
            ? "s-pending"
            : "s-cancelled"
    }"></span> ${e.status}</td>\n        <td>\n          ${
            "PENDING" === e.status
              ? `\n            <button class="btn-outline" style="padding:4px 8px; color:var(--emerald); border-color:var(--emerald);" onclick="acceptSession(${e.id})">Accept</button>\n            <button class="btn-outline" style="padding:4px 8px; color:#ef4444; border-color:#ef4444;" onclick="rejectSession(${e.id})">Reject</button>\n            <button class="btn-outline" style="padding:4px 8px; color:var(--indigo); border-color:var(--indigo);" onclick="viewSessionNotes(${e.id})">View Notes</button>\n          `
              : "APPROVED" === e.status
                ? `\n            <button class="btn-outline" style="padding:4px 8px; color:var(--saffron); border-color:var(--saffron);" onclick="openFeedbackModal(${e.id}, '${e.studentName}')">Complete & Feedback</button>\n            <button class="btn-outline" style="padding:4px 8px; color:var(--indigo); border-color:var(--indigo);" onclick="viewSessionNotes(${e.id})">View Notes</button>\n          `
                : `\n            <button class="btn-outline" style="padding:4px 8px; color:var(--indigo); border-color:var(--indigo);" onclick="viewSessionNotes(${e.id})">View Notes</button>\n          `
          }\n        </td>\n      </tr>`,
    )
    .join("");
  const o = cachedBookings.filter(
    (e) => "COMPLETED" === e.status || "APPROVED" === e.status,
  );
  document.getElementById("statCompleted").textContent = o.length;
  const s = new Set(cachedBookings.map((e) => e.studentName)).size;
  document.getElementById("statStudents").textContent = s;
  const a = cachedBookings
      .filter((e) => "APPROVED" === e.status || "PENDING" === e.status)
      .slice(0, 5),
    d = document.getElementById("dashUpcoming");
  d &&
    (0 === a.length
      ? (d.innerHTML =
          '<tr><td colspan="3" style="text-align:center;">No upcoming sessions</td></tr>')
      : (d.innerHTML = a
          .map(
            (e) =>
              `<tr><td>${e.studentName}</td><td>${e.scheduledDate} ${e.scheduledTime}</td><td><span class="status-dot ${"APPROVED" === e.status ? "s-confirmed" : "s-pending"}"></span> ${e.status}</td></tr>`,
          )
          .join("")));
}
function renderMyStudentsView() {
  const e = document.getElementById("myStudentsTableBody");
  if (!e) return;
  const t = cachedBookings.filter(
    (e) =>
      "COMPLETED" === e.status ||
      "APPROVED" === e.status,
  );
  0 !== t.length
    ? (e.innerHTML = t
        .map(
          (e) =>
            `\n        <tr>\n          <td style="font-weight:600;">${e.studentName}</td>\n          <td>${e.studentCollege || e.studentClass || "N/A"}</td>\n          <td>${e.studentGoal || "Career & Academics guidance"}</td>\n          <td>${e.scheduledDate} ${e.scheduledTime}</td>\n          <td>\n            <span style="display:inline-block; padding:4px 10px; border-radius:12px; font-size:12px; font-weight:700; background:${"COMPLETED" === e.status ? "#dcfce7; color:#166534;" : "#fef3c7; color:#92400e;"}">\n              ${e.status}\n            </span>\n          </td>\n        </tr>\n      `,
        )
        .join(""))
    : (e.innerHTML =
        '<tr><td colspan="5" style="text-align:center; color:var(--muted); padding:24px;">No students counselled yet. Completed or confirmed sessions will appear here.</td></tr>');
}
function renderReviewsView() {
  const e = document.getElementById("reviewsList");
  if (!e) return;
  const t = cachedBookings.filter(
    (e) => "COMPLETED" === e.status && e.studentRating,
  );
  0 !== t.length
    ? (e.innerHTML = t
        .map((e) => {
          const t = e.studentPhotoName
              ? `<img src="${API_BASE}/uploads/${e.studentPhotoName}" style="width:100%; height:100%; object-fit:cover; border-radius:50%;" alt="${e.studentName}" loading="lazy">`
              : `<div style="width:100%; height:100%; border-radius:50%; background:var(--secondary); color:var(--primary); display:flex; align-items:center; justify-content:center; font-weight:700; font-size:14px;">${initials(e.studentName)}</div>`,
            n = "★".repeat(e.studentRating) + "☆".repeat(5 - e.studentRating);
          return `\n          <div style="background:#f8fafc; border:1px solid var(--border); padding:20px; border-radius:12px; display:flex; gap:16px;">\n            <div style="width:48px; height:48px; flex-shrink:0;">\n              ${t}\n            </div>\n            <div style="flex:1;">\n              <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px; flex-wrap:wrap; gap:8px;">\n                <h4 style="margin:0; font-size:15px; font-weight:700; color:var(--text);">${e.studentName}</h4>\n                <span style="color:var(--saffron); font-size:16px; font-weight:700; letter-spacing:1px;">${n} (${e.studentRating}.0)</span>\n              </div>\n              <div style="font-size:12px; color:var(--muted); margin-bottom:10px;">\n                Session: ${e.scheduledDate} | Purpose: ${e.studentGoal || "General Career Counselling"}\n              </div>\n              <p style="margin:0; font-size:14px; color:var(--text); line-height:1.5; font-style:italic; background:white; border:1px solid rgba(0,0,0,0.03); padding:12px; border-radius:8px; box-shadow:inset 0 1px 3px rgba(0,0,0,0.01);">\n                "${e.studentComment || "Rated without written comment."}"\n              </p>\n            </div>\n          </div>\n        `;
        })
        .join(""))
    : (e.innerHTML =
        '<p style="color:var(--muted); font-size:14px; text-align:center; padding:24px;">📅 No student reviews or ratings submitted yet.</p>');
}
function acceptSession(e) {
  const t = prompt(
    "Enter Google Meet Link for this session:",
    "https://meet.google.com/xxx-xxxx-xxx",
  );
  null !== t &&
    fetch(
      `${API_BASE}/api/bookings/${e}/approve?meetLink=${encodeURIComponent(t.trim())}`,
      { method: "POST", headers: { Authorization: "Bearer " + currentToken } },
    )
      .then((e) => e.json())
      .then((e) => {
        e.success && (toast("Accepted"), loadBookingsFromAPI());
      });
}
function rejectSession(e) {
  fetch(`${API_BASE}/api/bookings/${e}/reject`, {
    method: "POST",
    headers: { Authorization: "Bearer " + currentToken },
  })
    .then((e) => e.json())
    .then((e) => {
      e.success && (toast("Rejected"), loadBookingsFromAPI());
    });
}
function openFeedbackModal(e, t) {
  ((document.getElementById("feedbackBookingId").value = e),
    (document.getElementById("feedbackStudentName").textContent = t),
    (document.getElementById("feedbackConfidence").value = 50),
    (document.getElementById("confVal").textContent = "50%"),
    (document.getElementById("feedbackGoalClarity").value = 50),
    (document.getElementById("goalVal").textContent = "50%"),
    (document.getElementById("feedbackTrack").value = 50),
    (document.getElementById("trackVal").textContent = "50%"),
    (document.getElementById("feedbackText").value = ""),
    document.getElementById("feedbackModal").classList.add("active"));
}
function submitFeedback(e) {
  e.preventDefault();
  const t = document.getElementById("feedbackBookingId").value,
    n = document.getElementById("feedbackConfidence").value,
    o = document.getElementById("feedbackGoalClarity").value,
    s = document.getElementById("feedbackTrack").value,
    a = document.getElementById("feedbackText").value.trim(),
    d = document.getElementById("feedbackSubmitBtn");
  ((d.disabled = !0), (d.textContent = "Saving..."));
  const i = {
    confidenceRating: parseInt(n),
    goalClarity: parseInt(o),
    trackProgress: parseInt(s),
    mentorFeedback: a,
    discussionPoints: "Completed mentoring session.",
    nextSteps: "Keep tracking goals.",
    outcomeTag: "Completed",
  };
  fetch(`${API_BASE}/api/notes/booking/${t}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: "Bearer " + currentToken,
    },
    body: JSON.stringify(i),
  })
    .then((e) => e.json())
    .then((e) => {
      e.success
        ? (toast("Session completed & feedback saved"),
          closeModal("feedbackModal"),
          loadBookingsFromAPI())
        : toast("Error: " + (e.message || "Failed to save notes."));
    })
    .catch((e) => {
      (console.error(e), toast("Connection error"));
    })
    .finally(() => {
      ((d.disabled = !1), (d.textContent = "Save & Complete"));
    });
}
function viewSessionNotes(e) {
  const t = cachedBookings.find((t) => t.id === e);
  if (!t) return void toast("Booking not found");
  const n = t.studentGoal || t.studentClass || "No notes provided by student.";
  document.getElementById("viewStudentGoalText").textContent = n;
  const o = document.getElementById("viewMentorFeedbackSection");
  if (t.sessionNote) {
    const e = t.sessionNote;
    ((document.getElementById("viewConfidenceText").textContent =
      (e.confidenceRating || 0) + "%"),
      (document.getElementById("viewConfidenceBar").style.width =
        (e.confidenceRating || 0) + "%"),
      (document.getElementById("viewGoalText").textContent =
        (e.goalClarity || 0) + "%"),
      (document.getElementById("viewGoalBar").style.width =
        (e.goalClarity || 0) + "%"),
      (document.getElementById("viewTrackText").textContent =
        (e.trackProgress || 0) + "%"),
      (document.getElementById("viewTrackBar").style.width =
        (e.trackProgress || 0) + "%"),
      (document.getElementById("viewFeedbackText").textContent =
        e.mentorFeedback || "No feedback text filled yet."),
      (o.style.display = "block"));
  } else o.style.display = "none";
  document.getElementById("viewNotesModal").classList.add("active");
}
window.onload = () => {
  currentToken && initDashboard();
};
