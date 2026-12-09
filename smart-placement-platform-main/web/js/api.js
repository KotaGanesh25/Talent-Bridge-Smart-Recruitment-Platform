// ---------------------------------------------
// Minimal API client for the Placement Platform
// ---------------------------------------------
const API_BASE = '/api';

async function apiCall(method, path, body) {
  const opts = { method, headers: { 'Content-Type': 'application/json' } };
  if (body !== undefined) opts.body = JSON.stringify(body);
  const res = await fetch(API_BASE + path, opts);
  let data = null;
  try { data = await res.json(); } catch (e) { /* no body */ }
  if (!res.ok) {
    const msg = (data && data.error) ? data.error : ('Request failed (' + res.status + ')');
    throw new Error(msg);
  }
  return data;
}

const api = {
  register: (payload) => apiCall('POST', '/auth/register', payload),
  login: (payload) => apiCall('POST', '/auth/login', payload),

  getStudent: (id) => apiCall('GET', '/students?id=' + id),
  getStudents: () => apiCall('GET', '/students'),
  updateStudentSkills: (id, skillIds, proficiency) =>
    apiCall('PUT', '/students?id=' + id, { skillIds, proficiency }),

  getCompanies: () => apiCall('GET', '/companies'),
  getCompany: (id) => apiCall('GET', '/companies?id=' + id),
  createCompany: (payload) => apiCall('POST', '/companies', payload),
  getEligibleStudents: (companyId) => apiCall('GET', '/companies/eligible?companyId=' + companyId),

  getSkills: () => apiCall('GET', '/skills'),

  getDrives: () => apiCall('GET', '/drives'),
  createDrive: (payload) => apiCall('POST', '/drives', payload),
  updateDriveStatus: (id, status) => apiCall('PUT', '/drives/' + id + '/status', { status }),

  apply: (studentId, driveId) => apiCall('POST', '/applications', { student_id: studentId, drive_id: driveId }),
  getApplicationsByStudent: (studentId) => apiCall('GET', '/applications?studentId=' + studentId),
  getApplicationsByDrive: (driveId) => apiCall('GET', '/applications?driveId=' + driveId),
  updateApplicationStage: (id, stage, remarks) => apiCall('PUT', '/applications/' + id, { stage, remarks }),

  getAnalytics: () => apiCall('GET', '/analytics'),
};

// ---------- Shared helpers ----------
function currentUser() {
  const raw = localStorage.getItem('sp_user');
  return raw ? JSON.parse(raw) : null;
}

function requireRole(role) {
  const u = currentUser();
  if (!u || u.role !== role) {
    window.location.href = 'index.html';
    return null;
  }
  return u;
}

function logout() {
  localStorage.removeItem('sp_user');
  window.location.href = 'index.html';
}

function toast(message, isError) {
  let el = document.getElementById('toast');
  if (!el) {
    el = document.createElement('div');
    el.id = 'toast';
    el.className = 'toast';
    document.body.appendChild(el);
  }
  el.textContent = message;
  el.className = 'toast show' + (isError ? ' error' : '');
  clearTimeout(el._timer);
  el._timer = setTimeout(() => { el.className = 'toast'; }, 3000);
}

const STAGES = ['Applied', 'Shortlisted', 'Interview', 'Selected'];

function stageTrackerHtml(currentStage) {
  const isRejected = currentStage === 'Rejected';
  const currentIndex = STAGES.indexOf(currentStage);
  return STAGES.map((stage, i) => {
    let cls = '';
    if (isRejected && i === 0) cls = 'rejected';
    else if (i < currentIndex) cls = 'done';
    else if (i === currentIndex) cls = 'current';
    const icon = cls === 'done' ? '✓' : cls === 'rejected' ? '✕' : (i + 1);
    return `<div class="stage-node ${cls}">
              <div class="stage-line"></div>
              <div class="dot">${icon}</div>
              <div class="lbl">${stage}</div>
            </div>`;
  }).join('');
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
