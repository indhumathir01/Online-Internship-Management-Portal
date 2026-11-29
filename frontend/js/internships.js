/* Browse internships page: search, view details, apply */
renderNav('internships');

const user = Auth.user();
let current = null; // internship shown in the detail window

async function loadInternships() {
    const q = new URLSearchParams();
    if ($('#search').value.trim()) q.set('search', $('#search').value.trim());
    if ($('#workMode').value) q.set('workMode', $('#workMode').value);
    if ($('#location').value.trim()) q.set('location', $('#location').value.trim());

    const box = $('#results');
    box.innerHTML = '<div class="loading">Loading internships...</div>';
    try {
        const list = await api('/api/internships?' + q.toString());
        $('#count').textContent = list.length + ' internship' + (list.length === 1 ? '' : 's') + ' found';
        box.innerHTML = list.length
            ? list.map(internshipCard).join('')
            : '<div class="empty" style="grid-column:1/-1">No internships match your search. Try different keywords.</div>';
    } catch (e) {
        $('#count').textContent = '';
        box.innerHTML = `<div class="empty" style="grid-column:1/-1">${esc(e.message)}</div>`;
    }
}

$('#filterForm').addEventListener('submit', (e) => { e.preventDefault(); loadInternships(); });
$('#resetBtn').addEventListener('click', () => {
    $('#filterForm').reset();
    loadInternships();
});

/** Opens the detail window for one internship (called from the card). */
async function openInternship(id) {
    try {
        current = await api('/api/internships/' + id);
    } catch (e) {
        return toast(e.message, 'error');
    }
    const i = current;
    const closed = i.status !== 'OPEN' || new Date(i.deadline + 'T23:59:59') < new Date();
    const skills = (i.skillsRequired || '').split(',').map(s => s.trim()).filter(Boolean)
        .map(s => `<span class="tag">${esc(s)}</span>`).join(' ');

    let applyBlock;
    if (closed) {
        applyBlock = '<div class="alert alert-error">Applications for this internship are closed.</div>';
    } else if (!user || !Auth.token()) {
        const next = encodeURIComponent('internships.html?id=' + i.id);
        applyBlock = `<a class="btn btn-primary" href="login.html?next=${next}">Log in to apply</a>`;
    } else if (user.role !== 'STUDENT') {
        applyBlock = '<div class="alert alert-info">Only student accounts can apply for internships.</div>';
    } else {
        applyBlock = `
            <h3 style="margin-bottom:8px">Apply now</h3>
            <div id="applyMsg" class="hidden"></div>
            <div class="form-group">
                <label for="coverLetter">Cover letter</label>
                <textarea id="coverLetter" maxlength="3000" placeholder="Tell the company why you are a good fit..."></textarea>
            </div>
            <button class="btn btn-primary" id="applyBtn" onclick="submitApplication()">Submit application</button>`;
    }

    $('#detailBody').innerHTML = `
        <div class="card-top" style="margin-bottom:10px">
            <div class="company-avatar">${esc(initials(i.companyName))}</div>
            <div><h2>${esc(i.title)}</h2><div class="muted">${esc(i.companyName)}</div></div>
        </div>
        <dl class="detail-grid">
            <div><dt>Location</dt><dd>${esc(i.location)} (${esc(i.workMode)})</dd></div>
            <div><dt>Duration</dt><dd>${esc(i.durationMonths)} month(s)</dd></div>
            <div><dt>Stipend</dt><dd>${esc(money(i.stipend))}</dd></div>
            <div><dt>Openings</dt><dd>${esc(i.openings)}</dd></div>
            <div><dt>Apply by</dt><dd>${esc(fmtDate(i.deadline))}</dd></div>
            <div><dt>Applicants so far</dt><dd>${esc(i.applicants)}</dd></div>
        </dl>
        <h3 style="margin-bottom:6px">About the internship</h3>
        <p class="pre muted" style="margin-bottom:14px">${esc(i.description)}</p>
        ${skills ? `<h3 style="margin-bottom:6px">Skills required</h3><div class="tags" style="margin-bottom:18px">${skills}</div>` : ''}
        <hr style="border:none;border-top:1px solid var(--border);margin:16px 0">
        ${applyBlock}`;
    openModal('detailModal');
}

async function submitApplication() {
    const btn = $('#applyBtn');
    const note = $('#applyMsg');
    hideAlert(note);
    btn.disabled = true;
    btn.textContent = 'Submitting...';
    try {
        await api('/api/applications', {
            method: 'POST',
            body: { internshipId: current.id, coverLetter: $('#coverLetter').value }
        });
        closeModal('detailModal');
        toast('Application submitted! Track it in your dashboard.');
    } catch (e) {
        showAlert(note, e.message);
        btn.disabled = false;
        btn.textContent = 'Submit application';
    }
}

// Start: load list; open a specific internship if the URL has ?id=...
loadInternships();
const wantedId = new URLSearchParams(location.search).get('id');
if (wantedId && /^\d+$/.test(wantedId)) openInternship(wantedId);
