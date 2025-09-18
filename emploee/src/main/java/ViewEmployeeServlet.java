import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/viewemployees")
public class ViewEmployeeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONArray employeesArray = new JSONArray();

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678")) {

            String sql = "SELECT full_name, contact_details, dob, job_title, department, reporting_manager, date_of_joining, employment_status, work_location FROM employees";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                JSONObject emp = new JSONObject();
                emp.put("fullName", rs.getString("full_name"));
                emp.put("contact", rs.getString("contact_details"));
                emp.put("dob", rs.getDate("dob").toString());
                emp.put("jobTitle", rs.getString("job_title"));
                emp.put("department", rs.getString("department"));
                emp.put("manager", rs.getString("reporting_manager"));
                emp.put("doj", rs.getDate("date_of_joining").toString());
                emp.put("status", rs.getString("employment_status"));
                emp.put("location", rs.getString("work_location"));
                employeesArray.put(emp);
            }

            out.print(employeesArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("[]");
        }
        out.flush();
    }
}
