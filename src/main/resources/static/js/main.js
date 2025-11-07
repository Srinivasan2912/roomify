document.addEventListener('DOMContentLoaded', () => {
    // This is a simple way to check auth.
    // Spring Security's session cookie (JSESSIONID) handles this automatically.
    // We just need to update the UI.

    // We can't securely check role from JS, but we can infer login status
    // by trying to fetch protected data. A simpler way is to just assume
    // if we are on a protected page, we are logged in.

    // For this demo, we'll just check if a logout button exists.
    const logoutButton = document.getElementById('logout-link');
    const authLinks = document.getElementById('auth-links'); // For non-logged-in users
    const userLinks = document.getElementById('user-links'); // For logged-in users

    // This is a proxy for being logged in.
    // If we are on a page with userLinks, we are logged in.
    if (userLinks) {
        if (authLinks) authLinks.style.display = 'none';
        userLinks.style.display = 'flex';
    } else {
        if (authLinks) authLinks.style.display = 'flex';
        if (userLinks) userLinks.style.display = 'none';
    }

    if (logoutButton) {
        logoutButton.addEventListener('click', async (e) => {
            e.preventDefault();

            // Spring Security logout
            await fetch('/logout', {
                method: 'POST',
            });

            // Redirect to home
            window.location.href = '/index.html';
        });
    }

});

// Helper to show a generic message
function showMessage(message, type = 'success') {
    const container = document.body;
    const msgBox = document.createElement('div');
    msgBox.className = `message-box ${type}`;
    msgBox.textContent = message;

    container.appendChild(msgBox);

    // Basic styling for the message box
    const style = document.createElement('style');
    style.innerHTML = `
        .message-box {
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 15px 25px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            font-size: 1rem;
            font-weight: 600;
            z-index: 3000;
            opacity: 0;
            transform: translateX(20px);
            transition: opacity 0.3s ease, transform 0.3s ease;
        }
        .message-box.success {
            background-color: #28a745;
            color: white;
        }
        .message-box.error {
            background-color: #dc3545;
            color: white;
        }
        .message-box.show {
            opacity: 1;
            transform: translateX(0);
        }
    `;
    document.head.appendChild(style);

    // Show and hide
    setTimeout(() => {
        msgBox.classList.add('show');
    }, 10);

    setTimeout(() => {
        msgBox.classList.remove('show');
        setTimeout(() => {
            msgBox.remove();
            style.remove();
        }, 300);
    }, 3000);
}