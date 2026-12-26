const API_BASE = "http://localhost:8080",
  originalFetch = window.fetch;
function closeDrawer() {
  document.getElementById("profileDrawer").classList.remove("open");
}
function closeDrawerOnOverlay(t) {
  "profileDrawer" === t.target.id && closeDrawer();
}
function openDrawer() {
  document.getElementById("profileDrawer").classList.add("open");
}
let toastTimeout;
function toast(t) {
  const e = document.getElementById("toast");
  ((e.textContent = t),
    e.classList.add("show"),
    clearTimeout(toastTimeout),
    (toastTimeout = setTimeout(() => e.classList.remove("show"), 3400)));
}
function showTab(t) {
  document
    .querySelectorAll(".tab-btn")
    .forEach((t) => t.classList.remove("active"));
  const e = document.getElementById("tab-" + t);
  (e && e.classList.add("active"),
    [
      "bookings",
      "mentors",
      "students",
      "admissions",
      "stories",
      "admission-updates",
      "toppers",
      "quotes",
      "admin-management",
      "seminars",
    ].forEach((t) => {
      const e = document.getElementById("tab-" + t + "-content");
      e && (e.style.display = "none");
    }));
  const n = document.getElementById("tab-" + t + "-content");
  (n && (n.style.display = "block"),
    "bookings" === t && renderBookings(),
    "mentors" === t && renderMentors(),
    "students" === t && loadStudentsAdmin(),
    "stories" === t && renderStories(),
    "admission-updates" === t && loadAdmUpdates(),
    "toppers" === t && loadToppersAdmin(),
    "quotes" === t && loadQuotesAdmin(),
    "admin-management" === t && loadAdmins(),
    "seminars" === t && loadSeminars());
}
function initials(t) {
  return (t || "NA")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((t) => t[0].toUpperCase())
    .join("");
}
function fmtDate(t) {
  if (!t) return "Unknown";
  const e = new Date(t);
  return isNaN(e)
    ? "Unknown"
    : e.toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
      });
}
((window.fetch = async function () {
  let [t, e] = arguments;
  if (
    "string" == typeof t &&
    t.includes(API_BASE) &&
    !t.includes("/api/auth/admin/login")
  ) {
    ((e = e || {}), (e.headers = e.headers || {}));
    const t = localStorage.getItem("adminToken");
    t && (e.headers.Authorization = "Bearer " + t);
  }
  const n = await originalFetch(t, e);
  return (
    (401 !== n.status && 403 !== n.status) ||
      (window.location.href = "admin-login.html"),
    n
  );
}),
  document.addEventListener("DOMContentLoaded", () => {
    const t = localStorage.getItem("adminToken");
    if (!t) return void (window.location.href = "admin-login.html");
    applyRoleRestrictions(t);
  }));
