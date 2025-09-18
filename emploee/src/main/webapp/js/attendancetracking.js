document.addEventListener("DOMContentLoaded", function () {
  var employeeInput = document.getElementById("employeeID");
  var suggestionBox = document.getElementById("employeeSuggestions");
  var form = document.getElementById("attendanceForm");
  var tbody = document.querySelector("#attendanceTable tbody");
  var employeeIDs = [];

  // Load valid employee IDs
  fetch("employeeIdList")
    .then(function (res) { return res.json(); })
    .then(function (data) {
      employeeIDs = data;
      console.log("[DEBUG] Loaded employee IDs:", employeeIDs);
    })
    .catch(function (err) { console.error("Error loading employee IDs:", err); });

  // Load existing attendance records
  fetch("attendance")
    .then(function (res) { return res.json(); })
    .then(function (data) {
      console.log("[DEBUG] Loaded attendance records:", data);
      tbody.innerHTML = "";
      data.forEach(function (record) { addRecordToTable(record); });
    })
    .catch(function (err) { console.error("Error loading attendance:", err); });

  // Autocomplete for employee ID
  employeeInput.addEventListener("input", function () {
    var query = employeeInput.value.toLowerCase();
    suggestionBox.innerHTML = "";

    if (query.length === 0) return;

    var matches = employeeIDs.filter(function (id) {
      return id.toLowerCase().indexOf(query) !== -1;
    });

    matches.forEach(function (match) {
      var li = document.createElement("li");
      li.textContent = match;
      li.classList.add("suggestion-item");
      li.addEventListener("click", function () {
        employeeInput.value = match;
        suggestionBox.innerHTML = "";
      });
      suggestionBox.appendChild(li);
    });
  });

  // Handle attendance form submission
  form.addEventListener("submit", function (e) {
    e.preventDefault();

    var formData = new FormData(form);
    var params = new URLSearchParams();
    formData.forEach(function (value, key) {
      params.append(key, value);
    });

    console.log("[DEBUG] Submitting attendance with:");
    formData.forEach(function (value, key) {
      console.log("   " + key + " = " + value);
    });

    fetch("attendance", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: params.toString()
    })
      .then(function (response) { return response.json(); })
      .then(function (result) {
        console.log("[DEBUG] Server response:", result);

        if (result.success) {
          alert("✅ " + result.message);

          // Add new record immediately to the table
          var newRecord = {};
          formData.forEach(function (value, key) {
            newRecord[key] = value;
          });
          addRecordToTable(newRecord);

          form.reset();
        } else {
          alert("❌ " + result.message);
        }
      })
      .catch(function (err) {
        console.error("Error submitting attendance:", err);
        alert("⚠️ Something went wrong.");
      });
  });

  // Utility: Add record row to the table
  function addRecordToTable(record) {
    var row = document.createElement("tr");
    row.innerHTML =
      "<td>" + record.employeeID + "</td>" +
      "<td>" + record.date + "</td>" +
      "<td>" + (record.inTime || "") + "</td>" +
      "<td>" + (record.outTime || "") + "</td>" +
      "<td>" + record.status + "</td>";
    tbody.appendChild(row);
  }
});
