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
public class DepartmentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "12345678";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] DepartmentServlet.doGet called");

        response.setContentType("application/json");
        JSONArray departments = new JSONArray();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Department GET");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Department GET");

                PreparedStatement ps = conn.prepareStatement("SELECT deptID, deptName, location FROM department");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    JSONObject dept = new JSONObject();
                    dept.put("deptID", rs.getString("deptID"));
                    dept.put("deptName", rs.getString("deptName"));
                    dept.put("location", rs.getString("location"));
                    departments.put(dept);
                }
                System.out.println("[DEBUG] Returning " + departments.length() + " departments");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        PrintWriter out = response.getWriter();
        out.print(departments.toString());
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] DepartmentServlet.doPost called");

        response.setContentType("application/json");
        JSONObject result = new JSONObject();

        String deptName = request.getParameter("deptName");
        String location = request.getParameter("location");

        System.out.println("[DEBUG] Received deptName=" + deptName + ", location=" + location);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Department POST");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Department POST");

                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO department (deptName, location) VALUES (?, ?)");
                ps.setString(1, deptName);
                ps.setString(2, location);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    result.put("success", true);
                    result.put("message", "Department added successfully");
                    System.out.println("[DEBUG] Insert successful");
                } else {
                    result.put("success", false);
                    result.put("message", "Insert failed");
                    System.out.println("[DEBUG] Insert failed");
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
