// api.js
// A small helper around fetch() for talking to the Spring Boot backend.
// Every POST request needs the CSRF token that Spring Security gives us.

let csrfToken = null;

async function loadCsrfToken() {
    const response = await fetch('/api/auth/csrf');
    csrfToken = await response.json();
}

// GET or POST to the backend and return the JSON answer.
// Throws an Error with the server's message when something goes wrong.
async function api(url, method = 'GET', body = null) {
    if (method !== 'GET' && !csrfToken) {
        await loadCsrfToken();
    }

    const options = {
        method: method,
        headers: { 'Accept': 'application/json' },
        cache: 'no-store'
    };
    if (method !== 'GET') {
        options.headers[csrfToken.headerName] = csrfToken.token;
    }
    if (body) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);

    if (response.status === 401) {
        // The session ran out, go back to the title screen
        location.href = '/';
        throw new Error('Please log in again.');
    }

    if (!response.ok) {
        let message = 'Something went wrong (' + response.status + ')';
        try {
            const data = await response.json();
            if (data.message) message = data.message;
        } catch (e) {
            // the answer had no JSON body, keep the default message
        }
        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }
    return response.json();
}
