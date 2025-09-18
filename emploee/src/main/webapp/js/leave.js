document.addEventListener("DOMContentLoaded", function () {
  var employeeInput = document.getElementById("employeeID");
  var suggestionBox = document.getElementById("employeeSuggestions");
  var form = document.getElementById("leaveForm");
  var tbody = document.querySelector("#leaveTable tbody");
  var employeeIDs = [];

  // Load valid employee IDs from server
  fetch("employeeIdList")
    .then(function (res) {
      return res.json();
    })
    .then(function (data) {
      employeeIDs = data;
      console.log("[DEBUG] Loaded employee IDs:", employeeIDs);
    })
    .catch(function (err) {
      console.error("Error loading employee IDs:", err);
    });

  // Load existing leave records
  fetch("leave")
    .then(function (res) {
      return res.json();
    })
    .then(function (data) {
      console.log("[DEBUG] Loaded leave records:", data);
      tbody.innerHTML = "";
      data.forEach(function (record) {
        addRecordToTable(record);
      });
    })
    .catch(function (err) {
      console.error("Error loading leave records:", err);
    });

  // Autocomplete for employee ID
  employeeInput.addEventListener("input", function () {
    var query = employeeInput.value.toLowerCase();
    suggestionBox.innerHTML = "";

    if (query.length === 0) return;

    var matches = employeeIDs.filter(function (id) {
      return id.toLowerCase().includes(query);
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

  // Handle leave form submission
  form.addEventListener("submit", function (e) {
    e.preventDefault();

    var formData = new FormData(form);

    console.log("[DEBUG] Submitting leave with:");
    formData.forEach(function (value, key) {
      console.log("   " + key + " = " + value);
    });

    fetch("leave", {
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
          var newRecord = Object.fromEntries(formData.entries());
          addRecordToTable(newRecord);
          form.reset();
        } else {
          alert("❌ " + result.message);
        }
      })
      .catch(function (err) {
        console.error("Error submitting leave:", err);
        alert("⚠️ Something went wrong.");
      });
  });

  // Utility: Add record row to table
  function addRecordToTable(record) {
    var row = document.createElement("tr");
    row.innerHTML =
      "<td>" + (record.employeeID || "") + "</td>" +
      "<td>" + (record.leaveDate || "") + "</td>" +
      "<td>" + (record.leaveType || "") + "</td>" +
      "<td>" + (record.reason || "") + "</td>" +
      "<td>" + (record.status || "") + "</td>";
    tbody.appendChild(row);
  }
});
