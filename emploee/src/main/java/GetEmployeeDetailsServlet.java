import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.json.JSONObject;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class GetEmployeeDetailsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        String employeeID = request.getParameter("employeeID");

        System.out.println("[DEBUG] Fetching employee details for ID: " + employeeID);

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678")) {

            String sql = "SELECT * FROM emploeedetails WHERE employeeID=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, employeeID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("employeeID", rs.getString("employeeID"));
                json.put("fullName", rs.getString("fullName"));
                json.put("gender", rs.getString("gender"));
                json.put("dob", rs.getString("dob"));
                json.put("maritalStatus", rs.getString("maritalStatus"));
                json.put("nationality", rs.getString("nationality"));
                json.put("bloodGroup", rs.getString("bloodGroup"));
                json.put("fatherName", rs.getString("fatherName"));
                json.put("motherName", rs.getString("motherName"));
                json.put("mobileNumber", rs.getString("mobileNumber"));
                json.put("alternateNumber", rs.getString("alternateNumber"));
                json.put("email", rs.getString("email"));
                json.put("permanentAddress", rs.getString("permanentAddress"));
                json.put("presentAddress", rs.getString("presentAddress"));
                json.put("emergencyContactName", rs.getString("emergencyContactName"));
                json.put("emergencyContactNumber", rs.getString("emergencyContactNumber"));
                json.put("department", rs.getString("department"));
                json.put("designation", rs.getString("designation"));
                json.put("dateOfJoining", rs.getString("dateOfJoining"));
                json.put("employmentType", rs.getString("employmentType"));
                json.put("reportingManager", rs.getString("reportingManager"));
                json.put("workLocation", rs.getString("workLocation"));
                json.put("shift", rs.getString("shift"));
                json.put("status", rs.getString("status"));
                json.put("salary", rs.getString("salary"));
                json.put("bankName", rs.getString("bankName"));
                json.put("accountHolderName", rs.getString("accountHolderName"));
                json.put("accountNumber", rs.getString("accountNumber"));
                json.put("ifscCode", rs.getString("ifscCode"));
                json.put("panNumber", rs.getString("panNumber"));
                json.put("aadhaarNumber", rs.getString("aadhaarNumber"));
                json.put("uan", rs.getString("uan"));
                json.put("esiNumber", rs.getString("esiNumber"));
                json.put("highestQualification", rs.getString("highestQualification"));
                json.put("university", rs.getString("university"));
                json.put("yearOfPassing", rs.getString("yearOfPassing"));
                json.put("grade", rs.getString("grade"));

                System.out.println("[DEBUG] Returning JSON: " + json.toString());
                out.print(json.toString());
            } else {
                out.print("{\"error\":\"Employee not found\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
