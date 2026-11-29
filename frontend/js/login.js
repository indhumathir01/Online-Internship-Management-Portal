/* Login page */
renderNav('login');

const params = new URLSearchParams(location.search);
const msg = $('#msg');

// Already logged in? Go straight to the dashboard.
if (Auth.user() && Auth.token()) {
    location.href = Auth.dashboardUrl(Auth.user().role);
}
if (params.get('expired')) {
    showAlert(msg, 'Your session expired. Please log in again.', 'info');
}
if (params.get('registered')) {
    showAlert(msg, 'Registration successful! Please log in.', 'success');
}

// Demo account buttons
document.querySelectorAll('.demo-box button').forEach(btn => {
    btn.addEventListener('click', () => {
        $('#email').value = btn.dataset.email;
        $('#password').value = btn.dataset.pass;
    });
});

/** Only allow redirects to our own pages, e.g. "internships.html?id=3". */
function safeNext() {
    const next = params.get('next');
    return next && /^[a-z-]+\.html(\?[\w=&-]*)?$/.test(next) ? next : null;
}

$('#loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert(msg);

    const email = $('#email').value.trim();
    const password = $('#password').value;
    if (!email || !password) {
        showAlert(msg, 'Please enter your email and password.');
        return;
    }

    const btn = $('#submitBtn');
    btn.disabled = true;
    btn.textContent = 'Logging in...';
    try {
        Auth.clear();
        const data = await api('/api/auth/login', { method: 'POST', body: { email, password } });
        Auth.save(data.token, data.user);
        location.href = safeNext() || Auth.dashboardUrl(data.user.role);
    } catch (err) {
        showAlert(msg, err.message);
        btn.disabled = false;
        btn.textContent = 'Log in';
    }
});
