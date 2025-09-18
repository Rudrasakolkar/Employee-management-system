document.addEventListener("DOMContentLoaded", function () {
  var searchForm = document.getElementById("searchForm");
  var updateForm = document.getElementById("updateForm");
  var hiddenEmployeeID = document.getElementById("hiddenEmployeeID");

  // 🔍 Search employee by ID
  searchForm.addEventListener("submit", function (e) {
    e.preventDefault();
    var empId = document.getElementById("searchEmployeeID").value;

    console.log("[DEBUG] Searching employee with ID:", empId);

    fetch("getEmployee?employeeID=" + encodeURIComponent(empId))
      .then(function (res) {
        return res.json();
      })
      .then(function (data) {
        console.log("[DEBUG] Received employee data:", data);

        if (data && data.employeeID) {
          fillForm(data);
        } else {
          alert("❌ Employee not found");
        }
      })
      .catch(function (err) {
        console.error("Error fetching employee:", err);
        alert("⚠️ Error fetching employee");
      });
  });

  // 📝 Fill update form with employee data
  function fillForm(data) {
    console.log("[DEBUG] Filling form with employee data...");

    for (var key in data) {
      if (data.hasOwnProperty(key)) {
        var field = document.querySelector('[name="' + key + '"]');
        if (field) {
          field.value = data[key];
        }
      }
    }

    // ✅ Ensure hidden employeeID is set
    if (hiddenEmployeeID) {
      hiddenEmployeeID.value = data.employeeID || "";
      console.log("[DEBUG] Hidden employeeID set to:", hiddenEmployeeID.value);
    }
  }

  // 📌 Handle update form submission
  updateForm.addEventListener("submit", function (e) {
    e.preventDefault();
    var formData = new FormData(updateForm);

    console.log("[DEBUG] Submitting updated data:");
    formData.forEach(function (value, key) {
      console.log("   " + key + " = " + value);
    });

    console.log("[DEBUG] Hidden employeeID field value:", hiddenEmployeeID.value);

    fetch("updateEmployee", {
      method: "POST",
      body: formData
    })
      .then(function (res) {
        return res.json();
      })
      .then(function (result) {
        console.log("[DEBUG] Server response:", result);
        if (result.success) {
          alert("✅ " + result.message);
        } else {
          alert("❌ " + result.message);
        }
      })
      .catch(function (err) {
        console.error("Error updating employee:", err);
        alert("⚠️ Error updating employee");
      });
  });
});
