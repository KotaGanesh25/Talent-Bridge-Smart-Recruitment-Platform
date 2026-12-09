const user = requireRole('student');
let studentFull = null;
let allDrives = [];
let myApplications = [];
let allSkills = [];

if (user) {
  document.getElementById('whoName').textContent = user.name;
  init();
}

async function init() {
  await loadStudent();
  await Promise.all([loadDrives(), loadApplications(), loadSkills()]);
}

function switchTab(tab) {
  document.querySelectorAll('.tab-btn').forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
  document.getElementById('tab-drives').style.display = tab === 'drives' ? 'block' : 'none';
  document.getElementById('tab-applications').style.display = tab === 'applications' ? 'block' : 'none';
  document.getElementById('tab-profile').style.display = tab === 'profile' ? 'block' : 'none';
}

async function loadStudent() {
  studentFull = await api.getStudent(user.student_id);
  renderProfile();
}

async function loadDrives() {
  allDrives = await api.getDrives();
  renderDrives();
}

async function loadApplications() {
  myApplications = await api.getApplicationsByStudent(user.student_id);
  renderApplications();
  renderDrives(); // refresh apply buttons based on applied state
}

async function loadSkills() {
  allSkills = await api.getSkills();
  renderSkillsChecklist();
}

function renderProfile() {
  const el = document.getElementById('profileInfo');
  el.innerHTML = `
    <div style="display:flex;flex-direction:column;gap:10px;font-size:14px;">
      <div><span style="color:var(--slate)">Name</span><br><b>${escapeHtml(studentFull.name)}</b></div>
      <div><span style="color:var(--slate)">Email</span><br>${escapeHtml(studentFull.email)}</div>
      <div><span style="color:var(--slate)">Branch</span><br>${escapeHtml(studentFull.branch)}</div>
      <div><span style="color:var(--slate)">CGPA</span><br><span class="mono">${studentFull.cgpa}</span></div>
      <div><span style="color:var(--slate)">Backlogs</span><br><span class="mono">${studentFull.backlogs}</span></div>
      <div><span style="color:var(--slate)">Passing year</span><br><span class="mono">${studentFull.passing_year}</span></div>
    </div>`;
}

function renderSkillsChecklist() {
  if (!studentFull) return;
  const mySkillIds = new Set((studentFull.skills || []).map(s => s.skill_id));
  const el = document.getElementById('skillsChecklist');
  el.innerHTML = allSkills.map(s => `
    <label style="display:flex;align-items:center;gap:8px;font-size:13px;padding:6px 0;">
      <input type="checkbox" value="${s.skill_id}" ${mySkillIds.has(s.skill_id) ? 'checked' : ''}>
      ${escapeHtml(s.skill_name)}
    </label>`).join('');
}

async function saveSkills() {
  const boxes = document.querySelectorAll('#skillsChecklist input[type=checkbox]:checked');
  const ids = Array.from(boxes).map(b => Number(b.value));
  const btn = document.getElementById('saveSkillsBtn');
  btn.disabled = true; btn.textContent = 'Saving…';
  try {
    await api.updateStudentSkills(user.student_id, ids, 'Intermediate');
    await loadStudent();
    toast('Skills updated');
  } catch (err) {
    toast(err.message, true);
  } finally {
    btn.disabled = false; btn.textContent = 'Save skills';
  }
}

function renderDrives() {
  const el = document.getElementById('drivesList');
  if (!allDrives.length) {
    el.innerHTML = `<div class="empty-state"><div class="icon">🗂️</div>No placement drives have been announced yet.</div>`;
    return;
  }
  const appliedDriveIds = new Set(myApplications.map(a => a.drive_id));

  el.innerHTML = allDrives.map(d => {
    const applied = appliedDriveIds.has(d.drive_id);
    const closed = d.status === 'Completed' || d.status === 'Cancelled';
    let btnLabel = 'Apply';
    let disabled = false;
    if (applied) { btnLabel = 'Applied'; disabled = true; }
    else if (closed) { btnLabel = d.status; disabled = true; }

    return `
    <div class="card drive-card">
      <div class="info">
        <h3>${escapeHtml(d.role_title)} <span style="color:var(--slate);font-weight:400;font-size:14px;">@ ${escapeHtml(d.company_name)}</span></h3>
        <div class="meta">
          <span class="pkg-pill">₹${d.package_lpa} LPA</span>
          <span class="status-pill status-${d.status}">${d.status}</span>
          <span>📅 ${d.drive_date}</span>
          <span>📍 ${escapeHtml(d.location || '—')}</span>
          <span>⏳ Apply by ${d.registration_deadline}</span>
        </div>
      </div>
      <button class="btn-apply" ${disabled ? 'disabled' : ''} onclick="applyToDrive(${d.drive_id}, this)">${btnLabel}</button>
    </div>`;
  }).join('');
}

async function applyToDrive(driveId, btn) {
  btn.disabled = true; btn.textContent = 'Applying…';
  try {
    await api.apply(user.student_id, driveId);
    toast('Application submitted');
    await loadApplications();
  } catch (err) {
    toast(err.message, true);
    btn.disabled = false; btn.textContent = 'Apply';
  }
}

function renderApplications() {
  const el = document.getElementById('appsList');
  if (!myApplications.length) {
    el.innerHTML = `<div class="empty-state"><div class="icon">📭</div>You haven't applied to any drives yet.</div>`;
    return;
  }
  el.innerHTML = myApplications.map(a => `
    <div class="card drive-card" style="flex-direction:column;align-items:stretch;">
      <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:10px;">
        <div>
          <h3>${escapeHtml(a.role_title)} <span style="color:var(--slate);font-weight:400;font-size:14px;">@ ${escapeHtml(a.company_name)}</span></h3>
          <div class="meta">
            <span class="pkg-pill">₹${a.package_lpa} LPA</span>
            <span>Applied on ${a.applied_on.split('.')[0]}</span>
          </div>
        </div>
        ${a.stage === 'Selected' ? '<span class="status-pill" style="background:var(--success-bg);color:var(--success);">🎉 Selected</span>' : ''}
        ${a.stage === 'Rejected' ? '<span class="status-pill" style="background:var(--danger-bg);color:var(--danger);">Not selected</span>' : ''}
      </div>
      <div class="stage-tracker">${stageTrackerHtml(a.stage)}</div>
      ${a.remarks ? `<div style="margin-top:10px;font-size:12px;color:var(--slate);">Note: ${escapeHtml(a.remarks)}</div>` : ''}
    </div>`).join('');
}
