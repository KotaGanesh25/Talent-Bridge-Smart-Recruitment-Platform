const user = requireRole('admin');
let companies = [];
let drives = [];
let students = [];
let activeDriveId = null;

if (user) {
  document.getElementById('whoName').textContent = user.username;
  init();
}

async function init() {
  await Promise.all([loadAnalytics(), loadCompanies(), loadDrives(), loadStudents()]);
}

function switchTab(tab) {
  document.querySelectorAll('.tab-btn').forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
  ['overview', 'companies', 'drives', 'students'].forEach(t => {
    document.getElementById('tab-' + t).style.display = (t === tab) ? 'block' : 'none';
  });
}

function closeModal(id) { document.getElementById(id).classList.remove('show'); }
function openModal(id) { document.getElementById(id).classList.add('show'); }

/* ---------------- Analytics ---------------- */
async function loadAnalytics() {
  const data = await api.getAnalytics();
  const ov = data.overview;

  document.getElementById('statGrid').innerHTML = `
    <div class="stat-card"><div class="num">${ov.total_students}</div><div class="lbl">Students</div></div>
    <div class="stat-card"><div class="num">${ov.total_companies}</div><div class="lbl">Companies</div></div>
    <div class="stat-card"><div class="num">${ov.total_drives}</div><div class="lbl">Drives</div></div>
    <div class="stat-card"><div class="num">${ov.total_applications}</div><div class="lbl">Applications</div></div>
    <div class="stat-card"><div class="num">${ov.total_selected}</div><div class="lbl">Selected</div></div>
    <div class="stat-card"><div class="num">${ov.total_rejected}</div><div class="lbl">Rejected</div></div>
  `;

    document.getElementById('companyChart').innerHTML = data.company_wise.map(c => {
    const pct = c.applied > 0 ? (c.selected / c.applied) * 100 : 0;
    return `
    <div class="bar-row">
      <span>${escapeHtml(c.company_name)}</span>
      <div class="bar-track"><div class="bar-fill selected" style="width:${pct}%"></div></div>
      <span class="mono">${c.selected}/${c.applied}</span>
    </div>`;
  }).join('') || '<div class="empty-state">No data yet</div>';

  const maxStudents = Math.max(1, ...data.branch_wise.map(b => b.total_students));
  document.getElementById('branchChart').innerHTML = data.branch_wise.map(b => `
    <div class="bar-row">
      <span>${escapeHtml(b.branch)}</span>
      <div class="bar-track"><div class="bar-fill selected" style="width:${(b.selected / maxStudents) * 100}%"></div></div>
      <span class="mono">${b.selected}/${b.total_students}</span>
    </div>`).join('') || '<div class="empty-state">No data yet</div>';
}

/* ---------------- Companies ---------------- */
async function loadCompanies() {
  companies = await api.getCompanies();
  renderCompanies();
  populateDriveCompanyDropdown();
}

function renderCompanies() {
  const el = document.getElementById('companiesList');
  if (!companies.length) {
    el.innerHTML = `<div class="empty-state"><div class="icon">🏢</div>No companies added yet.</div>`;
    return;
  }
  el.innerHTML = companies.map(c => `
    <div class="card drive-card" style="flex-direction:column;align-items:stretch;">
      <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:10px;">
        <div>
          <h3>${escapeHtml(c.name)}</h3>
          <p style="font-size:13px;color:var(--slate);margin-top:4px;">${escapeHtml(c.description || '')}</p>
        </div>
        <span class="pkg-pill">₹${c.package_lpa} LPA</span>
      </div>
      <div class="meta">
        <span>🎓 Min CGPA: <b>${c.min_cgpa}</b></span>
        <span>⚠️ Max backlogs: <b>${c.max_backlogs}</b></span>
        <span>🏷️ Branches: <b>${escapeHtml(c.allowed_branches)}</b></span>
      </div>
      <div class="skill-tags">
        ${(c.required_skills || []).map(s => `<span class="skill-tag">${escapeHtml(s.skill_name)}</span>`).join('') || '<span class="skill-tag">No specific skills required</span>'}
      </div>
      <div style="margin-top:12px;">
        <button class="btn-ghost" onclick="viewEligible(${c.company_id}, '${escapeHtml(c.name).replace(/'/g, "\\'")}')">View eligible students</button>
      </div>
      <div id="eligible-${c.company_id}" style="margin-top:10px;"></div>
    </div>`).join('');
}

