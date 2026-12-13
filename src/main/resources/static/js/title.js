// title.js
// The start screen. "Log in" sends the form to Spring Security's /login.
// "New gardener" creates an account first and then logs in.

const $ = id => document.getElementById(id);
let mode = 'login';

function setMode(newMode) {
    mode = newMode;
    document.querySelectorAll('.tab').forEach(tab =>
        tab.classList.toggle('active', tab.dataset.mode === mode));
    $('submit').textContent = mode === 'login' ? 'Enter the garden' : 'Start my garden';
    $('password').autocomplete = mode === 'login' ? 'current-password' : 'new-password';
    $('hint').textContent = mode === 'login'
        ? ''
        : 'Name: lowercase letters, numbers or _. Password: at least 12 characters.';
    showMessage('');
}

function showMessage(text, isError = false) {
    $('message').textContent = text;
    $('message').classList.toggle('error', isError);
}

async function logIn(username, password) {
    await loadCsrfToken();
    const form = new URLSearchParams();
    form.append('username', username);
    form.append('password', password);
    form.append(csrfToken.parameterName, csrfToken.token);

    const response = await fetch('/login', { method: 'POST', body: form });

    // Spring redirects to /garden.html when the login worked, or to /?error when it did not
    if (new URL(response.url).pathname === '/garden.html') {
        location.href = '/garden.html';
    } else {
        showMessage('Wrong name or password.', true);
    }
}

document.querySelectorAll('.tab').forEach(tab => {
    tab.onclick = () => setMode(tab.dataset.mode);
});

$('authForm').onsubmit = async event => {
    event.preventDefault();
    const username = $('username').value.trim();
    const password = $('password').value;
    $('submit').disabled = true;

    try {
        if (mode === 'register') {
            await api('/api/auth/register', 'POST', { username, password });
        }
        await logIn(username, password);
    } catch (e) {
        showMessage(e.message, true);
    } finally {
        $('submit').disabled = false;
    }
};

if (location.search.includes('logout')) {
    showMessage('See you soon!');
}
