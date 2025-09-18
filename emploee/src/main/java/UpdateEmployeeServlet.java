import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import org.json.JSONObject;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class UpdateEmployeeServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String employeeID = request.getParameter("employeeID");
        System.out.println("[DEBUG] Received update request for employeeID: " + employeeID);

        // Debug log all fields received
        System.out.println("[DEBUG] Form parameters:");
        request.getParameterMap().forEach((k, v) -> {
            System.out.println("   " + k + " = " + (v != null && v.length > 0 ? v[0] : ""));
        });

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678")) {

            System.out.println("[DEBUG] Connected to DB for update.");

            String sql = "UPDATE emploeedetails SET fullName=?, gender=?, dob=?, maritalStatus=?, nationality=?, " +
                    "bloodGroup=?, fatherName=?, motherName=?, mobileNumber=?, alternateNumber=?, email=?, permanentAddress=?, " +
                    "presentAddress=?, emergencyContactName=?, emergencyContactNumber=?, department=?, designation=?, dateOfJoining=?, " +
                    "employmentType=?, reportingManager=?, workLocation=?, shift=?, status=?, salary=?, bankName=?, accountHolderName=?, " +
                    "accountNumber=?, ifscCode=?, panNumber=?, aadhaarNumber=?, uan=?, esiNumber=?, highestQualification=?, university=?, " +
                    "yearOfPassing=?, grade=? WHERE employeeID=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, request.getParameter("fullName"));
            ps.setString(2, request.getParameter("gender"));
            ps.setString(3, request.getParameter("dob"));
            ps.setString(4, request.getParameter("maritalStatus"));
            ps.setString(5, request.getParameter("nationality"));
            ps.setString(6, request.getParameter("bloodGroup"));
            ps.setString(7, request.getParameter("fatherName"));
            ps.setString(8, request.getParameter("motherName"));
            ps.setString(9, request.getParameter("mobileNumber"));
            ps.setString(10, request.getParameter("alternateNumber"));
            ps.setString(11, request.getParameter("email"));
            ps.setString(12, request.getParameter("permanentAddress"));
            ps.setString(13, request.getParameter("presentAddress"));
            ps.setString(14, request.getParameter("emergencyContactName"));
            ps.setString(15, request.getParameter("emergencyContactNumber"));
            ps.setString(16, request.getParameter("department"));
            ps.setString(17, request.getParameter("designation"));
            ps.setString(18, request.getParameter("dateOfJoining"));
            ps.setString(19, request.getParameter("employmentType"));
            ps.setString(20, request.getParameter("reportingManager"));
            ps.setString(21, request.getParameter("workLocation"));
            ps.setString(22, request.getParameter("shift"));
            ps.setString(23, request.getParameter("status"));
            ps.setString(24, request.getParameter("salary"));
            ps.setString(25, request.getParameter("bankName"));
            ps.setString(26, request.getParameter("accountHolderName"));
            ps.setString(27, request.getParameter("accountNumber"));
            ps.setString(28, request.getParameter("ifscCode"));
            ps.setString(29, request.getParameter("panNumber"));
            ps.setString(30, request.getParameter("aadhaarNumber"));
            ps.setString(31, request.getParameter("uan"));
            ps.setString(32, request.getParameter("esiNumber"));
            ps.setString(33, request.getParameter("highestQualification"));
            ps.setString(34, request.getParameter("university"));
            ps.setString(35, request.getParameter("yearOfPassing"));
            ps.setString(36, request.getParameter("grade"));
            ps.setString(37, employeeID);

            int updated = ps.executeUpdate();
            System.out.println("[DEBUG] Rows updated: " + updated);

            JSONObject result = new JSONObject();
            if (updated > 0) {
                result.put("success", true);
                result.put("message", "Employee updated successfully!");
            } else {
                result.put("success", false);
                result.put("message", "Employee not found for ID: " + employeeID);
            }

            out.print(result.toString());
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
