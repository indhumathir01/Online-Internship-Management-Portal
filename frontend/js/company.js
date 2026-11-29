/* Company dashboard */
const me = Auth.require('COMPANY');
let internships = [];
let applicants = [];

if (me) {
    renderNav('dashboard');
    $('#welcome').textContent = 'Welcome, ' + me.fullName.split(' ')[0] + ' 👋';
    initTabs();
    loadInternships();
    loadProfile();
}

/* =============== INTERNSHIPS =============== */
async function loadInternships() {
    const rows = $('#internshipRows');
    try {
        internships = await api('/api/company/internships');
    } catch (e) {
        rows.innerHTML = `<tr><td colspan="6" class="center muted">${esc(e.message)}</td></tr>`;
        return;
    }

    const totalApplicants = internships.reduce((sum, i) => sum + Number(i.applicants), 0);
    const open = internships.filter(i => i.status === 'OPEN').length;
    $('#stats').innerHTML = [
        ['Internships posted', internships.length],
        ['Currently open', open],
        ['Total applicants', totalApplicants]
    ].map(([label, n]) => `<div class="stat"><div class="num">${n}</div><div class="label">${label}</div></div>`).join('');

    // dropdown on the Applicants tab
    $('#internshipSelect').innerHTML = '<option value="">-- Select an internship --</option>' +
        internships.map(i => `<option value="${Number(i.id)}">${esc(i.title)} (${Number(i.applicants)})</option>`).join('');

    if (!internships.length) {
        rows.innerHTML = `<tr><td colspan="6" class="center muted" style="padding:30px">
            You have not posted any internship yet. Click <strong>Post new internship</strong> to start.</td></tr>`;
        return;
    }
    rows.innerHTML = internships.map(i => `<tr>
        <td><strong>${esc(i.title)}</strong><div class="muted small">${esc(i.durationMonths)} month(s) · ${esc(money(i.stipend))}</div></td>
        <td>${esc(i.location)} <span class="muted small">(${esc(i.workMode)})</span></td>
        <td>${esc(fmtDate(i.deadline))}</td>
        <td>${Number(i.applicants)}</td>
        <td>${badge(i.status)}</td>
        <td><div class="actions">
            <button class="btn btn-light btn-sm" onclick="viewApplicants(${Number(i.id)})">Applicants</button>
            <button class="btn btn-outline btn-sm" onclick="openForm(${Number(i.id)})">Edit</button>
            <button class="btn btn-danger btn-sm" onclick="removeInternship(${Number(i.id)})">Delete</button>
        </div></td>
    </tr>`).join('');
}

function openForm(id) {
    hideAlert($('#formMsg'));
    $('#internshipForm').reset();
    $('#f_id').value = '';
    $('#statusGroup').classList.add('hidden');
    $('#formTitle').textContent = 'Post new internship';

    // default deadline = 30 days from today
    const d = new Date();
    d.setDate(d.getDate() + 30);
    $('#f_deadline').value = d.toISOString().substring(0, 10);

    if (id) {
        const i = internships.find(x => Number(x.id) === id);
        $('#formTitle').textContent = 'Edit internship';
        $('#f_id').value = i.id;
        $('#f_title').value = i.title;
        $('#f_description').value = i.description;
        $('#f_location').value = i.location;
        $('#f_workMode').value = i.workMode;
        $('#f_durationMonths').value = i.durationMonths;
        $('#f_stipend').value = i.stipend;
        $('#f_openings').value = i.openings;
        $('#f_deadline').value = i.deadline;
        $('#f_skillsRequired').value = i.skillsRequired || '';
        $('#f_status').value = i.status;
        $('#statusGroup').classList.remove('hidden');
    }
    openModal('formModal');
}

$('#internshipForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const note = $('#formMsg');
    hideAlert(note);

    const id = $('#f_id').value;
    const body = {
        title: $('#f_title').value.trim(),
        description: $('#f_description').value.trim(),
        location: $('#f_location').value.trim(),
        workMode: $('#f_workMode').value,
        durationMonths: $('#f_durationMonths').value,
        stipend: $('#f_stipend').value || 0,
        openings: $('#f_openings').value || 1,
        deadline: $('#f_deadline').value,
        skillsRequired: $('#f_skillsRequired').value.trim()
    };
    if (id) body.status = $('#f_status').value;

    if (!body.title || !body.description || !body.location || !body.deadline) {
        return showAlert(note, 'Please fill in title, description, location and deadline.');
    }

    const btn = $('#saveBtn');
    btn.disabled = true;
    try {
        const res = await api(id ? '/api/internships/' + id : '/api/internships',
            { method: id ? 'PUT' : 'POST', body });
        closeModal('formModal');
        toast(res.message);
        loadInternships();
    } catch (err) {
        showAlert(note, err.message);
    } finally {
        btn.disabled = false;
    }
});

