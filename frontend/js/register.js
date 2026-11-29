/* Registration page */
renderNav('register');

let role = 'STUDENT';
const msg = $('#msg');

function setRole(newRole) {
    role = newRole;
    $('#btnStudent').classList.toggle('active', role === 'STUDENT');
    $('#btnCompany').classList.toggle('active', role === 'COMPANY');
    $('#studentFields').classList.toggle('hidden', role !== 'STUDENT');
    $('#companyFields').classList.toggle('hidden', role !== 'COMPANY');
    hideAlert(msg);
}

$('#btnStudent').addEventListener('click', () => setRole('STUDENT'));
$('#btnCompany').addEventListener('click', () => setRole('COMPANY'));
if (new URLSearchParams(location.search).get('role') === 'COMPANY') setRole('COMPANY');

$('#registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert(msg);

    const val = (id) => $('#' + id).value.trim();
    const password = $('#password').value;

    // ----- simple checks in the browser (the server checks again) -----
    if (!val('fullName') || !val('email') || !password) {
        return showAlert(msg, 'Please fill in name, email and password.');
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(val('email'))) {
        return showAlert(msg, 'Please enter a valid email address.');
    }
    if (password.length < 6) {
        return showAlert(msg, 'Password must be at least 6 characters long.');
    }
    if (password !== $('#confirm').value) {
        return showAlert(msg, 'Passwords do not match.');
    }
    if (role === 'STUDENT' && !val('college')) {
        return showAlert(msg, 'Please enter your college / university.');
    }
    if (role === 'COMPANY' && !val('companyName')) {
        return showAlert(msg, 'Please enter your company name.');
    }

    const body = {
        role,
        fullName: val('fullName'),
        email: val('email'),
        phone: val('phone'),
        password
    };
    if (role === 'STUDENT') {
        Object.assign(body, {
            college: val('college'), course: val('course'),
            yearOfStudy: val('yearOfStudy'), skills: val('skills')
        });
    } else {
        Object.assign(body, {
            companyName: val('companyName'), industry: val('industry'),
            location: val('location'), website: val('website')
        });
    }

    const btn = $('#submitBtn');
    btn.disabled = true;
    btn.textContent = 'Creating account...';
    try {
        await api('/api/auth/register', { method: 'POST', body });
        location.href = 'login.html?registered=1';
    } catch (err) {
        showAlert(msg, err.message);
        btn.disabled = false;
        btn.textContent = 'Create account';
    }
});
