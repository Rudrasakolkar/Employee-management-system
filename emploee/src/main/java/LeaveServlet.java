import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@MultipartConfig
public class LeaveServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "12345678";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] LeaveServlet.doGet called");

        response.setContentType("application/json");
        JSONArray leaves = new JSONArray();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Leave GET");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Leave GET");

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT id, employeeID, leaveDate, leaveType, reason, status FROM leave_records");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    JSONObject leave = new JSONObject();
                    leave.put("id", rs.getInt("id"));
                    leave.put("employeeID", rs.getString("employeeID"));
                    leave.put("leaveDate", rs.getString("leaveDate"));
                    leave.put("leaveType", rs.getString("leaveType"));
                    leave.put("reason", rs.getString("reason"));
                    leave.put("status", rs.getString("status"));
                    leaves.put(leave);
                }

                System.out.println("[DEBUG] Returning " + leaves.length() + " leave records");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        PrintWriter out = response.getWriter();
        out.print(leaves.toString());
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] LeaveServlet.doPost called");

        response.setContentType("application/json");
        JSONObject result = new JSONObject();

        String employeeID = request.getParameter("employeeID");
        String leaveDate = request.getParameter("leaveDate");
        String leaveType = request.getParameter("leaveType");
        String reason = request.getParameter("reason");
        String status = request.getParameter("status");

        System.out.println("[DEBUG] Received leave request: " +
                "employeeID=" + employeeID + ", leaveDate=" + leaveDate +
                ", leaveType=" + leaveType + ", reason=" + reason + ", status=" + status);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Leave POST");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Leave POST");

                // Validate EmployeeID
                PreparedStatement validatePs = conn.prepareStatement(
                        "SELECT COUNT(*) FROM emploeedetails WHERE employeeID = ?");
                validatePs.setString(1, employeeID);
                ResultSet validateRs = validatePs.executeQuery();
                int count = 0;
                if (validateRs.next()) count = validateRs.getInt(1);

                if (count == 0) {
                    result.put("success", false);
                    result.put("message", "Invalid Employee ID: " + employeeID);
                    System.out.println("[DEBUG] Invalid Employee ID. Insert aborted.");
                } else {
                    PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO leave_records (employeeID, leaveDate, leaveType, reason, status) VALUES (?, ?, ?, ?, ?)");
                    ps.setString(1, employeeID);
                    ps.setString(2, leaveDate);
                    ps.setString(3, leaveType);
                    ps.setString(4, reason);
                    ps.setString(5, status);

                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        result.put("success", true);
                        result.put("message", "Leave request submitted successfully");
                        System.out.println("[DEBUG] Insert successful");
                    } else {
                        result.put("success", false);
                        result.put("message", "Insert failed");
                        System.out.println("[DEBUG] Insert failed");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        }

        PrintWriter out = response.getWriter();
        out.print(result.toString());
        out.flush();
    }
}
