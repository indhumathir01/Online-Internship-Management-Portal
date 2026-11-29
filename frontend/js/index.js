/* Home page: show the latest internships */
renderNav('home');

// On the home page a click on a card opens the full detail on the Internships page
function openInternship(id) {
    location.href = 'internships.html?id=' + id;
}

(async function loadLatest() {
    const box = $('#latest');
    try {
        const list = await api('/api/internships');
        box.innerHTML = list.length
            ? list.slice(0, 6).map(internshipCard).join('')
            : '<div class="empty">No internships are open right now. Please check back soon.</div>';
    } catch (e) {
        box.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
    }
})();
