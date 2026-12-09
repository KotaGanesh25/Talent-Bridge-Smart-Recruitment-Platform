let currentRole = 'student';

function setRole(role) {
  currentRole = role;
  document.getElementById('tabStudent').classList.toggle('active', role === 'student');
  document.getElementById('tabAdmin').classList.toggle('active', role === 'admin');
  document.getElementById('loginEmailField').style.display = role === 'student' ? 'block' : 'none';
  document.getElementById('loginUsernameField').style.display = role === 'admin' ? 'block' : 'none';
  document.getElementById('loginEmail').required = (role === 'student');
  document.getElementById('loginUsername').required = (role === 'admin');
  document.getElementById('registerSwitch').style.display = role === 'student' ? 'block' : 'none';
  document.getElementById('loginTitle').textContent = role === 'student' ? 'Welcome back' : 'Placement cell sign-in';
  document.getElementById('loginSub').textContent = role === 'student'
    ? 'Sign in to track your applications.'
    : 'Manage companies, drives and applicants.';
  showLogin();
  hideMsg();
}

function showRegister() {
  document.getElementById('loginView').style.display = 'none';
  document.getElementById('registerView').style.display = 'block';
  hideMsg();
}
function showLogin() {
  document.getElementById('loginView').style.display = 'block';
  document.getElementById('registerView').style.display = 'none';
  hideMsg();
}

function showMsg(text, type) {
  const el = document.getElementById('msg');
  el.textContent = text;
  el.className = 'msg show ' + type;
}
function hideMsg() {
  const el = document.getElementById('msg');
  el.className = 'msg';
}

document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('loginBtn');
  btn.disabled = true; btn.textContent = 'Signing in…';
  hideMsg();
  try {
    
    const payload = { role: currentRole, password: document.getElementById('loginPassword').value };
    if (currentRole === 'student') payload.email = document.getElementById('loginEmail').value;
    else payload.username = document.getElementById('loginUsername').value;

    const user = await api.login(payload);
    localStorage.setItem('sp_user', JSON.stringify(user));
    window.location.href = currentRole === 'student' ? 'student.html' : 'admin.html';
  } catch (err) {
    showMsg(err.message, 'error');
  } finally {
    btn.disabled = false; btn.textContent = 'Sign in';
  }
});

document.getElementById('registerForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('registerBtn');
  btn.disabled = true; btn.textContent = 'Creating…';
  hideMsg();
  try {
    const payload = {
      name: document.getElementById('regName').value,
      email: document.getElementById('regEmail').value,
      password: document.getElementById('regPassword').value,
      branch: document.getElementById('regBranch').value,
      passing_year: Number(document.getElementById('regYear').value),
      cgpa: Number(document.getElementById('regCgpa').value),
      backlogs: Number(document.getElementById('regBacklogs').value),
      phone: document.getElementById('regPhone').value
    };
    await api.register(payload);
    showMsg('Account created — you can sign in now.', 'success');
    setTimeout(showLogin, 900);
  } catch (err) {
    showMsg(err.message, 'error');
  } finally {
    btn.disabled = false; btn.textContent = 'Create account';
  }
});

// If already logged in, skip straight to dashboard
(function () {
  const u = currentUser();
  if (u) window.location.href = u.role === 'student' ? 'student.html' : 'admin.html';
})();
