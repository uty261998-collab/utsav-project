
  function closeDrawer() { document.getElementById('profileDrawer').classList.remove('open'); }
  function closeDrawerOnOverlay(e) { if(e.target.id === 'profileDrawer') closeDrawer(); }
  function openDrawer() { document.getElementById('profileDrawer').classList.add('open'); }

  let toastTimeout;
  function toast(msg) {
    const el = document.getElementById('toast');
    el.textContent = msg; el.classList.add('show');
    clearTimeout(toastTimeout);
    toastTimeout = setTimeout(() => el.classList.remove('show'), 3400);
  }

  function showTab(name) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    const btn = document.getElementById('tab-' + name);
    if(btn) btn.classList.add('active');
    
    const tabs = ['avail', 'overview', 'bookings', 'mentors', 'admissions', 'stories', 'admission-updates', 'toppers', 'quotes'];
    tabs.forEach(t => {
      const el = document.getElementById('tab-' + t + '-content');
      if (el) el.style.display = 'none';
    });
    const target = document.getElementById('tab-' + name + '-content');
    if (target) target.style.display = 'block';

    if (name==='overview') renderOverview();
    if (name==='bookings') renderBookings();
    if (name==='mentors') renderMentors();
    if (name==='stories') renderStories();
    if (name==='admission-updates') loadAdmUpdates();
    if (name==='toppers') loadToppersAdmin();
    if (name==='quotes') loadQuotesAdmin();
  }

  // ─── UTILITIES ───────────────────────────────────────────────────────
  function initials(n) { return (n||'NA').split(' ').filter(Boolean).slice(0,2).map(p=>p[0].toUpperCase()).join(''); }
  function fmtDate(v) { if(!v) return 'Unknown'; const d=new Date(v); return isNaN(d)?'Unknown':d.toLocaleDateString('en-IN',{day:'numeric',month:'short',year:'numeric'}); }

  const DAYS=['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
  const MONS=['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
  function fmtTime(t){const[h,m]=t.split(':').map(Number);return `${h%12||12}:${String(m).padStart(2,'0')} ${h<12?'AM':'PM'}`;}
  function fmtKey(d){return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;}
  function parseKey(s){const[y,m,d]=s.split('-').map(Number);return new Date(y,m-1,d);}
  function fmtDateDisp(key){const d=parseKey(key);return `${DAYS[d.getDay()]}, ${d.getDate()} ${MONS[d.getMonth()]}`;}

  // ─── AVAILABILITY ─────────────────────────────────────────────────────
  function getSlots() { return JSON.parse(localStorage.getItem('vpt_availability')||'[]'); }
  function saveSlots(s){ localStorage.setItem('vpt_availability',JSON.stringify(s)); updateSlotCount(); }
  function updateSlotCount(){ document.getElementById('slotCount').textContent = getSlots().length; }

  function addSlot() {
    const mentorId = parseInt(document.getElementById('availMentorSelect').value);
    const day      = document.getElementById('slotDay').value;
    const start    = document.getElementById('slotStart').value;
    const end      = document.getElementById('slotEnd').value;
    const dur      = parseInt(document.getElementById('slotDuration').value);

    if (!start || !end || start >= end) { toast('⚠️ Please set a valid start and end time.'); return; }

    // Generate time slots every `dur` minutes between start and end
    const slots = getSlots();
    const [sh,sm] = start.split(':').map(Number);
    const [eh,em] = end.split(':').map(Number);
    let cur = sh*60+sm;
    const endMin = eh*60+em;
    const today = new Date(); today.setHours(0,0,0,0);

    let added = 0;
    // Generate for next 28 days
    for (let dayOffset=1; dayOffset<=28; dayOffset++) {
      const d = new Date(today); d.setDate(today.getDate()+dayOffset);
      if (DAYS[d.getDay()] !== day) continue;
      const dateKey = fmtKey(d);
      let t = cur;
      while (t + dur <= endMin) {
        const hh = Math.floor(t/60), mm = t%60;
        const timeStr = `${String(hh).padStart(2,'0')}:${String(mm).padStart(2,'0')}`;
        const id = `slot-${mentorId}-${dateKey}-${timeStr}`;
        if (!slots.find(s=>s.id===id)) {
          slots.push({ id, mentorId, day, date:dateKey, time:timeStr, duration:dur, isBooked:false });
          added++;
        }
        t += dur;
      }
    }
    saveSlots(slots);
    renderSlotsList();
    toast(`✅ Added ${added} slots for ${day} (${start}–${end}, ${dur} min each) over the next 4 weeks`);
  }

  function deleteSlot(id) {
    const slots = getSlots().filter(s=>s.id!==id);
    saveSlots(slots); renderSlotsList();
    toast('🗑 Slot removed');
  }

  function clearAllSlots() {
    if (!confirm('Remove ALL availability slots? This cannot be undone.')) return;
    const mentorId = parseInt(document.getElementById('availMentorSelect').value);
    const slots = getSlots().filter(s=>s.mentorId!==mentorId);
    saveSlots(slots); renderSlotsList();
    toast('🗑 All slots for this mentor cleared');
  }

  function renderSlotsList() {
    const mentorId = parseInt(document.getElementById('availMentorSelect').value);
    const slots = getSlots().filter(s=>s.mentorId===mentorId).sort((a,b)=>a.date.localeCompare(b.date)||a.time.localeCompare(b.time));
    const container = document.getElementById('slotsList');
    if (!slots.length) { container.innerHTML='<p style="color:var(--muted);font-size:14px;">No slots defined yet for this mentor.</p>'; return; }

    // Group by day
    const byDay = {};
    slots.forEach(s => { (byDay[s.day]=byDay[s.day]||[]).push(s); });
    container.innerHTML = Object.entries(byDay).map(([day, daySlots]) => `
      <div style="margin-bottom:6px;">
        <div style="font-size:11px;font-weight:700;letter-spacing:.08em;text-transform:uppercase;color:var(--accent);margin-bottom:6px;">${day} (${daySlots.length} slots)</div>
        ${daySlots.slice(0,6).map(s=>`
          <div class="slot-item">
            <span class="slot-day" style="font-size:13px;">${fmtDateDisp(s.date)}</span>
            <span class="slot-time">${fmtTime(s.time)}</span>
            <span class="slot-dur">${s.duration}min</span>
            <button class="del-slot" onclick="deleteSlot('${s.id}')">✕</button>
          </div>`).join('')}
        ${daySlots.length>6?`<div style="font-size:12px;color:var(--muted);padding:6px 0;">…and ${daySlots.length-6} more</div>`:''}
      </div>`).join('<hr style="border:0;border-top:1px solid rgba(148,163,184,0.1);margin:10px 0;">');
  }

  function renderOverview() {
    const slots = getSlots().filter(s => !s.isBooked).sort((a,b)=>a.date.localeCompare(b.date)||a.time.localeCompare(b.time));
    const grid = document.getElementById('overviewGrid');
    const empty = document.getElementById('overviewEmpty');
    
    if (!slots.length) { grid.innerHTML = ''; empty.style.display = 'block'; return; }
    empty.style.display = 'none';

    // Group by Mentor
    const byMentor = {};
    slots.forEach(s => {
      if (!byMentor[s.mentorId]) {
        const m = FALLBACK_MENTORS.find(fm => fm.id == s.mentorId) || { fullName: 'Unknown Mentor', role: 'Mentor' };
        byMentor[s.mentorId] = { mentor: m, slots: [] };
      }
      byMentor[s.mentorId].slots.push(s);
    });

    grid.innerHTML = Object.values(byMentor).map(mData => {
      // Group mentor slots by date
      const byDate = {};
      mData.slots.slice(0, 15).forEach(s => { (byDate[s.date] = byDate[s.date]||[]).push(s); });
      
      const slotsHtml = Object.entries(byDate).map(([date, dSlots]) => `
        <div style="margin-bottom:12px;">
          <div style="font-size:12px;font-weight:700;color:var(--muted);margin-bottom:6px;">${fmtDateDisp(date)}</div>
          <div style="display:flex;flex-wrap:wrap;gap:6px;">
            ${dSlots.map(s => `<span style="background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.1);padding:4px 8px;border-radius:6px;font-size:12px;color:#cbd5e1;">${fmtTime(s.time)}</span>`).join('')}
          </div>
        </div>
      `).join('');

      return `
        <div class="card">
          <div class="card-head">
            <div class="avatar" style="width:48px;height:48px;min-width:48px;font-size:1rem;">${initials(mData.mentor.fullName)}</div>
            <div class="card-title">
              <h3 style="font-size:1rem;">${mData.mentor.fullName}</h3>
              <div class="role" style="font-size:0.8rem;">${mData.slots.length} upcoming slots</div>
            </div>
          </div>
          <div style="margin-top:10px;">${slotsHtml}</div>
          ${mData.slots.length > 15 ? `<div style="font-size:12px;color:var(--muted);margin-top:6px;">+${mData.slots.length - 15} more slots loaded...</div>` : ''}
        </div>
      `;
    }).join('');
  }

  // ─── BOOKINGS ─────────────────────────────────────────────────────────
  function getBookings() { return JSON.parse(localStorage.getItem('vpt_bookings')||'[]'); }
  function saveBookings(b){ localStorage.setItem('vpt_bookings',JSON.stringify(b)); }
  function updateBookingCount(){ document.getElementById('bookingCount').textContent = getBookings().filter(b=>b.status==='pending').length; }

  function renderBookings() {
    const bks = getBookings();
    const q     = (document.getElementById('bkSearch').value||'').toLowerCase();
    const filt  = document.getElementById('bkFilter').value;
    const grid  = document.getElementById('bookingsGrid');
    const empty = document.getElementById('bookingsEmpty');

    const filtered = bks.filter(b => {
      const txt = `${b.studentName} ${b.mentorName} ${b.scheduledDate}`.toLowerCase();
      return (!q || txt.includes(q)) && (!filt || b.status===filt);
    }).sort((a,b)=>new Date(b.createdAt)-new Date(a.createdAt));

    document.getElementById('bookingCount').textContent = bks.filter(b=>b.status==='pending').length;

    if (!filtered.length) {
      grid.innerHTML = ''; empty.style.display='block'; return;
    }
    empty.style.display='none';
    grid.innerHTML = filtered.map(b => buildBookingCard(b)).join('');
  }

  function buildBookingCard(b) {
    const statusClass = `bk-${b.status}`;
    const statusLabel = {pending:'⏳ Pending',accepted:'✅ Accepted',rejected:'❌ Rejected'}[b.status]||b.status;

    const meetSection = b.status === 'accepted' ? `
      <div class="accepted-badge">
        ✅ Session confirmed &nbsp;|&nbsp;
        Meet: <a class="meet-link-val" href="${b.meetLink}" target="_blank">${b.meetLink}</a>
      </div>
      <div class="notify-row">
        ${buildNotifyLinks(b)}
      </div>
    ` : b.status === 'pending' ? `
      <div class="meet-section">
        <div style="font-size:13px;color:var(--muted);">Paste the Google Meet link and click <strong>Accept & Send</strong> to notify the student.</div>
        <div class="meet-input-row">
          <input class="meet-input" id="meet-${b.id}" placeholder="https://meet.google.com/xxx-xxxx-xxx" type="url">
          <button class="send-btn accept-send" onclick="acceptBooking('${b.id}')">✅ Accept & Send</button>
          <button class="send-btn reject-bk" onclick="rejectBooking('${b.id}')">✕ Reject</button>
        </div>
      </div>` : `<div style="font-size:13px;color:#f87171;">This booking has been rejected.</div>`;

    return `
      <div class="booking-card" id="bk-${b.id}">
        <div class="bk-head">
          <div>
            <div class="bk-student">${b.studentName}</div>
            <div class="bk-mentor">Session with ${b.mentorName}</div>
          </div>
          <span class="bk-status ${statusClass}">${statusLabel}</span>
        </div>
        <div class="bk-details">
          <div class="bk-pill">
            <div class="lbl">Date &amp; Time</div>
            <div>${b.scheduledDate} at ${fmtTime(b.scheduledTime || '00:00')} (${b.duration}m)</div>
          </div>
          <div class="bk-pill">
            <div class="lbl">Student Info</div>
            <div>${b.studentClass} • ${b.studentGoal}</div>
          </div>
        </div>
        ${meetSection}
      </div>
    `;
  }
  
  function addAdmission() {
    const title = document.getElementById('admTitle').value;
    const desc = document.getElementById('admDesc').value;
    const status = document.getElementById('admStatus').value;
    const date = document.getElementById('admDate').value;
    if (!title || !desc) { toast('⚠️ Please fill in title and description'); return; }
    
    const adms = getAdmissions();
    adms.unshift({ id:'adm-'+Date.now(), title, desc, status, date });
    localStorage.setItem('vpt_admissions', JSON.stringify(adms));
    
    document.getElementById('admTitle').value = '';
    document.getElementById('admDesc').value = '';
    renderAdmissions();
    toast('✅ Admission update published!');
  }
  
  function deleteAdmission(id) {
    const adms = getAdmissions().filter(a => a.id !== id);
    localStorage.setItem('vpt_admissions', JSON.stringify(adms));
    renderAdmissions();
    toast('🗑 Update removed');
  }

  // ─── SUCCESS STORIES ──────────────────────────────────────────────────
  async function renderStories() {
    const grid = document.getElementById('storiesGrid');
    const empty = document.getElementById('storiesEmpty');
    try {
      const res = await fetch('http://localhost:8080/api/stories/all');
      const data = await res.json();
      
      const pendingStories = data.filter(s => !s.approved);
      document.getElementById('storyCount').textContent = pendingStories.length;
      
      if (!data.length) { 
        grid.innerHTML = ''; 
        empty.style.display = 'block'; 
        empty.innerHTML = `<h3>No stories found</h3><p>There are no success stories submitted yet.</p>`;
        return; 
      }
      empty.style.display = 'none';
      
      grid.innerHTML = data.map(s => {
        let mediaHtml = '';
        if (s.videoName) {
          mediaHtml = `<div style="margin-top: 16px; width: 100%; border-radius: 8px; overflow: hidden;"><video src="http://localhost:8080/uploads/${s.videoName}" style="width: 100%; max-height: 300px; object-fit: contain; background: #000;" controls></video></div>`;
        } else if (s.photoName) {
          mediaHtml = `<div style="margin-top: 16px; width: 100%; border-radius: 8px; overflow: hidden;"><img src="http://localhost:8080/uploads/${s.photoName}" style="width: 100%; max-height: 300px; object-fit: contain; background: #f3f4f6;" alt="Story media"></div>`;
        } else {
          mediaHtml = `<div style="margin-top: 16px; width: 100%; padding: 30px; border-radius: 8px; background: #f8fafc; border: 1px dashed #cbd5e1; text-align: center; color: #64748b; font-size: 13px;">No video or photo attached</div>`;
        }

        return `
        <article class="card">
          <div class="card-head">
            <div class="avatar" style="background:${s.color || 'var(--saffron)'}">${initials(s.studentName)}</div>
            <div class="card-title">
              <h3>${s.studentName}</h3>
              <div class="role">${s.studentDetails}</div>
            </div>
          </div>
          <div class="tag-list" style="margin-top:12px;">
            <span class="tag" style="background:rgba(16,185,129,0.1); color:#10b981;">⭐ ${s.achievementTag}</span>
          </div>
          ${mediaHtml}
          <p class="bio" style="font-style:italic;">"${s.story}"</p>
          <div class="card-footer">
            ${s.approved 
              ? `<span class="status-pill" style="background:rgba(34,197,94,0.15); color:#4ade80;">Approved</span>` 
              : `<span class="status-pill status-pending">Pending</span>`}
            <div class="card-actions">
              ${!s.approved ? `<button class="approve" onclick="handleStory(${s.id}, 'approve')">Approve</button>` : ''}
              <button class="reject" onclick="handleStory(${s.id}, 'reject')">Delete</button>
            </div>
          </div>
        </article>
        `;
      }).join('');
    } catch (e) { 
      console.error(e); 
      toast('Error loading stories'); 
    }
  }

  async function updateStoryCount() {
    try {
      const res = await fetch('http://localhost:8080/api/stories/all');
      const data = await res.json();
      const pending = data.filter(s => !s.approved).length;
      document.getElementById('storyCount').textContent = pending;
    } catch (e) {
      console.error('Failed to get story count');
    }
  }
  
  async function handleStory(id, action) {
    const isApprove = action === 'approve';
    if (!confirm(`Are you sure you want to ${isApprove ? 'approve' : 'delete'} this story?`)) return;
    
    try {
      const endpoint = isApprove 
        ? `http://localhost:8080/api/stories/${id}/approve`
        : `http://localhost:8080/api/stories/${id}`;
        
      const res = await fetch(endpoint, { method: isApprove ? 'PUT' : 'DELETE' });
      if (res.ok) { 
        toast(`✅ Story ${isApprove ? 'approved' : 'deleted'} successfully`); 
        renderStories(); 
      } else {
        toast(`❌ Failed to ${action} story`);
      }
    } catch(e) { 
      console.error(e); 
      toast('Network error'); 
    }
  }

  // ── MENTOR APPLICATIONS ──
  async function renderMentors() {
    const grid = document.getElementById('mentorGrid');
    const empty = document.getElementById('emptyState');
    try {
      const res = await fetch('http://localhost:8080/api/admin/mentors/pending');
      const data = await res.json();
      document.getElementById('mentorCount').textContent = data.length;
      if (!data.length) { grid.innerHTML = ''; empty.style.display = 'block'; return; }
      empty.style.display = 'none';
      grid.innerHTML = data.map(m => `
        <article class="card">
          <div class="card-head">
            <div class="avatar">${initials(m.fullName)}</div>
            <div class="card-title">
              <h3>${m.fullName}</h3>
              <div class="role">${m.expertise || 'No expertise'}</div>
            </div>
          </div>
          <p class="bio">${m.bio || 'No bio provided.'}</p>
          <div class="card-footer">
            <span class="status-pill status-pending">Pending</span>
            <div class="card-actions">
              <button class="approve" onclick="handleMentorAction(${m.id}, 'approve')">Approve</button>
              <button class="reject" onclick="handleMentorAction(${m.id}, 'reject')">Reject</button>
            </div>
          </div>
        </article>
      `).join('');
    } catch (e) { console.error(e); toast('Error loading pending mentors'); }
  }

  async function handleMentorAction(id, action) {
    if (!confirm(`Are you sure you want to ${action} this mentor?`)) return;
    try {
      const res = await fetch(`http://localhost:8080/api/admin/mentors/${id}/${action}`, { method: 'POST' });
      if (res.ok) { toast(`✅ Mentor ${action}d!`); renderMentors(); }
      else toast(`❌ Failed to ${action} mentor`);
    } catch(e) { console.error(e); toast('Network error'); }
  }

  // ── ADMISSION UPDATES ──
  async function loadAdmUpdates() {
    try {
      const res = await fetch('http://localhost:8080/api/admission-updates');
      const data = await res.json();
      document.getElementById('admUpdateCount').textContent = data.length;
      const list = document.getElementById('admUpdateList');
      if(!data.length) { list.innerHTML = '<div style="padding:32px 20px; text-align:center; background:rgba(0,0,0,0.02); border-radius:12px; border:1px dashed var(--border);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.7;"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><line x1="9" y1="3" x2="9" y2="21"/></svg><p style="color:var(--ink-soft); font-size:14px; margin:0;">No updates published.</p></div>'; return; }
      list.innerHTML = data.map(a => `
        <div class="slot-item" style="padding:16px; border:1px solid var(--border); border-radius:12px; margin-bottom:12px; background:rgba(255,255,255,0.02); display:flex; gap:16px; align-items:center;">
          <div style="flex:1;">
            <div style="font-family:'Fraunces',serif; font-size:16px; color:#fff;">${a.institutionName}</div>
            <div style="font-size:13px; color:var(--saffron); font-weight:600;">${a.category} &bull; ${a.status}</div>
          </div>
          <button class="del-slot" onclick="deleteAdmUpdate(${a.id})">Delete</button>
        </div>
      `).join('');
    } catch (e) { console.error(e); toast('Failed to load admission updates'); }
  }

  async function deleteAdmUpdate(id) {
    if(!confirm("Are you sure you want to delete this update?")) return;
    try {
      const res = await fetch('http://localhost:8080/api/admission-updates/' + id, { method: 'DELETE' });
      if (res.ok) { toast('✅ Update deleted'); loadAdmUpdates(); }
      else toast('❌ Failed to delete update');
    } catch(e) { toast('Network error'); }
  }

  // ── TOPPERS ──
  async function loadToppersAdmin() {
    try {
      const res = await fetch('http://localhost:8080/api/toppers');
      const data = await res.json();
      const list = document.getElementById('toppersList');
      if(!data.length) { list.innerHTML = '<div style="padding:32px 20px; text-align:center; background:rgba(0,0,0,0.02); border-radius:12px; border:1px dashed var(--border);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.7;"><circle cx="12" cy="8" r="7"/><polyline points="8.21 13.89 7 23 12 20 17 23 15.79 13.88"/></svg><p style="color:var(--ink-soft); font-size:14px; margin:0;">No toppers published.</p></div>'; return; }
      list.innerHTML = data.map(t => `
        <div class="slot-item" style="padding:16px; border:1px solid var(--border); border-radius:12px; margin-bottom:12px; background:rgba(255,255,255,0.02); display:flex; gap:16px; align-items:center;">
          <img src="http://localhost:8080/uploads/${t.photoName}" style="width:60px; height:60px; border-radius:8px; object-fit:cover;" />
          <div style="flex:1;">
            <div style="font-family:'Fraunces',serif; font-size:16px; color:#fff;">${t.studentName} <span style="font-size:14px;color:var(--muted)">(${t.percentage})</span></div>
            <div style="font-size:13px; color:var(--saffron); font-weight:600;">${t.category}</div>
            <div style="font-size:12px; color:var(--muted);">${t.location}</div>
          </div>
          <button class="del-slot" onclick="deleteTopper(${t.id})">Delete</button>
        </div>
      `).join('');
    } catch (e) { console.error(e); toast('Failed to load toppers'); }
  }

  async function submitTopper(e) {
    e.preventDefault();
    const formData = new FormData();
    formData.append('studentName', document.getElementById('topperName').value);
    formData.append('category', document.getElementById('topperCategory').value);
    formData.append('location', document.getElementById('topperLocation').value);
    formData.append('percentage', document.getElementById('topperPercentage').value);
    formData.append('photo', document.getElementById('topperPhoto').files[0]);

    try {
      const res = await fetch('http://localhost:8080/api/toppers', { method: 'POST', body: formData });
      if (res.ok) {
        toast('✅ Topper added successfully!');
        document.getElementById('topperForm').reset();
        loadToppersAdmin();
      } else toast('❌ Error adding topper');
    } catch (err) { toast('Network error while adding topper'); }
  }

  async function deleteTopper(id) {
    if(!confirm("Are you sure you want to delete this topper?")) return;
    try {
      const res = await fetch('http://localhost:8080/api/toppers/' + id, { method: 'DELETE' });
      if (res.ok) { toast('✅ Topper deleted'); loadToppersAdmin(); }
      else toast('❌ Failed to delete topper');
    } catch(err) { toast('Network error'); }
  }
  // ─── QUOTES MANAGEMENT ────────────────────────────────────────────────
  async function loadQuotesAdmin() {
    const list = document.getElementById('quotesAdminList');
    try {
      const res = await fetch('http://localhost:8080/api/quotes');
      const data = await res.json();
      if (!data || data.length === 0) {
        list.innerHTML = '<div style="padding:32px 20px; text-align:center; background:rgba(0,0,0,0.02); border-radius:12px; border:1px dashed var(--border);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.7;"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg><p style="color:var(--ink-soft); font-size:14px; margin:0;">No quotes published yet.</p></div>';
        return;
      }
      list.innerHTML = data.map(q => `
        <div class="slot-item" style="flex-direction:column; align-items:flex-start; position:relative;">
          <div style="font-size:13px; font-weight:700; color:var(--text); margin-bottom:4px;">${q.author}</div>
          <div style="font-size:12px; color:var(--muted); font-style:italic;">"${q.text}"</div>
          <button class="del-slot" onclick="deleteQuote('${q.id}')" style="position:absolute; top:12px; right:12px;">✕</button>
        </div>
      `).join('');
    } catch(err) {
      list.innerHTML = '<div style="padding:32px 20px; text-align:center; background:rgba(239,68,68,0.05); border-radius:12px; border:1px dashed rgba(239,68,68,0.3);"><svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:12px; opacity:0.8;"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg><p style="color:#ef4444; font-size:14px; margin:0;">Error loading quotes.</p></div>';
    }
  }

  async function submitQuote(e) {
    e.preventDefault();
    const payload = {
      author: document.getElementById('quoteAuthor').value,
      text: document.getElementById('quoteText').value
    };
    try {
      const res = await fetch('http://localhost:8080/api/quotes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        toast('✅ Quote added successfully!');
        document.getElementById('quoteForm').reset();
        loadQuotesAdmin();
      } else toast('❌ Error adding quote');
    } catch(err) { toast('Network error while adding quote'); }
  }

  async function deleteQuote(id) {
    if(!confirm("Are you sure you want to delete this quote?")) return;
    try {
      const res = await fetch('http://localhost:8080/api/quotes/' + id, { method: 'DELETE' });
      if (res.ok) { toast('✅ Quote deleted'); loadQuotesAdmin(); }
      else toast('❌ Failed to delete quote');
    } catch(err) { toast('Network error'); }
  }

  // ── INIT ──
  updateSlotCount();
  updateBookingCount();
  updateStoryCount();
  renderSlotsList();
  renderMentors();
  loadAdmUpdates();
  loadToppersAdmin();
  loadQuotesAdmin();
