document.addEventListener('DOMContentLoaded', function() {
  fetch('viewemployees')
    .then(response => {
      if (!response.ok) throw new Error('Network error');
      return response.json();
    })
    .then(data => {
      const tbody = document.querySelector('#employeeTable tbody');
      tbody.innerHTML = '';

      data.forEach(emp => {
        const row = document.createElement('tr');
        row.innerHTML = `
          <td>${emp.fullName}</td>
          <td>${emp.contact}</td>
          <td>${emp.dob}</td>
          <td>${emp.jobTitle}</td>
          <td>${emp.department}</td>
          <td>${emp.manager}</td>
          <td>${emp.doj}</td>
          <td>${emp.status}</td>
          <td>${emp.location}</td>
        `;
        tbody.appendChild(row);
      });
    })
    .catch(err => {
      console.error('Error loading employees:', err);
    });
});
