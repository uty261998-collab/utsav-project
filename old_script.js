
const DAYS_LONG = ['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
const MONS = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];

let currentMentorId = null;
let currentToken = localStorage.getItem('vpt_mentor_token');
let toastTimer = null;

function togglePassword() {
  const pwd = document.getElementById('loginPassword');
  const btn = event.currentTarget;
  if(pwd.type === 'password') {
    pwd.type = 'text';
    btn.textContent = '👁️‍🗨️';
  } else {
    pwd.type = 'password';
    btn.textContent = '👁️';
  }
}

function initials(n){ return (n||'VP').split(' ').map(w=>w[0]).join('').slice(0,2).toUpperCase(); }
function fmtTime(t){ const[h,m]=t.split(':').map(Number); return `${h%12||12}:${String(m).padStart(2,'0')} ${h<12?'AM':'PM'}`; }
function fmtKey(d){ return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`; }
function parseKey(s){ const[y,mo,d]=s.split('-').map(Number); return new Date(y,mo-1,d); }
function fmtDateDisp(k){ const d=parseKey(k); return `${DAYS_LONG[d.getDay()]}, ${d.getDate()} ${MONS[d.getMonth()]}`; }

function toast(msg){ const el=document.getElementById('toast'); el.textContent=msg; el.classList.add('show'); clearTimeout(toastTimer); toastTimer=setTimeout(()=>el.classList.remove('show'),3200); }

// ── MENTOR LOGIN & INIT ─────────────────────────────────────────────────────
async function loginMentor() {
  const email = document.getElementById('loginEmail').value.trim();
  const password = document.getElementById('loginPassword').value.trim();
  const msg = document.getElementById('loginMsg');
  
  if(!email || !password) {
    msg.innerHTML = 'Please enter email and password.';
    msg.style.display = 'block'; return;
  }
  
  try {
    const res = await fetch('http://localhost:8080/api/auth/mentor/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });
    const data = await res.json();
    if(data.success) {
      localStorage.setItem('vpt_mentor_token', data.token);
      currentToken = data.token;
      initDashboard();
    } else {
      let errorHtml = data.message || 'Login failed';
      if (data.message === "No mentor found with this email.") {
        errorHtml += `<br><a href="mentor-register.html" style="color:var(--indigo); text-decoration:underline; display:inline-block; margin-top:8px;">Click here to Register</a>`;
      } else if (data.message === "Incorrect password.") {
        errorHtml += `<br><a href="#" onclick="alert('Forgot password flow will be implemented here!'); return false;" style="color:var(--saffron); text-decoration:underline; display:inline-block; margin-top:8px;">Forgot Password?</a>`;
      }
      msg.innerHTML = errorHtml;
      msg.style.display = 'block';
    }
  } catch(e) {
    msg.innerHTML = 'Server error. Is the backend running?'; msg.style.display = 'block';
  }
}

function logoutMentor() {
  localStorage.removeItem('vpt_mentor_token');
  location.reload();
}

async function initDashboard(){
  if(!currentToken) return;
  
  try {
    const res = await fetch('http://localhost:8080/api/mentors/me', {
      headers: { 'Authorization': 'Bearer ' + currentToken }
    });
    if(res.status === 401 || res.status === 403) { logoutMentor(); return; }
    
    const mentor = await res.json();
    currentMentorId = mentor.id;
    
    document.getElementById('loginWrap').style.display = 'none';
    document.getElementById('dashboardWrap').style.display = 'block';
    
    const ini = initials(mentor.fullName);
    document.getElementById('topAvatar').textContent  = ini;
    document.getElementById('topName').textContent    = mentor.fullName;
    document.getElementById('sideAvatar').textContent = ini;
    document.getElementById('sideName').textContent   = mentor.fullName;
    document.getElementById('sideRole').textContent   = mentor.expertise || 'Mentor';
    document.getElementById('sideRating').textContent = `${(mentor.avgRating || 0).toFixed(1)} rated`;
    document.getElementById('profileLink').href = `./mentor-profile.html?id=${currentMentorId}`;
    
    loadBookingsFromAPI();
    loadSlotsFromAPI();
  } catch(e) {
    toast('Error connecting to server.');
  }
}

// ── TABS ─────────────────────────────────────────────────────────────
function showTab(name){
  document.getElementById('tabAvailContent').style.display  = name==='avail'    ? 'block' : 'none';
  document.getElementById('tabSessionsContent').style.display = name==='sessions' ? 'block' : 'none';
  document.getElementById('tabAvail').classList.toggle('active', name==='avail');
  document.getElementById('tabSessions').classList.toggle('active', name==='sessions');
  if(name==='sessions') renderSessions();
}

// ── SLOT STORAGE ─────────────────────────────────────────────────────
let cachedSlots = [];

function loadSlotsFromAPI() {
  fetch(`http://localhost:8080/api/slots/mentor/${currentMentorId}`, {
    headers: { 'Authorization': 'Bearer ' + currentToken }
  })
  .then(r => r.json())
  .then(data => {
    cachedSlots = data;
    renderSlots();
    updateStats();
  }).catch(() => toast('Could not load slots.'));
}


