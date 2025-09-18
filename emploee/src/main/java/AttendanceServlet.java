import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

@WebServlet("/attendance")
public class AttendanceServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONObject result = new JSONObject();

        String employeeID = request.getParameter("employeeID") != null ? request.getParameter("employeeID").trim() : "";
        String date = request.getParameter("date");
        String inTime = request.getParameter("inTime");
        String outTime = request.getParameter("outTime");
        String status = request.getParameter("status");

        System.out.println("[DEBUG] Attendance submission received:");
        System.out.println("  employeeID = '" + employeeID + "'");
        System.out.println("  date       = " + date);
        System.out.println("  inTime     = " + inTime);
        System.out.println("  outTime    = " + outTime);
        System.out.println("  status     = " + status);

        Connection con = null;
        try {
            // Ensure driver is loaded
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("[DEBUG] MySQL JDBC Driver loaded successfully.");
            } catch (ClassNotFoundException e) {
                System.err.println("[ERROR] MySQL JDBC Driver not found in classpath!");
                e.printStackTrace();
                result.put("success", false);
                result.put("message", "JDBC Driver not found. Please check mysql-connector JAR.");
                out.print(result.toString());
                return;
            }

            // Try connection
            String jdbcUrl = "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            String dbUser = "root";
            String dbPass = "12345678";

            System.out.println("[DEBUG] Attempting DB connection: " + jdbcUrl + " with user=" + dbUser);
            con = DriverManager.getConnection(jdbcUrl, dbUser, dbPass);
            System.out.println("[DEBUG] Connected to DB successfully.");

            // Validate employeeID
            PreparedStatement check = con.prepareStatement("SELECT COUNT(*) FROM emploeedetails WHERE employeeID=?");
            check.setString(1, employeeID);
            ResultSet rs = check.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            System.out.println("[DEBUG] Validation count for employeeID='" + employeeID + "' → " + count);

            if (count == 0) {
                result.put("success", false);
                result.put("message", "Invalid Employee ID: " + employeeID);
                System.out.println("[DEBUG] Invalid Employee ID. Insert aborted.");
                out.print(result.toString());
                return;
            }

            // Insert attendance
            String insertSQL = "INSERT INTO attendance (employeeID, date, inTime, outTime, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(insertSQL);
            pst.setString(1, employeeID);
            pst.setString(2, date);
            pst.setString(3, inTime);
            pst.setString(4, outTime);
            pst.setString(5, status);

            System.out.println("[DEBUG] Executing SQL: " + insertSQL);
            int rows = pst.executeUpdate();
            System.out.println("[DEBUG] Rows inserted = " + rows);

            if (rows > 0) {
                result.put("success", true);
                result.put("message", "Attendance saved successfully for Employee ID: " + employeeID);
            } else {
                result.put("success", false);
                result.put("message", "Failed to insert attendance record.");
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] SQL Exception occurred!");
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "SQL Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("[ERROR] General Exception occurred!");
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "Error: " + e.getMessage());
        } finally {
            try {
                if (con != null && !con.isClosed()) {
                    con.close();
                    System.out.println("[DEBUG] DB connection closed.");
                }
            } catch (SQLException se) {
                System.err.println("[WARN] Failed to close DB connection.");
            }
        }

        out.print(result.toString());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONArray arr = new JSONArray();

        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for GET.");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "1234567");
            System.out.println("[DEBUG] Connected to DB for GET.");

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM attendance ORDER BY date DESC");

            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("id", rs.getInt("id"));
                obj.put("employeeID", rs.getString("employeeID"));
                obj.put("date", rs.getString("date"));
                obj.put("inTime", rs.getString("inTime"));
                obj.put("outTime", rs.getString("outTime"));
                obj.put("status", rs.getString("status"));
                arr.put(obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (con != null && !con.isClosed()) {
                    con.close();
                    System.out.println("[DEBUG] DB connection closed (GET).");
                }
            } catch (SQLException se) {
                System.err.println("[WARN] Failed to close DB connection in GET.");
            }
        }
        out.print(arr.toString());
    }
}
