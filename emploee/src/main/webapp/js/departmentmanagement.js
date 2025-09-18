document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('departmentForm');

    form.addEventListener('submit', function(event) {
        event.preventDefault();

        const name = document.getElementById('name').value;
        const description = document.getElementById('description').value;
        const location = document.getElementById('location').value;

        const formData = {
            name: name,
            description: description,
            location: location
        };

        fetch('http://localhost:8080/api/departments', {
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
            alert(data);
            form.reset();
        })
        .catch(error => {
            console.error('Error:', error);
            alert('There was an error adding the department.');
        });
    });
});