function addSlot(){
  const day   = document.getElementById('slotDay').value;
  const start = document.getElementById('slotStart').value;
  const end   = document.getElementById('slotEnd').value;
  const dur   = parseInt(document.getElementById('slotDur').value);

  const today = new Date(); today.setHours(0,0,0,0);
  let slotsToSave = [];

  // Generate for next 8 weeks on the chosen day
  for(let i=1; i<=56; i++){
    const d = new Date(today); d.setDate(today.getDate()+i);
    if(DAYS_LONG[d.getDay()]!==day) continue;
    const dateKey = fmtKey(d);
    const [sh,sm]=start.split(':').map(Number);
    const [eh,em]=end.split(':').map(Number);
    let cur=sh*60+sm;
    const endMin=eh*60+em;
    while(cur+dur<=endMin){
      const hh=Math.floor(cur/60), mm=cur%60;
      const timeStr=`${String(hh).padStart(2,'0')}:${String(mm).padStart(2,'0')}`;
      const id=`${currentMentorId}-${dateKey}-${timeStr}`;
      if(!cachedSlots.find(s=>s.id===id)){
        slotsToSave.push({id, day, date:dateKey, time:timeStr, duration:dur, booked:false});
      }
      cur+=dur;
    }
  }
  if (slotsToSave.length > 0) {
    fetch(`http://localhost:8080/api/slots/mentor/${currentMentorId}/batch`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + currentToken },
      body: JSON.stringify(slotsToSave)
    }).then(r=>r.json()).then(res => {
      if(res.success) {
        toast(`✅ Added ${slotsToSave.length} slots for every ${day}`);
        loadSlotsFromAPI();
      } else {
        toast('❌ Failed to save slots.');
      }
    });
  } else {
    toast(`⚠️ No new slots to add. They might already exist.`);
  }
}

function deleteSlot(id){
  fetch(`http://localhost:8080/api/slots/${id}`, {
    method: 'DELETE',
    headers: { 'Authorization': 'Bearer ' + currentToken }
  }).then(r=>r.json()).then(res => {
    if(res.success) {
      toast('🗑 Slot deleted');
      loadSlotsFromAPI();
    }
  });
}

function clearSlots(){
  if(!confirm(`Remove all your availability slots?`)) return;
  fetch(`http://localhost:8080/api/slots/mentor/${currentMentorId}`, {
    method: 'DELETE',
    headers: { 'Authorization': 'Bearer ' + currentToken }
  }).then(r=>r.json()).then(res => {
    if(res.success) {
      toast('🗑 All your slots have been cleared');
      loadSlotsFromAPI();
    }
  });
}

