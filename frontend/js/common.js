/* =====================================================================
   common.js - helpers shared by every page
   (API calls, login storage, navbar, toast messages, modals, tabs)
   ===================================================================== */

// The Java backend runs on port 8080. If you open the pages from another
// server (e.g. VS Code Live Server on port 5500) the API calls are sent here.
const BACKEND_URL = 'http://localhost:8080';
const API_BASE = location.port === '8080' ? '' : BACKEND_URL;

/* ---------- Login information (kept in the browser's localStorage) ---------- */
const Auth = {
    token() { return localStorage.getItem('ip_token'); },
    user() {
        try { return JSON.parse(localStorage.getItem('ip_user')); } catch (e) { return null; }
    },
    save(token, user) {
        localStorage.setItem('ip_token', token);
        localStorage.setItem('ip_user', JSON.stringify(user));
    },
    clear() {
        localStorage.removeItem('ip_token');
        localStorage.removeItem('ip_user');
    },
    dashboardUrl(role) {
        if (role === 'ADMIN') return 'admin-dashboard.html';
        if (role === 'COMPANY') return 'company-dashboard.html';
        return 'student-dashboard.html';
    },
    /** Call at the top of a dashboard page. Redirects if the wrong person is logged in. */
    require(role) {
        const user = this.user();
        if (!user || !this.token()) {
            location.href = 'login.html';
            return null;
        }
        if (role && user.role !== role) {
            location.href = this.dashboardUrl(user.role);
            return null;
        }
        return user;
    }
};

/* ---------- Talking to the Java backend ---------- */
async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json' };
    if (Auth.token()) headers['Authorization'] = 'Bearer ' + Auth.token();

    let res;
    try {
        res = await fetch(API_BASE + path, {
            method: options.method || 'GET',
            headers,
            body: options.body ? JSON.stringify(options.body) : undefined
        });
    } catch (e) {
        throw new Error('Cannot reach the server. Is the Java backend running at ' + BACKEND_URL + ' ?');
    }

    let data = null;
    try { data = await res.json(); } catch (e) { /* empty body */ }

    if (!res.ok) {
        if (res.status === 401 && Auth.token()) {   // session expired
            Auth.clear();
            location.href = 'login.html?expired=1';
        }
        throw new Error((data && data.error) || 'Request failed (' + res.status + ')');
    }
    return data;
}

/* ---------- Small utilities ---------- */
const $ = (selector) => document.querySelector(selector);

/** Escapes text so user input can never inject HTML (prevents XSS). */
function esc(value) {
    if (value === null || value === undefined) return '';
    return String(value)
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

function fmtDate(value) {
    if (!value) return '-';
    const d = new Date(String(value).substring(0, 10) + 'T00:00:00');
    return isNaN(d) ? value : d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function money(amount) {
    const n = Number(amount) || 0;
    return n === 0 ? 'Unpaid' : '₹' + n.toLocaleString('en-IN') + ' / month';
}

function initials(name) {
    return (name || '?').split(/\s+/).filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join('');
}

function badge(status) {
    const s = String(status || '');
    return `<span class="badge badge-${esc(s.toLowerCase())}">${esc(s.charAt(0) + s.slice(1).toLowerCase())}</span>`;
}

function toast(message, type = 'success') {
    let box = document.getElementById('toast-box');
    if (!box) {
        box = document.createElement('div');
        box.id = 'toast-box';
        document.body.appendChild(box);
    }
    const t = document.createElement('div');
    t.className = 'toast ' + type;
    t.textContent = message;
    box.appendChild(t);
    setTimeout(() => t.remove(), 3500);
}

/** Shows an error/success message inside an element (used by forms). */
function showAlert(el, message, type = 'error') {
    el.className = 'alert alert-' + type;
    el.textContent = message;
    el.classList.remove('hidden');
}
function hideAlert(el) { el.classList.add('hidden'); }

/* ---------- Modal windows ---------- */
function openModal(id) { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') document.querySelectorAll('.modal-backdrop.open').forEach(m => m.classList.remove('open'));
});
document.addEventListener('click', (e) => {
    if (e.target.classList && e.target.classList.contains('modal-backdrop')) e.target.classList.remove('open');
});

/* ---------- Tabs ---------- */
function initTabs(onChange) {
    document.querySelectorAll('.tab[data-tab]').forEach(btn => {
        btn.addEventListener('click', () => showTab(btn.dataset.tab, onChange));
    });
}
function showTab(name, onChange) {
    document.querySelectorAll('.tab[data-tab]').forEach(b => b.classList.toggle('active', b.dataset.tab === name));
    document.querySelectorAll('.tab-panel').forEach(p => p.classList.toggle('active', p.id === 'tab-' + name));
    if (onChange) onChange(name);
}

/* ---------- Navbar & footer ---------- */
function renderNav(active) {
    const user = Auth.user();
    const link = (href, label, key) => `<a href="${href}" class="${active === key ? 'active' : ''}">${label}</a>`;

    let right;
    if (user && Auth.token()) {
        right = link(Auth.dashboardUrl(user.role), 'Dashboard', 'dashboard')
            + `<span class="nav-user">Hi, ${esc((user.fullName || '').split(' ')[0])}</span>`
            + `<button class="btn btn-outline btn-sm" onclick="logout()">Logout</button>`;
    } else {
        right = link('login.html', 'Login', 'login')
            + `<a class="btn btn-primary btn-sm" href="register.html">Register</a>`;
    }

    document.getElementById('navbar').innerHTML = `
        <header class="navbar"><div class="container nav-inner">
            <a class="brand" href="index.html"><img src="../assets/images/logo.svg" alt="">InternPortal</a>
            <nav class="nav-links">
                ${link('index.html', 'Home', 'home')}
                ${link('internships.html', 'Internships', 'internships')}
                ${right}
            </nav>
        </div></header>`;

    const footer = document.getElementById('footer');
    if (footer) {
        footer.innerHTML = `<div class="footer"><div class="container center">
            Online Internship Management Portal &middot; College Mini Project &middot; HTML, CSS, JavaScript, Java &amp; MySQL
        </div></div>`;
    }
}

async function logout() {
    try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* ignore */ }
    Auth.clear();
    location.href = 'index.html';
}

/* ---------- Internship card (used on the home page and the browse page) ---------- */
function internshipCard(i) {
    const skills = (i.skillsRequired || '').split(',').map(s => s.trim()).filter(Boolean).slice(0, 4)
        .map(s => `<span class="tag">${esc(s)}</span>`).join('');
    return `
        <article class="card internship-card" onclick="openInternship(${Number(i.id)})">
            <div class="card-top">
                <div class="company-avatar">${esc(initials(i.companyName))}</div>
                <div><h3>${esc(i.title)}</h3><div class="muted small">${esc(i.companyName)}</div></div>
            </div>
            <ul class="meta">
                <li>📍 ${esc(i.location)} &middot; ${esc(i.workMode)}</li>
                <li>⏱ ${esc(i.durationMonths)} month(s) &middot; 💰 ${esc(money(i.stipend))}</li>
                <li>📅 Apply by ${esc(fmtDate(i.deadline))}</li>
            </ul>
            <div class="tags">${skills}</div>
        </article>`;
}
