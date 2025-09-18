document.addEventListener("DOMContentLoaded", () => {
  const cards = document.querySelectorAll(".card");

  cards.forEach(card => {
    card.addEventListener("click", () => {
      const action = card.getAttribute("data-action");

      switch (action) {
        case "add":
          window.location.href = "addemployee.html";
          break;
        case "view":
          window.location.href = "viewemployee.html";
          break;
        case "details":
          window.location.href = "employeedetails.html";
          break;
        case "attendance":
          window.location.href = "attendancetracking.html";
          break;
        case "department":
          window.location.href = "department.html";
          break;
        case "leave":
          window.location.href = "leave.html";
          break;
        case "bonus":
          window.location.href = "bonus.html";
          break;
        case "delete":
          window.location.href = "deleteemployee.html";
          break;
        case "leavehistory":
          window.location.href = "leavehistory.html";
          break;
        case "print":
          window.location.href = "printpage.html";
          break;
        case "update":
          window.location.href = "updateemployee.html";
          break;
        default:
          console.warn("Unknown action:", action);
      }
    });
  });
});
