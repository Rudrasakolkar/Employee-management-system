import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/addemployee")
public class AddEmployeeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONObject jsonResponse = new JSONObject();
        Connection con = null;

        try {
            // Parse JSON body
            StringBuilder buffer = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                buffer.append(line);
            }
            JSONObject jsonRequest = new JSONObject(buffer.toString());

            // ✅ Match keys with addemployee.js
            String fullName = jsonRequest.getString("fullName");
            String contact = jsonRequest.getString("contact");
            String dob = jsonRequest.getString("dob");
            String jobTitle = jsonRequest.getString("jobTitle");
            String department = jsonRequest.getString("department");
            String manager = jsonRequest.getString("manager");
            String doj = jsonRequest.getString("doj");
            String status = jsonRequest.getString("status");
            String location = jsonRequest.getString("location");

            // Debug log
            System.out.println("Received Employee Data: "
                    + fullName + ", " + contact + ", " + dob + ", " + jobTitle);

            // JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // DB connection
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678"
            );

            // Insert query
            String sql = "INSERT INTO employees (full_name, contact_details, dob, job_title, department, reporting_manager, date_of_joining, employment_status, work_location) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, fullName);
            pst.setString(2, contact);

            try {
                pst.setDate(3, java.sql.Date.valueOf(dob)); // must be yyyy-MM-dd
            } catch (IllegalArgumentException ex) {
                throw new ServletException("Invalid DOB format: " + dob);
            }

            pst.setString(4, jobTitle);
            pst.setString(5, department);
            pst.setString(6, manager);

            try {
                pst.setDate(7, java.sql.Date.valueOf(doj)); // must be yyyy-MM-dd
            } catch (IllegalArgumentException ex) {
                throw new ServletException("Invalid DOJ format: " + doj);
            }

            pst.setString(8, status);
            pst.setString(9, location);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                jsonResponse.put("success", true);
                jsonResponse.put("message", "Employee added successfully");
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Failed to add employee");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Database error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Unexpected error: " + e.getMessage());
        } finally {
            try { if (con != null) con.close(); } catch (SQLException ignored) {}
        }

        out.print(jsonResponse.toString());
        out.flush();
    }
}