function getAdminRole(t) {
  try {
    return JSON.parse(atob(t.split(".")[1])).role;
  } catch (t) {
    return null;
  }
}
function applyRoleRestrictions(t) {
  const e = getAdminRole(t);
  const allTabs = [
    "tab-bookings",
    "tab-mentors",
    "tab-students",
    "tab-admin-management",
    "tab-stories",
    "tab-admission-updates",
    "tab-toppers",
    "tab-quotes",
    "tab-seminars",
  ];
  let allowed = [];
  let title = "Admin Dashboard";
  let desc = "Manage platform activity and settings.";
  if (e === "ROLE_SUPER_ADMIN") {
    allowed = allTabs;
    title = "Super Admin Dashboard";
    desc =
      "Full access to manage mentors, students, bookings, admissions, and system settings.";
  } else if (e === "ROLE_MASTER_ADMIN") {
    allowed = allTabs;
    title = "Platform Admin Dashboard";
    desc =
      "Monitor departments, generate reports, handle escalations, and manage department admins.";
  } else if (e === "ROLE_STUDENT_ADMIN") {
    allowed = ["tab-students"];
    title = "Student Admin Dashboard";
    desc =
      "Manage student registrations, review profiles, and track student activity.";
  } else if (e === "ROLE_MENTOR_ADMIN") {
    allowed = ["tab-mentors"];
    title = "Mentor Admin Dashboard";
    desc =
      "Review mentor applications, approve profiles, and manage mentor availability.";
  } else if (e === "ROLE_BOOKING_ADMIN") {
    allowed = ["tab-bookings"];
    title = "Booking Admin Dashboard";
    desc =
      "Review student booking requests, accept/reject sessions, and send Google Meet links.";
  } else if (e === "ROLE_STORY_ADMIN") {
    allowed = ["tab-stories"];
    title = "Story Admin Dashboard";
    desc = "Review and manage success stories submitted by students.";
  } else if (e === "ROLE_ADMISSION_ADMIN") {
    allowed = ["tab-admission-updates"];
    title = "Admission Admin Dashboard";
    desc =
      "Manage admission notifications, track admission statuses, and update admission alerts.";
  } else if (e === "ROLE_TOPPER_ADMIN") {
    allowed = ["tab-toppers"];
    title = "Topper Admin Dashboard";
    desc = "Manage and highlight topper profiles and achievements.";
  } else if (e === "ROLE_QUOTE_ADMIN") {
    allowed = ["tab-quotes"];
    title = "Quote Admin Dashboard";
    desc = "Manage daily quotes and inspirational messages for the platform.";
  } else if (e === "ROLE_SEMINAR_ADMIN") {
    allowed = ["tab-seminars"];
    title = "Seminar Admin Dashboard";
    desc = "Manage upcoming seminars, speakers, and registrations.";
  }
  const h1 = document.querySelector(".hero h1");
  const p = document.querySelector(".hero p");
  if (h1) h1.textContent = title;
  if (p) p.textContent = desc;
  allTabs.forEach((id) => {
    const el = document.getElementById(id);
    if (el) {
      el.style.display = allowed.includes(id) ? "flex" : "none";
    }
  });
  if (allowed.length > 0) {
    showTab(allowed[0].replace("tab-", ""));
  }
  if (typeof window.refreshAll === "function") window.refreshAll();
}
async function loadAdmins() {
  try {
    const t = await fetch(API_BASE + "/api/superadmin/admins");
    if (t.ok) {
      const e = await t.json(),
        n = document.getElementById("adminsGrid");
      n.innerHTML = e
        .map(
          (t) =>
            `<div class="card" style="padding: 16px;"><h3 style="margin-bottom:8px;">${t.name}</h3><div style="font-size:13px; color:var(--muted); margin-bottom:8px;">${t.email}</div><span class="status-pill" style="background: rgba(251, 191, 36, 0.14); color: #fbbf24;">${t.role}</span><div style="margin-top:16px;"><button class="button secondary" style="padding:6px 12px; font-size:12px;" onclick="deleteAdmin(${t.id})">Delete</button></div></div>`,
        )
        .join("");
    }
  } catch (t) {
    console.error(t);
  }
}
function openCreateAdminModal() {
  const e = getAdminRole(localStorage.getItem("adminToken")),
    n = document.getElementById("caRole");
  if (n) {
    (Array.from(n.options).forEach((t) => {
      "ROLE_MASTER_ADMIN" === e &&
      ("ROLE_SUPER_ADMIN" === t.value || "ROLE_MASTER_ADMIN" === t.value)
        ? (t.style.display = "none")
        : (t.style.display = "block");
    }),
      "ROLE_MASTER_ADMIN" === e &&
        ("ROLE_SUPER_ADMIN" === n.value || "ROLE_MASTER_ADMIN" === n.value) &&
        (n.value = "ROLE_STUDENT_ADMIN"));
  }
  document.getElementById("createAdminModal").style.display = "flex";
}
async function submitCreateAdmin(t) {
  t.preventDefault();
  const e = {
    name: document.getElementById("caName").value,
    email: document.getElementById("caEmail").value,
    password: document.getElementById("caPassword").value,
    role: document.getElementById("caRole").value,
  };
  try {
    const t = await fetch(API_BASE + "/api/superadmin/admins", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(e),
    });
    t.ok
      ? (toast("✅ Admin Created"),
        (document.getElementById("createAdminModal").style.display = "none"),
        document.getElementById("createAdminForm").reset(),
        loadAdmins())
      : toast("❌ Failed to create admin");
  } catch (t) {
    toast("❌ Network error");
  }
}
async function deleteAdmin(t) {
  if (confirm("Are you sure you want to delete this admin?")) {
    try {
      const e = await fetch(API_BASE + "/api/superadmin/admins/" + t, {
        method: "DELETE",
      });
      e.ok
        ? (toast("🗑️ Admin deleted"), loadAdmins())
        : toast("❌ Failed to delete");
    } catch (t) {
      toast("❌ Network error");
    }
  }
}
const DAYS = [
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
function fmtTime(t) {
  const [e, n] = t.split(":").map(Number);
  return `${e % 12 || 12}:${String(n).padStart(2, "0")} ${e < 12 ? "AM" : "PM"}`;
}
function fmtKey(t) {
  return `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, "0")}-${String(t.getDate()).padStart(2, "0")}`;
}
function parseKey(t) {
  const [e, n, o] = t.split("-").map(Number);
  return new Date(e, n - 1, o);
}
function fmtDateDisp(t) {
  const e = parseKey(t);
  return `${DAYS[e.getDay()]}, ${e.getDate()} ${MONS[e.getMonth()]}`;
}
function getSlots() {
  return JSON.parse(localStorage.getItem("vpt_availability") || "[]");
}
function saveSlots(t) {
  (localStorage.setItem("vpt_availability", JSON.stringify(t)),
    updateSlotCount());
}
function updateSlotCount() {
  document.getElementById("slotCount").textContent = getSlots().length;
}
function addSlot() {
  const t = parseInt(document.getElementById("availMentorSelect").value),
    e = document.getElementById("slotDay").value,
    n = document.getElementById("slotStart").value,
    o = document.getElementById("slotEnd").value,
    i = parseInt(document.getElementById("slotDuration").value);
  if (!n || !o || n >= o)
    return void toast("⚠️ Please set a valid start and end time.");
  const s = getSlots(),
    [a, d] = n.split(":").map(Number),
    [r, l] = o.split(":").map(Number);
  let c = 60 * a + d;
  const m = 60 * r + l,
    p = new Date();
  p.setHours(0, 0, 0, 0);
  let g = 0;
  for (let n = 1; n <= 28; n++) {
    const o = new Date(p);
    if ((o.setDate(p.getDate() + n), DAYS[o.getDay()] !== e)) continue;
    const a = fmtKey(o);
    let d = c;
    for (; d + i <= m;) {
      const n = Math.floor(d / 60),
        o = d % 60,
        r = `${String(n).padStart(2, "0")}:${String(o).padStart(2, "0")}`,
        l = `slot-${t}-${a}-${r}`;
      (s.find((t) => t.id === l) ||
        (s.push({
          id: l,
          mentorId: t,
          day: e,
          date: a,
          time: r,
          duration: i,
          isBooked: !1,
        }),
        g++),
        (d += i));
    }
  }
  (saveSlots(s),
    renderSlotsList(),
    toast(
      `✅ Added ${g} slots for ${e} (${n}–${o}, ${i} min each) over the next 4 weeks`,
    ));
}
function deleteSlot(t) {
  (saveSlots(getSlots().filter((e) => e.id !== t)),
    renderSlotsList(),
    toast("🗑 Slot removed"));
}
function clearAllSlots() {
  if (!confirm("Remove ALL availability slots? This cannot be undone.")) return;
  const t = parseInt(document.getElementById("availMentorSelect").value);
  (saveSlots(getSlots().filter((e) => e.mentorId !== t)),
    renderSlotsList(),
    toast("🗑 All slots for this mentor cleared"));
}
function renderSlotsList() {
  const t = parseInt(document.getElementById("availMentorSelect").value),
    e = getSlots()
      .filter((e) => e.mentorId === t)
      .sort(
        (t, e) => t.date.localeCompare(e.date) || t.time.localeCompare(e.time),
      ),
    n = document.getElementById("slotsList");
  if (!e.length)
    return void (n.innerHTML =
      '<p style="color:var(--muted);font-size:14px;">No slots defined yet for this mentor.</p>');
  const o = {};
  (e.forEach((t) => {
    (o[t.day] = o[t.day] || []).push(t);
  }),
    (n.innerHTML = Object.entries(o)
      .map(
        ([t, e]) =>
          `\n      <div style="margin-bottom:6px;">\n        <div style="font-size:11px;font-weight:700;letter-spacing:.08em;text-transform:uppercase;color:var(--accent);margin-bottom:6px;">${t} (${e.length} slots)</div>\n        ${e
            .slice(0, 6)
            .map(
              (t) =>
                `\n          <div class="slot-item">\n            <span class="slot-day" style="font-size:13px;">${fmtDateDisp(t.date)}</span>\n            <span class="slot-time">${fmtTime(t.time)}</span>\n            <span class="slot-dur">${t.duration}min</span>\n            <button class="del-slot" onclick="deleteSlot('${t.id}')">✕</button>\n          </div>`,
            )
            .join(
              "",
            )}\n        ${e.length > 6 ? `<div style="font-size:12px;color:var(--muted);padding:6px 0;">…and ${e.length - 6} more</div>` : ""}\n      </div>`,
      )
      .join(
        '<hr style="border:0;border-top:1px solid rgba(148,163,184,0.1);margin:10px 0;">',
      )));
}
function renderOverview() {
  const t = getSlots()
      .filter((t) => !t.isBooked)
      .sort(
        (t, e) => t.date.localeCompare(e.date) || t.time.localeCompare(e.time),
      ),
    e = document.getElementById("overviewGrid"),
    n = document.getElementById("overviewEmpty");
  if (!t.length) return ((e.innerHTML = ""), void (n.style.display = "block"));
  n.style.display = "none";
  const o = {};
  (t.forEach((t) => {
    if (!o[t.mentorId]) {
      const e = FALLBACK_MENTORS.find((e) => e.id == t.mentorId) || {
        fullName: "Unknown Mentor",
        role: "Mentor",
      };
      o[t.mentorId] = { mentor: e, slots: [] };
    }
    o[t.mentorId].slots.push(t);
  }),
    (e.innerHTML = Object.values(o)
      .map((t) => {
        const e = {};
        t.slots.slice(0, 15).forEach((t) => {
          (e[t.date] = e[t.date] || []).push(t);
        });
        const n = Object.entries(e)
          .map(
            ([t, e]) =>
              `\n        <div style="margin-bottom:12px;">\n          <div style="font-size:12px;font-weight:700;color:var(--muted);margin-bottom:6px;">${fmtDateDisp(t)}</div>\n          <div style="display:flex;flex-wrap:wrap;gap:6px;">\n            ${e.map((t) => `<span style="background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.1);padding:4px 8px;border-radius:6px;font-size:12px;color:#cbd5e1;">${fmtTime(t.time)}</span>`).join("")}\n          </div>\n        </div>\n      `,
          )
          .join("");
        return `\n        <div class="card">\n          <div class="card-head">\n            <div class="avatar" style="width:48px;height:48px;min-width:48px;font-size:1rem;">${initials(t.mentor.fullName)}</div>\n            <div class="card-title">\n              <h3 style="font-size:1rem;">${t.mentor.fullName}</h3>\n              <div class="role" style="font-size:0.8rem;">${t.slots.length} upcoming slots</div>\n            </div>\n          </div>\n          <div style="margin-top:10px;">${n}</div>\n          ${t.slots.length > 15 ? `<div style="font-size:12px;color:var(--muted);margin-top:6px;">+${t.slots.length - 15} more slots loaded...</div>` : ""}\n        </div>\n      `;
      })
      .join("")));
}
let cachedBookings = [];
async function loadBookings() {
  try {
    const t = await fetch(`${API_BASE}/api/admin/bookings`);
    t.ok && (cachedBookings = await t.json());
  } catch (t) {
    console.error("Failed to fetch bookings:", t);
  }
  ((cachedBookings && cachedBookings.length) ||
    (cachedBookings = JSON.parse(localStorage.getItem("vpt_bookings") || "[]")),
    updateBookingCount(),
    renderBookings());
}
function updateBookingCount() {
  const t = cachedBookings.filter((t) => "pending" === t.status).length;
  document.getElementById("bookingCount").textContent = t;
}
function renderBookings() {
  const t = (document.getElementById("bkSearch").value || "").toLowerCase(),
    e = document.getElementById("bkFilter").value,
    n = document.getElementById("bookingsGrid"),
    o = document.getElementById("bookingsEmpty"),
    i = cachedBookings
      .filter((n) => {
        const o =
          `${n.studentName} ${n.mentorName} ${n.scheduledDate}`.toLowerCase();
        return (!t || o.includes(t)) && (!e || n.status === e);
      })
      .sort((t, e) => new Date(e.createdAt) - new Date(t.createdAt));
  if (!i.length) return ((n.innerHTML = ""), void (o.style.display = "block"));
  ((o.style.display = "none"),
    (n.innerHTML = i.map((t) => buildBookingCard(t)).join("")));
}
async function acceptBooking(t) {
  const e = document.getElementById("meet-" + t).value.trim();
  if (e)
    try {
      (
        await fetch(
          `${API_BASE}/api/admin/bookings/${t}/confirm?meetLink=${encodeURIComponent(e)}`,
          { method: "POST" },
        )
      ).ok
        ? (toast("✅ Booking accepted and confirmed."), loadBookings())
        : toast("❌ Failed to accept booking");
    } catch (t) {
      (console.error(t), toast("❌ Network error while accepting booking."));
    }
  else toast("⚠️ Please enter a Google Meet Link first.");
}
async function rejectBooking(t) {
  const e =
    prompt("Enter cancellation reason (optional):") ||
    "Admin rejected the session.";
  try {
    (
      await fetch(
        `${API_BASE}/api/admin/bookings/${t}/cancel?reason=${encodeURIComponent(e)}`,
        { method: "POST" },
      )
    ).ok
      ? (toast("❌ Booking rejected / cancelled."), loadBookings())
      : toast("❌ Failed to reject booking");
  } catch (t) {
    (console.error(t), toast("❌ Network error while rejecting booking."));
  }
}
function buildBookingCard(t) {
  const e = `bk-${t.status}`,
    n =
      {
        pending: "⏳ Pending",
        accepted: "✅ Accepted",
        rejected: "❌ Rejected",
        cancelled: "❌ Cancelled",
      }[t.status] || t.status;
  let o = "";
  return (
    "accepted" === t.status || ("completed" === t.status && t.meetLink)
      ? (o = `\n      <div class="accepted-badge" style="background: rgba(34, 197, 94, 0.1); border: 1px solid rgba(34, 197, 94, 0.2); border-radius: 12px; padding: 12px 16px; margin-top: 14px;">\n        <div style="color: #4ade80; font-weight: 700; font-size: 12px; margin-bottom: 4px;">✅ MEET LINK</div>\n        <a class="meet-link-val" href="${t.meetLink}" target="_blank" style="color: #60a5fa; font-weight: 600; font-size: 14px;">${t.meetLink}</a>\n      </div>`)
      : "cancelled" === t.status || "rejected" === t.status
        ? (o = `\n      <div style="background: rgba(239, 68, 68, 0.1); border: 1px solid rgba(239, 68, 68, 0.2); border-radius: 12px; padding: 12px 16px; margin-top: 14px;">\n        <div style="color: #ef4444; font-weight: 700; font-size: 12px; margin-bottom: 4px;">❌ CANCELLATION REASON</div>\n        <div style="font-size: 14px; color: #fff;">${t.cancellationReason || "No reason provided."}</div>\n      </div>`)
        : "pending" === t.status &&
          (o = `\n      <div class="meet-section" style="margin-top: 14px; width: 100%; box-sizing: border-box;">\n        <div style="font-size:13px;color:var(--muted);">Paste the Google Meet link and click <strong>Accept & Send</strong> to confirm this pending request.</div>\n        <div class="meet-input-row" style="display: flex; flex-direction: column; gap: 8px; margin-top: 8px; width: 100%; box-sizing: border-box;">\n          <input class="meet-input" id="meet-${t.id}" placeholder="https://meet.google.com/xxx-xxxx-xxx" type="url" style="width: 100%; min-width: 0; padding: 10px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.1); background: rgba(255,255,255,0.05); color: #fff; box-sizing: border-box;">\n          <div style="display: flex; gap: 8px; width: 100%;">\n            <button class="send-btn accept-send" onclick="acceptBooking('${t.id}')" style="background: #22c55e; color: #fff; padding: 12px 16px; border: none; border-radius: 8px; font-weight: 600; cursor: pointer; flex: 1;">✅ Accept</button>\n            <button class="send-btn reject-bk" onclick="rejectBooking('${t.id}')" style="background: rgba(239, 68, 68, 0.2); color: #ef4444; padding: 12px 16px; border: 1px solid rgba(239, 68, 68, 0.5); border-radius: 8px; font-weight: 600; cursor: pointer; flex: 1;">❌ Reject</button>\n          </div>\n        </div>\n      </div>`),
    "completed" === t.status &&
      t.studentRating &&
      (o += `\n      <div style="background: rgba(34, 197, 94, 0.1); border: 1px solid rgba(34, 197, 94, 0.2); border-radius: 12px; padding: 12px 16px; margin-top: 14px;">\n        <div style="color: #4ade80; font-weight: 700; font-size: 12px; margin-bottom: 4px;">⭐ STUDENT REVIEW (${"★".repeat(t.studentRating) + "☆".repeat(5 - t.studentRating)})</div>\n        <div style="font-size: 14px; color: #fff; font-style: italic;">"${t.studentComment || "No comment provided."}"</div>\n      </div>`),
    `\n      <div class="booking-card" id="bk-${t.id}">\n        <div class="bk-head" style="border-bottom: 1px solid rgba(255,255,255,0.06); padding-bottom: 12px; margin-bottom: 10px;">\n          <div>\n            <div style="font-size: 11px; text-transform: uppercase; color: var(--saffron); letter-spacing: 0.05em; font-weight: 700; margin-bottom: 4px;">📅 Booking Session Request</div>\n            <div class="bk-student" style="font-size: 1.15rem; color: #fff;">Student: ${t.studentName}</div>\n            <div class="bk-mentor" style="font-size: 0.95rem; color: var(--muted); margin-top: 4px;">Requested Mentor: <strong>${t.mentorName}</strong></div>\n          </div>\n          <span class="bk-status ${e}" style="font-size: 13px; font-weight: 700; padding: 6px 16px; border-radius: 20px;">${n}</span>\n        </div>\n\n        <div class="bk-details" style="display: grid; grid-template-columns: 1fr; gap: 16px; margin-bottom: 14px;">\n          <div class="bk-pill" style="background: rgba(99,102,241,0.08); border: 1px solid rgba(99,102,241,0.15); border-radius: 12px; padding: 12px 16px;">\n            <div class="lbl" style="color: #a5b4fc; font-weight: 700; font-size: 11px; margin-bottom: 4px; text-transform: uppercase;">📅 Session Date & Time</div>\n            <div style="font-size: 14px; font-weight: 600; color: #fff; word-break: break-word; white-space: normal;">Date: ${t.scheduledDate} <span style="color: var(--muted);">|</span> Time: ${fmtTime(t.scheduledTime || "00:00")} (${t.duration} mins)</div>\n          </div>\n\n          <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px;">\n            <div class="bk-pill" style="background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.05); border-radius: 12px; padding: 14px; min-width: 0; word-break: break-word;">\n              <div class="lbl" style="color: var(--saffron); font-weight: 700; font-size: 11px; margin-bottom: 8px; text-transform: uppercase;">🎓 Student Contact Info</div>\n              <div style="display: flex; flex-direction: column; gap: 4px; font-size: 13px;">\n                <div>Name: <strong>${t.studentName}</strong></div>\n                <div>Mobile: <strong style="color: #4ade80;">${t.studentPhone || "N/A"}</strong></div>\n                <div>Email: <a href="mailto:${t.studentEmail}" style="color: #60a5fa; text-decoration: underline; font-weight: 600;">${t.studentEmail}</a></div>\n                <div>Goal: ${t.studentGoal || "N/A"}</div>\n              </div>\n            </div>\n\n            <div class="bk-pill" style="background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.05); border-radius: 12px; padding: 14px; min-width: 0; word-break: break-word;">\n              <div class="lbl" style="color: var(--saffron); font-weight: 700; font-size: 11px; margin-bottom: 8px; text-transform: uppercase;">👥 Teacher / Mentor Contact Info</div>\n              <div style="display: flex; flex-direction: column; gap: 4px; font-size: 13px;">\n                <div>Name: <strong>${t.mentorName}</strong></div>\n                <div>Mobile: <strong style="color: #4ade80;">${t.mentorPhone || "N/A"}</strong></div>\n                <div>Email: <a href="mailto:${t.mentorEmail}" style="color: #60a5fa; text-decoration: underline; font-weight: 600;">${t.mentorEmail}</a></div>\n              </div>\n            </div>\n          </div>\n        </div>\n        ${o.replace('<div style="display: flex; gap: 8px; width: 100%;">', '<div class="meet-action-btns" style="display: flex; gap: 8px; width: 100%;">')}\n      </div>\n    `
  );
}
function addAdmission() {
  const t = document.getElementById("admTitle").value,
    e = document.getElementById("admDesc").value,
    n = document.getElementById("admStatus").value,
    o = document.getElementById("admDate").value;
  if (!t || !e) return void toast("⚠️ Please fill in title and description");
  const i = getAdmissions();
  (i.unshift({
    id: "adm-" + Date.now(),
    title: t,
    desc: e,
    status: n,
    date: o,
  }),
    localStorage.setItem("vpt_admissions", JSON.stringify(i)),
    (document.getElementById("admTitle").value = ""),
    (document.getElementById("admDesc").value = ""),
    renderAdmissions(),
    toast("✅ Admission update published!"));
}
function deleteAdmission(t) {
  const e = getAdmissions().filter((e) => e.id !== t);
  (localStorage.setItem("vpt_admissions", JSON.stringify(e)),
    renderAdmissions(),
    toast("🗑 Update removed"));
}
function logoutAdmin() {
  localStorage.removeItem("adminToken");
  window.location.href = "admin-login.html";
}
