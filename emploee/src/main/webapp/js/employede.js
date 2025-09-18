document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('employeeDetailsForm');

    form.addEventListener('submit', function(event) {
        event.preventDefault();

        // Basic validation
        if (!validateForm()) {
            return;
        }

        // If validation passes, you can proceed with form submission
        alert('Form is valid and ready to be submitted!');
        // Here you would typically send the form data to a server
        // form.submit();
    });

    function validateForm() {
        let isValid = true;
        const errorMessages = document.querySelectorAll('.error');
        errorMessages.forEach(msg => msg.textContent = '');

        // Validate Full Name
        const fullName = document.getElementById('fullName');
        if (!fullName.value.trim()) {
            showError(fullName, 'Full Name is required');
            isValid = false;
        }

        // Validate Email
        const email = document.getElementById('email');
        if (!email.value.trim()) {
            showError(email, 'Email is required');
            isValid = false;
        } else if (!isValidEmail(email.value.trim())) {
            showError(email, 'Please enter a valid email address');
            isValid = false;
        }

        // Validate Mobile Number
        const mobileNumber = document.getElementById('mobileNumber');
        if (!mobileNumber.value.trim()) {
            showError(mobileNumber, 'Mobile Number is required');
            isValid = false;
        } else if (!/^\d{10}$/.test(mobileNumber.value.trim())) {
            showError(mobileNumber, 'Mobile Number must be 10 digits');
            isValid = false;
        }

        // Add more validations as needed

        return isValid;
    }

    function showError(input, message) {
        const error = document.createElement('div');
        error.className = 'error';
        error.style.color = 'red';
        error.style.fontSize = '14px';
        error.style.marginTop = '5px';
        error.textContent = message;
        input.parentNode.insertBefore(error, input.nextSibling);
    }

    function isValidEmail(email) {
        const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return re.test(email);
    }
});