async function removeInternship(id) {
    if (!confirm('Delete this internship and all of its applications? This cannot be undone.')) return;
    try {
        const res = await api('/api/internships/' + id, { method: 'DELETE' });
        toast(res.message);
        loadInternships();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* =============== APPLICANTS =============== */
function viewApplicants(id) {
    $('#internshipSelect').value = id;
    showTab('applicants');
    loadApplicants();
}
$('#internshipSelect').addEventListener('change', loadApplicants);

async function loadApplicants() {
    const id = $('#internshipSelect').value;
    const rows = $('#applicantRows');
    if (!id) {
        rows.innerHTML = '<tr><td colspan="5" class="center muted" style="padding:30px">Select an internship to see its applicants.</td></tr>';
        return;
    }
    rows.innerHTML = '<tr><td colspan="5" class="loading">Loading...</td></tr>';
    try {
        applicants = await api('/api/internships/' + id + '/applications');
    } catch (e) {
        rows.innerHTML = `<tr><td colspan="5" class="center muted">${esc(e.message)}</td></tr>`;
        return;
    }
    if (!applicants.length) {
        rows.innerHTML = '<tr><td colspan="5" class="center muted" style="padding:30px">No applications received yet.</td></tr>';
        return;
    }
    rows.innerHTML = applicants.map((a, idx) => `<tr>
        <td><strong>${esc(a.fullName)}</strong><div class="muted small">${esc(a.email)}</div></td>
        <td>${esc(a.college || '-')}<div class="muted small">${esc(a.course || '')}</div></td>
        <td>${esc(fmtDate(a.appliedAt))}</td>
        <td>${badge(a.status)}</td>
        <td><button class="btn btn-primary btn-sm" onclick="reviewApplicant(${idx})">Review</button></td>
    </tr>`).join('');
}

function reviewApplicant(idx) {
    const a = applicants[idx];
    const resume = a.resumeLink && /^https?:\/\//i.test(a.resumeLink)
        ? `<a href="${esc(a.resumeLink)}" target="_blank" rel="noopener">Open resume</a>`
        : esc(a.resumeLink || 'Not provided');
    const skills = (a.skills || '').split(',').map(s => s.trim()).filter(Boolean)
        .map(s => `<span class="tag">${esc(s)}</span>`).join(' ') || '<span class="muted">Not provided</span>';

    $('#reviewBody').innerHTML = `
        <h2>${esc(a.fullName)}</h2>
        <p class="muted mb">Current status: ${badge(a.status)}</p>
        <dl class="detail-grid">
            <div><dt>Email</dt><dd>${esc(a.email)}</dd></div>
            <div><dt>Phone</dt><dd>${esc(a.phone || '-')}</dd></div>
            <div><dt>College</dt><dd>${esc(a.college || '-')}</dd></div>
            <div><dt>Course / Year</dt><dd>${esc(a.course || '-')}${a.yearOfStudy ? ' · Year ' + esc(a.yearOfStudy) : ''}</dd></div>
            <div><dt>Resume</dt><dd>${resume}</dd></div>
            <div><dt>Applied on</dt><dd>${esc(fmtDate(a.appliedAt))}</dd></div>
        </dl>
        <h3 style="margin-bottom:6px">Skills</h3>
        <div class="tags mb">${skills}</div>
        <h3 style="margin-bottom:6px">Cover letter</h3>
        <p class="pre muted">${esc(a.coverLetter || '(No cover letter)')}</p>
        <div class="modal-actions">
            <button class="btn btn-danger" onclick="setStatus(${Number(a.id)}, 'REJECTED')">Reject</button>
            <button class="btn btn-outline" onclick="setStatus(${Number(a.id)}, 'SHORTLISTED')">Shortlist</button>
            <button class="btn btn-success" onclick="setStatus(${Number(a.id)}, 'ACCEPTED')">Accept</button>
        </div>`;
    openModal('reviewModal');
}

async function setStatus(applicationId, status) {
    try {
        const res = await api('/api/applications/' + applicationId + '/status', { method: 'PUT', body: { status } });
        closeModal('reviewModal');
        toast(res.message);
        loadApplicants();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* =============== PROFILE =============== */
async function loadProfile() {
    try {
        const p = await api('/api/profile');
        for (const key of ['fullName', 'phone', 'email', 'companyName', 'industry', 'location', 'website', 'description']) {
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
    for (const key of ['fullName', 'phone', 'companyName', 'industry', 'location', 'website', 'description']) {
        body[key] = $('#' + key).value.trim();
    }
    if (!body.fullName || !body.companyName) {
        return showAlert(note, 'Contact person and company name are required.');
    }
    try {
        const res = await api('/api/profile', { method: 'PUT', body });
        Auth.save(Auth.token(), { ...Auth.user(), fullName: res.fullName });
        renderNav('dashboard');
        showAlert(note, res.message, 'success');
        loadInternships();
    } catch (err) {
        showAlert(note, err.message);
    }
});
