document.addEventListener("DOMContentLoaded", function () {
  var employeeInput = document.getElementById("employeeID");
  var suggestionBox = document.getElementById("employeeSuggestions");
  var form = document.getElementById("deleteForm");
  var logBox = document.getElementById("deleteLog");
  var employeeIDs = [];

  // Load employee IDs for autocomplete
  var xhrIds = new XMLHttpRequest();
  xhrIds.open("GET", "employeeIdList", true);
  xhrIds.onreadystatechange = function () {
    if (xhrIds.readyState === 4) {
      if (xhrIds.status === 200) {
        try {
          employeeIDs = JSON.parse(xhrIds.responseText);
          console.log("[DEBUG] Loaded employee IDs:", employeeIDs);
        } catch (e) {
          console.error("Error parsing employee ID list:", e);
        }
      } else {
        console.error("Error loading employee IDs:", xhrIds.statusText);
      }
    }
  };
  xhrIds.send();

  // Autocomplete search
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

  // Handle delete submission
  form.addEventListener("submit", function (e) {
    e.preventDefault();

    var employeeID = employeeInput.value.trim();
    if (!employeeID) {
      alert("⚠️ Please enter a valid Employee ID");
      return;
    }

    if (!confirm("Are you sure you want to delete Employee ID: " + employeeID + " (all related records too)?")) {
      return;
    }

    console.log("[DEBUG] Sending delete request for:", employeeID);

    var xhr = new XMLHttpRequest();
    xhr.open("POST", "deleteEmployee", true);
    xhr.setRequestHeader("Content-Type", "application/json;charset=UTF-8");

    xhr.onreadystatechange = function () {
      if (xhr.readyState === 4) {
        try {
          var result = JSON.parse(xhr.responseText);
          console.log("[DEBUG] Server response:", result);

          if (result.success) {
            alert("✅ " + result.message);
            logBox.innerHTML = "<p class='success'>Deleted: " + employeeID + "</p>";
            form.reset();
          } else {
            alert("❌ " + result.message);
            logBox.innerHTML = "<p class='error'>Error: " + result.message + "</p>";
          }
        } catch (err) {
          console.error("Error parsing delete response:", err, xhr.responseText);
          alert("⚠️ Something went wrong. Check console.");
        }
      }
    };

    xhr.send(JSON.stringify({ employeeID: employeeID }));
  });
});