function renderSlots(){
  const slots = cachedSlots;
  const container = document.getElementById('slotsList');
  const cnt = slots.length;
  document.getElementById('slotCnt').textContent = cnt;
  document.getElementById('slotCountLabel').textContent = cnt ? `(${cnt} slots across ${[...new Set(slots.map(s=>s.day))].join(', ')})` : '';

  if(!cnt){
    container.innerHTML=`<div class="no-slots-txt">📅 No slots yet. Add your first availability slot above - students will see them on your profile immediately.</div>`;
    return;
  }

  // Group by day name
  const byDay = {};
  slots.forEach(s=>{ (byDay[s.day]=byDay[s.day]||[]).push(s); });

  container.innerHTML = Object.entries(byDay).map(([day, ds])=>`
    <div class="day-group">
      <div class="day-label">${day} &nbsp;·&nbsp; ${ds.length} slots</div>
      <div class="slot-chips">
        ${ds.slice(0,12).map(s=>{
          const isBooked = s.booked;
          return `
          <div class="slot-chip" style="${isBooked ? 'background:var(--secondary); color:var(--muted); opacity:0.8; border-color:transparent;' : ''}">
            📅 ${fmtDateDisp(s.date)} &nbsp; ${fmtTime(s.time)}
            <span class="dur" style="${isBooked ? 'background:transparent;' : ''}">${s.duration}min</span>
            ${isBooked ? '<span style="font-size:12px; font-weight:700; color:var(--emerald); margin-left:8px;">✅ Booked</span>' : `<button class="del" onclick="deleteSlot('${s.id}')" title="Remove">✕</button>`}
          </div>`
        }).join('')}
        ${ds.length>12?`<div class="slot-chip" style="opacity:.6">+${ds.length-12} more</div>`:''}
      </div>
    </div>`).join('');
}

// ── SESSIONS (Real API) ───────────────────────────────────────────────
let cachedBookings = [];

function loadBookingsFromAPI(){
  fetch(`http://localhost:8080/api/bookings/mentor/${currentMentorId}`, {
    headers: { 'Authorization': 'Bearer ' + currentToken }
  })
  .then(r => r.json())
    .then(bks => {
      cachedBookings = bks;
      updateStats();
      renderSessions();
    })
    .catch(() => {
      document.getElementById('sessionsList').innerHTML =
        '<div class="empty-box"><div class="ico">🔌</div><h3>Backend not connected</h3><p>Start the Spring Boot server to see real bookings.</p></div>';
    });
}

function updateStats(){
  const bks = cachedBookings;
  document.getElementById('statTotal').textContent     = bks.length;
  document.getElementById('statPending').textContent   = bks.filter(b=>b.status==='pending').length;
  document.getElementById('statConfirmed').textContent = bks.filter(b=>b.status==='confirmed').length;
  document.getElementById('statSlots').textContent     = cachedSlots.length;
  document.getElementById('sessionCnt').textContent    = bks.filter(b=>b.status==='pending').length;
}

function acceptSession(id){
  const link = document.getElementById(`meet-${id}`).value.trim();
  if(!link||!link.startsWith('http')){ toast('⚠️ Paste a valid Google Meet link first'); return; }
  fetch(`http://localhost:8080/api/bookings/${id}/confirm?meetLink=${encodeURIComponent(link)}`, { 
    method:'POST',
    headers: { 'Authorization': 'Bearer ' + currentToken }
  })
    .then(r => r.json())
    .then(res => {
      if(res.success){ toast('✅ Session confirmed! Send the Meet link to the student below.'); loadBookingsFromAPI(); }
      else toast('❌ ' + res.message);
    })
    .catch(() => toast('❌ Server error - could not confirm booking'));
}

function rejectSession(id){
  if(!confirm('Reject this booking request?')) return;
  fetch(`http://localhost:8080/api/bookings/${id}/cancel`, { 
    method:'POST',
    headers: { 'Authorization': 'Bearer ' + currentToken }
  })
    .then(r => r.json())
    .then(res => {
      if(res.success){ toast('❌ Booking cancelled'); loadBookingsFromAPI(); }
      else toast('❌ ' + res.message);
    })
    .catch(() => toast('❌ Server error - could not cancel booking'));
}

