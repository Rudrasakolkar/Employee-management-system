document.addEventListener('DOMContentLoaded', function() {
  const form = document.getElementById('addemployeeForm');

  form.addEventListener('submit', function(event) {
    event.preventDefault(); // Prevent default form submission

    // Collect values
    const fullName = document.getElementById('fullName').value;
    const contact = document.getElementById('contact').value;
    const dob = document.getElementById('dob').value;
    const jobTitle = document.getElementById('jobTitle').value;
    const department = document.getElementById('department').value;
    const manager = document.getElementById('manager').value;
    const doj = document.getElementById('doj').value;
    const status = document.getElementById('status').value;
    const location = document.getElementById('location').value;

    const formData = {
      fullName,
      contact,
      dob,
      jobTitle,
      department,
      manager,
      doj,
      status,
      location
    };

    // Send JSON to servlet
    fetch('addemployee', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(formData),
    })
    .then(response => {
      if (!response.ok) throw new Error('Network response was not ok');
      return response.json();
    })
    .then(data => {
      if (data.success) {
        alert('Employee added successfully!');
        form.reset();
      } else {
        alert('Failed to add employee: ' + (data.message || 'Unknown error'));
      }
    })
    .catch(error => {
      console.error('Error:', error);
      alert('Error adding employee');
    });
  });
});
