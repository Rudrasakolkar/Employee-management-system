import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/deleteEmployee")
public class DeleteEmployeeServlet extends HttpServlet {

    private static final String JDBC_URL =
        "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "12345678"; // update if needed

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONObject jsonResponse = new JSONObject();

        // Read request body (JSON)
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        JSONObject reqJson = new JSONObject(sb.toString());
        String employeeID = reqJson.optString("employeeID", "").trim();

        System.out.println("[DEBUG] Delete request received for employeeID=" + employeeID);

        if (employeeID.isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Employee ID is required.");
            out.print(jsonResponse.toString());
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
            conn.setAutoCommit(false);

            // Validate employee exists
            ps = conn.prepareStatement("SELECT COUNT(*) FROM emploeedetails WHERE employeeID=?");
            ps.setString(1, employeeID);
            ResultSet rs = ps.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Invalid Employee ID: " + employeeID);
                out.print(jsonResponse.toString());
                return;
            }
            rs.close();
            ps.close();

            // Delete from child tables first
            String[] childTables = {"attendance", "bonus_records", "leave_records"};
            for (String table : childTables) {
                String sql = "DELETE FROM " + table + " WHERE employeeID=?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, employeeID);
                int deleted = ps.executeUpdate();
                System.out.println("[DEBUG] Deleted " + deleted + " rows from " + table);
                ps.close();
            }

            // Delete from main employee table
            ps = conn.prepareStatement("DELETE FROM emploeedetails WHERE employeeID=?");
            ps.setString(1, employeeID);
            int deletedMain = ps.executeUpdate();
            ps.close();

            conn.commit();

            jsonResponse.put("success", true);
            jsonResponse.put("message", "Employee " + employeeID + " and related records deleted successfully!");
            System.out.println("[DEBUG] Deleted employeeID=" + employeeID + " (" + deletedMain + " row)");

        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error deleting employee: " + e.getMessage());
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }

        out.print(jsonResponse.toString());
    }
}