function buildNotifyLinks(b){
  const dateDisp=fmtDateDisp(b.scheduledDate), timeDisp=fmtTime(b.scheduledTime);
  const wa=encodeURIComponent(`🎓 Your session is CONFIRMED!\n\nDear ${b.studentName},\n\nYour session with me (${b.mentorName}) has been confirmed.\n\n📅 Date: ${dateDisp}\n🕐 Time: ${timeDisp}\n⏱ Duration: ${b.duration} min\n\n🔗 Google Meet Link:\n${b.meetLink}\n\nPlease join 5 minutes early!\n\n- ${b.mentorName}\nUtsavPath`);
  const es=encodeURIComponent(`📌 Session Confirmed - UtsavPath`);
  const eb=encodeURIComponent(`Dear ${b.studentName},\n\nYour session with ${b.mentorName} is confirmed!\n\n📅 Date: ${dateDisp}\n🕐 Time: ${timeDisp}\n⏱ Duration: ${b.duration} minutes\n\n🔗 Google Meet:\n${b.meetLink}\n\nJoin 5 minutes before the session. See you soon!\n\n- ${b.mentorName}, UtsavPath`);
  return `
    <a class="wa-send" href="https://wa.me/91${b.studentPhone}?text=${wa}" target="_blank" rel="noopener">💬 Send via WhatsApp</a>
    <a class="em-send" href="mailto:${b.studentEmail}?subject=${es}&body=${eb}">✉️ Send via Email</a>
  `;
}

function renderSessions(){
  const bks = [...cachedBookings].sort((a,b)=>new Date(b.createdAt)-new Date(a.createdAt));
  const container = document.getElementById('sessionsList');

  if(!bks.length){
    container.innerHTML=`<div class="empty-box"><div class="ico">📭</div><h3>No session requests yet</h3><p>Once students book sessions from your profile, they'll appear here for you to review and confirm.</p></div>`;
    return;
  }

  const statusMap={pending:['s-pending','⏳ Pending'],confirmed:['s-accepted','✅ Confirmed'],cancelled:['s-rejected','❌ Cancelled']};

  container.innerHTML = bks.map(b=>{
    const [sClass,sLabel]=statusMap[b.status]||['s-pending','⏳ Pending'];
    const actions = b.status==='pending' ? `
      <div class="bi-actions">
        <input class="meet-input" id="meet-${b.id}" type="url" placeholder="https://meet.google.com/xxx-xxxx-xxx">
        <button class="accept-btn" onclick="acceptSession(${b.id})">✅ Accept &amp; Confirm</button>
        <button class="reject-btn" onclick="rejectSession(${b.id})">✕ Cancel</button>
      </div>` :
      b.status==='confirmed' ? `
      <div class="bi-actions">
        <span style="font-size:13px;color:var(--emerald);font-weight:600;">Meet: <a href="${b.meetLink}" target="_blank" style="color:var(--indigo);text-decoration:underline;">${b.meetLink}</a></span>
      </div>
      <div class="bi-actions">${buildNotifyLinks(b)}</div>` : '';

    return `<div class="booking-item" id="bk-${b.id}">
      <div class="bi-head">
        <div>
          <div class="bi-student">👤 ${b.studentName}</div>
          <div class="bi-date">${fmtDateDisp(b.scheduledDate)} · ${fmtTime(b.scheduledTime)} · ${b.duration} min</div>
        </div>
        <span class="bi-status ${sClass}">${sLabel}</span>
      </div>
      <div class="bi-pills">
        <div class="bi-pill">📱 <strong>WhatsApp:</strong> +91 ${b.studentPhone}</div>
        <div class="bi-pill">✉️ <strong>Email:</strong> ${b.studentEmail}</div>
        <div class="bi-pill">🔖 <strong>Booking ID:</strong> #${b.id}</div>
      </div>
      ${b.studentGoal?`<div class="bi-msg">"${b.studentGoal}"</div>`:''}
      ${actions}
    </div>`;
  }).join('');
}

// ── INIT ─────────────────────────────────────────────────────────────
if(currentToken) {
  initDashboard();
}
