document.addEventListener("DOMContentLoaded", function() {
  const form = document.getElementById("employeeDetailsForm");
  if (!form) {
    console.error("Form with id employeeDetailsForm not found.");
    return;
  }

  form.addEventListener("submit", function(e) {
    e.preventDefault(); // stop normal form submit

    const formData = new FormData(form);

    fetch("saveEmployeeDetails", {
      method: "POST",
      body: formData
    })
    .then(function(response) {
      if (!response.ok) throw new Error("Network error");
      return response.text();
    })
    .then(function(data) {
      if (data.includes("successfully")) {
        alert("✅ Employee details saved successfully!");
        form.reset();
      } else {
        console.error("Server response:", data);
        alert("❌ Failed to save employee details. See console.");
      }
    })
    .catch(function(error) {
      console.error("Error:", error);
      alert("⚠️ Something went wrong. Check console.");
    });
  });
});
