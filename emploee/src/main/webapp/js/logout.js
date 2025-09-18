document.addEventListener('DOMContentLoaded', function() {
    const logoutButton = document.getElementById('logoutButton');

    logoutButton.addEventListener('click', function() {
        fetch('http://localhost:8080/api/logout', {
            method: 'POST',
            credentials: 'include' // Include credentials if using session-based auth
        })
        .then(response => {
            if (!response.ok) {
                throw new Error('Logout failed');
            }
            return response.text();
        })
        .then(data => {
            alert(data);
            // Redirect to login page after successful logout
            window.location.href = 'login.html';
        })
        .catch(error => {
            console.error('Error:', error);
            alert('There was an error logging out.');
        });
    });
});