async function viewEligible(companyId, companyName) {
  const box = document.getElementById('eligible-' + companyId);
  box.innerHTML = '<div style="font-size:12px;color:var(--slate);">Loading…</div>';
  try {
    const list = await api.getEligibleStudents(companyId);
    if (!list.length) {
      box.innerHTML = '<div style="font-size:12px;color:var(--slate);">No students currently meet this company\'s eligibility criteria.</div>';
      return;
    }
    box.innerHTML = `<div class="section-title" style="margin-top:6px;">Eligible for ${escapeHtml(companyName)} (${list.length})</div>` +
      list.map(s => `
        <div style="display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid var(--line);font-size:13px;">
          <span>${escapeHtml(s.name)} <span style="color:var(--slate);">(${escapeHtml(s.branch)})</span></span>
          <span class="mono">CGPA ${s.cgpa}</span>
        </div>`).join('');
  } catch (err) {
    box.innerHTML = `<div style="font-size:12px;color:var(--danger);">${escapeHtml(err.message)}</div>`;
  }
}

function openCompanyModal() { openModal('companyOverlay'); }

document.getElementById('companyForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('companySaveBtn');
  btn.disabled = true; btn.textContent = 'Creating…';
  try {
    const skills = document.getElementById('cSkills').value
      .split(',').map(s => s.trim()).filter(Boolean);
    await api.createCompany({
      name: document.getElementById('cName').value,
      description: document.getElementById('cDesc').value,
      min_cgpa: Number(document.getElementById('cMinCgpa').value),
      max_backlogs: Number(document.getElementById('cMaxBacklogs').value),
      allowed_branches: document.getElementById('cBranches').value,
      package_lpa: Number(document.getElementById('cPackage').value),
      required_skills: skills
    });
    toast('Company created');
    closeModal('companyOverlay');
    document.getElementById('companyForm').reset();
    await loadCompanies();
  } catch (err) {
    toast(err.message, true);
  } finally {
    btn.disabled = false; btn.textContent = 'Create company';
  }
});

/* ---------------- Drives ---------------- */
async function loadDrives() {
  drives = await api.getDrives();
  renderDrivesAdmin();
}

function populateDriveCompanyDropdown() {
  const sel = document.getElementById('dCompany');
  sel.innerHTML = companies.map(c => `<option value="${c.company_id}">${escapeHtml(c.name)}</option>`).join('');
}

function renderDrivesAdmin() {
  const el = document.getElementById('drivesAdminList');
  if (!drives.length) {
    el.innerHTML = `<div class="empty-state"><div class="icon">🗂️</div>No drives created yet.</div>`;
    return;
  }
  el.innerHTML = drives.map(d => `
    <div class="card drive-card">
      <div class="info">
        <h3>${escapeHtml(d.role_title)} <span style="color:var(--slate);font-weight:400;font-size:14px;">@ ${escapeHtml(d.company_name)}</span></h3>
        <div class="meta">
          <span class="pkg-pill">₹${d.package_lpa} LPA</span>
          <span>📅 ${d.drive_date}</span>
          <span>📍 ${escapeHtml(d.location || '—')}</span>
        </div>
      </div>
      <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
        <select class="stage-select" onchange="changeDriveStatus(${d.drive_id}, this.value)">
          ${['Upcoming', 'Ongoing', 'Completed', 'Cancelled'].map(s => `<option value="${s}" ${s === d.status ? 'selected' : ''}>${s}</option>`).join('')}
        </select>
        <button class="btn-ghost" onclick="viewApplicants(${d.drive_id}, '${escapeHtml(d.role_title).replace(/'/g, "\\'")}', '${escapeHtml(d.company_name).replace(/'/g, "\\'")}')">View applicants</button>
      </div>
    </div>`).join('');
}

