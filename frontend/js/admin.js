/* Admin dashboard */
const me = Auth.require('ADMIN');
let users = [];

if (me) {
    renderNav('dashboard');
    initTabs();
    loadStats();
    loadUsers();
    loadInternships();
    $('#roleFilter').addEventListener('change', renderUsers);
    $('#userSearch').addEventListener('input', renderUsers);
}

async function loadStats() {
    try {
        const s = await api('/api/admin/stats');
        $('#stats').innerHTML = [
            ['Students', s.students], ['Companies', s.companies],
            ['Internships', s.internships], ['Open now', s.openInternships],
            ['Applications', s.applications], ['Accepted', s.accepted]
        ].map(([label, n]) => `<div class="stat"><div class="num">${Number(n)}</div><div class="label">${label}</div></div>`).join('');
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* =============== USERS =============== */
async function loadUsers() {
    try {
        users = await api('/api/admin/users');
        renderUsers();
    } catch (e) {
        $('#userRows').innerHTML = `<tr><td colspan="7" class="center muted">${esc(e.message)}</td></tr>`;
    }
}

function renderUsers() {
    const role = $('#roleFilter').value;
    const text = $('#userSearch').value.trim().toLowerCase();
    const list = users.filter(u =>
        (!role || u.role === role) &&
        (!text || (u.fullName + ' ' + u.email).toLowerCase().includes(text)));

    if (!list.length) {
        $('#userRows').innerHTML = '<tr><td colspan="7" class="center muted" style="padding:30px">No users found.</td></tr>';
        return;
    }
    $('#userRows').innerHTML = list.map(u => {
        const active = u.isActive === true || Number(u.isActive) === 1;
        const manageable = u.role !== 'ADMIN';
        return `<tr>
            <td><strong>${esc(u.fullName)}</strong></td>
            <td>${esc(u.email)}</td>
            <td>${badge(u.role)}</td>
            <td>${esc(u.organization || '-')}</td>
            <td>${esc(fmtDate(u.createdAt))}</td>
            <td>${active ? badge('Active') : badge('Inactive')}</td>
            <td>${manageable ? `<div class="actions">
                <button class="btn btn-light btn-sm" onclick="toggleUser(${Number(u.id)}, ${!active})">${active ? 'Deactivate' : 'Activate'}</button>
                <button class="btn btn-danger btn-sm" onclick="deleteUser(${Number(u.id)})">Delete</button>
            </div>` : '<span class="muted small">-</span>'}</td>
        </tr>`;
    }).join('');
}

async function toggleUser(id, makeActive) {
    try {
        const res = await api('/api/admin/users/' + id + '/status', { method: 'PUT', body: { active: makeActive } });
        toast(res.message);
        loadUsers();
    } catch (e) {
        toast(e.message, 'error');
    }
}

async function deleteUser(id) {
    const target = users.find(u => Number(u.id) === id);
    const name = target ? target.fullName : 'this user';
    if (!confirm('Delete user "' + name + '" and ALL of their data (internships, applications)? This cannot be undone.')) return;
    try {
        const res = await api('/api/admin/users/' + id, { method: 'DELETE' });
        toast(res.message);
        loadUsers();
        loadStats();
        loadInternships();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* =============== INTERNSHIPS =============== */
async function loadInternships() {
    const rows = $('#internshipRows');
    try {
        const list = await api('/api/admin/internships');
        if (!list.length) {
            rows.innerHTML = '<tr><td colspan="7" class="center muted" style="padding:30px">No internships posted yet.</td></tr>';
            return;
        }
        rows.innerHTML = list.map(i => `<tr>
            <td><strong>${esc(i.title)}</strong></td>
            <td>${esc(i.companyName)}</td>
            <td>${esc(i.location)} <span class="muted small">(${esc(i.workMode)})</span></td>
            <td>${esc(fmtDate(i.deadline))}</td>
            <td>${Number(i.applicants)}</td>
            <td>${badge(i.status)}</td>
            <td><button class="btn btn-danger btn-sm" onclick="deleteInternship(${Number(i.id)})">Delete</button></td>
        </tr>`).join('');
    } catch (e) {
        rows.innerHTML = `<tr><td colspan="7" class="center muted">${esc(e.message)}</td></tr>`;
    }
}

async function deleteInternship(id) {
    if (!confirm('Delete this internship and all its applications?')) return;
    try {
        const res = await api('/api/internships/' + id, { method: 'DELETE' });
        toast(res.message);
        loadInternships();
        loadStats();
    } catch (e) {
        toast(e.message, 'error');
    }
}
