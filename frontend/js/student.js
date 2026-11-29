/* Student dashboard */
const me = Auth.require('STUDENT');
if (me) {
    renderNav('dashboard');
    $('#welcome').textContent = 'Welcome, ' + me.fullName.split(' ')[0] + ' 👋';
    initTabs();
    loadApplications();
    loadProfile();
}

let applications = [];

async function loadApplications() {
    const rows = $('#appRows');
    try {
        applications = await api('/api/applications/my');
    } catch (e) {
        rows.innerHTML = `<tr><td colspan="6" class="center muted">${esc(e.message)}</td></tr>`;
        return;
    }

    // statistics boxes
    const count = (s) => applications.filter(a => a.status === s).length;
    $('#stats').innerHTML = [
        ['Total applications', applications.length],
        ['Under review', count('APPLIED')],
        ['Shortlisted', count('SHORTLISTED')],
        ['Accepted', count('ACCEPTED')],
        ['Rejected', count('REJECTED')]
    ].map(([label, n]) => `<div class="stat"><div class="num">${n}</div><div class="label">${label}</div></div>`).join('');

    if (!applications.length) {
        rows.innerHTML = `<tr><td colspan="6" class="center muted" style="padding:30px">
            You have not applied for any internship yet. <a href="internships.html">Browse internships</a></td></tr>`;
        return;
    }
    rows.innerHTML = applications.map((a, idx) => {
        const canWithdraw = a.status === 'APPLIED' || a.status === 'SHORTLISTED';
        return `<tr>
            <td><strong>${esc(a.title)}</strong></td>
            <td>${esc(a.companyName)}</td>
            <td>${esc(a.location)} <span class="muted small">(${esc(a.workMode)})</span></td>
            <td>${esc(fmtDate(a.appliedAt))}</td>
            <td>${badge(a.status)}</td>
            <td><div class="actions">
                <button class="btn btn-light btn-sm" onclick="viewLetter(${idx})">View</button>
                ${canWithdraw ? `<button class="btn btn-danger btn-sm" onclick="withdraw(${Number(a.id)})">Withdraw</button>` : ''}
            </div></td>
        </tr>`;
    }).join('');
}

function viewLetter(idx) {
    const a = applications[idx];
    $('#letterTitle').textContent = a.title;
    $('#letterSub').textContent = a.companyName + ' · Applied on ' + fmtDate(a.appliedAt);
    $('#letterText').textContent = a.coverLetter || '(No cover letter was written)';
    openModal('letterModal');
}

async function withdraw(id) {
    if (!confirm('Withdraw this application?')) return;
    try {
        const res = await api('/api/applications/' + id, { method: 'DELETE' });
        toast(res.message);
        loadApplications();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* ---------- profile ---------- */
async function loadProfile() {
    try {
        const p = await api('/api/profile');
        for (const key of ['fullName', 'phone', 'email', 'college', 'course', 'yearOfStudy', 'skills', 'resumeLink', 'about']) {
            $('#' + key).value = p[key] == null ? '' : p[key];
        }
    } catch (e) {
        showAlert($('#profileMsg'), e.message);
    }
}

$('#profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const note = $('#profileMsg');
    hideAlert(note);
    const body = {};
    for (const key of ['fullName', 'phone', 'college', 'course', 'yearOfStudy', 'skills', 'resumeLink', 'about']) {
        body[key] = $('#' + key).value.trim();
    }
    if (!body.fullName || !body.college) {
        return showAlert(note, 'Name and college are required.');
    }
    try {
        const res = await api('/api/profile', { method: 'PUT', body });
        // keep the name in the navbar up to date
        Auth.save(Auth.token(), { ...Auth.user(), fullName: res.fullName });
        renderNav('dashboard');
        showAlert(note, res.message, 'success');
    } catch (err) {
        showAlert(note, err.message);
    }
});
