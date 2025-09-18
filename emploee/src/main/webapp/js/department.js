document.addEventListener("DOMContentLoaded", function () {
  var form = document.getElementById("departmentForm");
  var tbody = document.querySelector("#departmentTable tbody");

  // Load existing departments
  fetch("department")
    .then(function (res) { return res.json(); })
    .then(function (data) {
      console.log("[DEBUG] Loaded departments:", data);
      tbody.innerHTML = "";
      data.forEach(function (dept) { addDepartmentRow(dept); });
    })
    .catch(function (err) {
      console.error("Error loading departments:", err);
    });

  // Handle department form submission
  form.addEventListener("submit", function (e) {
    e.preventDefault();

    var formData = new FormData(form);
    var params = new URLSearchParams();
    formData.forEach(function (value, key) {
      params.append(key, value);
    });

    console.log("[DEBUG] Submitting department:");
    formData.forEach(function (value, key) {
      console.log("   " + key + " = " + value);
    });

    fetch("department", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: params.toString()
    })
      .then(function (res) { return res.json(); })
      .then(function (result) {
        console.log("[DEBUG] Server response:", result);

        if (result.success) {
          alert("✅ " + result.message);
          var newDept = {};
          formData.forEach(function (value, key) {
            newDept[key] = value;
          });
          addDepartmentRow(newDept);
          form.reset();
        } else {
          alert("❌ " + result.message);
        }
      })
      .catch(function (err) {
        console.error("Error saving department:", err);
        alert("⚠️ Something went wrong.");
      });
  });

  function addDepartmentRow(dept) {
    var row = document.createElement("tr");
    row.innerHTML =
      "<td>" + (dept.deptID || "-") + "</td>" +
      "<td>" + dept.deptName + "</td>" +
      "<td>" + (dept.location || "") + "</td>";
    tbody.appendChild(row);
  }
});
