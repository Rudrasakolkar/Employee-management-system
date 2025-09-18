document.addEventListener('DOMContentLoaded', function() {
  const form = document.querySelector('form');

  form.addEventListener('submit', function(event) {
    event.preventDefault(); // Prevent the default form submission

    // Validate the form
    if (!validateSignupForm()) {
      return;
    }

    // Get form data
    const fullname = document.getElementById('fullname').value;
    const email = document.getElementById('email').value;
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    // Create an object with the form data
    const formData = {
      fullname: fullname,
      email: email,
      username: username,
      password: password
    };

    // Send the form data to the backend using fetch
    fetch('http://localhost:8080/api/signup', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(formData)
    })
    .then(response => {
      if (!response.ok) {
        return response.text().then(text => {
          throw new Error(text);
        });
      }
      return response.text();
    })
    .then(data => {
      alert(data); // Show success message
      form.reset(); // Reset the form
    })
    .catch(error => {
      console.error('There was a problem with the fetch operation:', error);
      document.getElementById('error-message').textContent = error.message || 'There was an error registering the user.';
    });
  });
});

function validateSignupForm() {
  const password = document.getElementById('password').value;
  const confirmPassword = document.getElementById('confirm').value;
  const errorMessage = document.getElementById('error-message');

  if (password !== confirmPassword) {
    errorMessage.textContent = 'Passwords do not match.';
    return false;
  }

  errorMessage.textContent = '';
  return true;
}