async function changeDriveStatus(driveId, status) {
  try {
    await api.updateDriveStatus(driveId, status);
    toast('Drive status updated');
    await loadDrives();
    await loadAnalytics();
  } catch (err) {
    toast(err.message, true);
  }
}

function openDriveModal() { openModal('driveOverlay'); }

document.getElementById('driveForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('driveSaveBtn');
  btn.disabled = true; btn.textContent = 'Creating…';
  try {
    await api.createDrive({
      company_id: Number(document.getElementById('dCompany').value),
      role_title: document.getElementById('dRole').value,
      drive_date: document.getElementById('dDate').value,
      registration_deadline: document.getElementById('dDeadline').value,
      location: document.getElementById('dLocation').value
    });
    toast('Drive created');
    closeModal('driveOverlay');
    document.getElementById('driveForm').reset();
    await loadDrives();
    await loadAnalytics();
  } catch (err) {
    toast(err.message, true);
  } finally {
    btn.disabled = false; btn.textContent = 'Create drive';
  }
});

async function viewApplicants(driveId, roleTitle, companyName) {
  activeDriveId = driveId;
  document.getElementById('applicantsPanel').style.display = 'block';
  document.getElementById('applicantsTitle').textContent = `Applicants — ${roleTitle} @ ${companyName}`;
  const body = document.getElementById('applicantsBody');
  body.innerHTML = '<tr><td colspan="6" style="color:var(--slate);">Loading…</td></tr>';

  const list = await api.getApplicationsByDrive(driveId);
  if (!list.length) {
    body.innerHTML = '<tr><td colspan="6" style="color:var(--slate);">No applications for this drive yet.</td></tr>';
    return;
  }
  body.innerHTML = list.map(a => `
    <tr>
      <td>${escapeHtml(a.student_name)}<br><span style="color:var(--slate);font-size:11px;">${escapeHtml(a.email)}</span></td>
      <td>${escapeHtml(a.branch)}</td>
      <td class="mono">${a.cgpa}</td>
      <td>
        <select class="stage-select" onchange="updateStage(${a.application_id}, this.value)">
          ${['Applied', 'Shortlisted', 'Interview', 'Selected', 'Rejected'].map(s => `<option value="${s}" ${s === a.stage ? 'selected' : ''}>${s}</option>`).join('')}
        </select>
      </td>
      <td><input type="text" class="mono" style="border:1px solid var(--line);border-radius:6px;padding:5px 8px;font-size:12px;width:120px;" placeholder="Remarks" value="${escapeHtml(a.remarks || '')}" onblur="updateRemarks(${a.application_id}, this.value, this)"></td>
      <td></td>
    </tr>`).join('');

  document.getElementById('applicantsPanel').scrollIntoView({ behavior: 'smooth', block: 'start' });
}

async function updateStage(applicationId, stage) {
  try {
    await api.updateApplicationStage(applicationId, stage, undefined);
    toast('Applicant moved to ' + stage);
    await loadAnalytics();
  } catch (err) {
    toast(err.message, true);
  }
}

async function updateRemarks(applicationId, remarks, inputEl) {
  const row = inputEl.closest('tr');
  const stage = row.querySelector('.stage-select').value;
  try {
    await api.updateApplicationStage(applicationId, stage, remarks);
    toast('Remarks saved');
  } catch (err) {
    toast(err.message, true);
  }
}

/* ---------------- Students ---------------- */
async function loadStudents() {
  students = await api.getStudents();
  renderStudents();
}

function renderStudents() {
  const body = document.getElementById('studentsBody');
  if (!students.length) {
    body.innerHTML = '<tr><td colspan="5" style="color:var(--slate);">No students registered yet.</td></tr>';
    return;
  }
  body.innerHTML = students.map(s => `
    <tr>
      <td>${escapeHtml(s.name)}<br><span style="color:var(--slate);font-size:11px;">${escapeHtml(s.email)}</span></td>
      <td>${escapeHtml(s.branch)}</td>
      <td class="mono">${s.cgpa}</td>
      <td class="mono">${s.backlogs}</td>
      <td>${(s.skills || []).map(sk => `<span class="skill-tag">${escapeHtml(sk.skill_name)}</span>`).join(' ') || '—'}</td>
    </tr>`).join('');
}
