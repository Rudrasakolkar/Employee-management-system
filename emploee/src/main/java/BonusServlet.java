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
public class BonusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "12345678";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] BonusServlet.doGet called");

        response.setContentType("application/json");
        JSONArray bonuses = new JSONArray();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Bonus GET");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Bonus GET");

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT id, employeeID, bonusAmount, bonusType, bonusDate, remarks FROM bonus_records");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    JSONObject bonus = new JSONObject();
                    bonus.put("id", rs.getInt("id"));
                    bonus.put("employeeID", rs.getString("employeeID"));
                    bonus.put("bonusAmount", rs.getBigDecimal("bonusAmount"));
                    bonus.put("bonusType", rs.getString("bonusType"));
                    bonus.put("bonusDate", rs.getString("bonusDate"));
                    bonus.put("remarks", rs.getString("remarks"));
                    bonuses.put(bonus);
                }

                System.out.println("[DEBUG] Returning " + bonuses.length() + " bonus records");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        PrintWriter out = response.getWriter();
        out.print(bonuses.toString());
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("[DEBUG] BonusServlet.doPost called");

        response.setContentType("application/json");
        JSONObject result = new JSONObject();

        String employeeID = request.getParameter("employeeID");
        String bonusAmount = request.getParameter("bonusAmount");
        String bonusType = request.getParameter("bonusType");
        String bonusDate = request.getParameter("bonusDate");
        String remarks = request.getParameter("remarks");

        System.out.println("[DEBUG] Received bonus: " +
                "employeeID=" + employeeID +
                ", bonusAmount=" + bonusAmount +
                ", bonusType=" + bonusType +
                ", bonusDate=" + bonusDate +
                ", remarks=" + remarks);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DEBUG] JDBC Driver loaded for Bonus POST");

            try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
                System.out.println("[DEBUG] Connected to DB for Bonus POST");

                // Validate employeeID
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
                            "INSERT INTO bonus_records (employeeID, bonusAmount, bonusType, bonusDate, remarks) VALUES (?, ?, ?, ?, ?)");
                    ps.setString(1, employeeID);
                    ps.setBigDecimal(2, new java.math.BigDecimal(bonusAmount));
                    ps.setString(3, bonusType);
                    ps.setString(4, bonusDate);
                    ps.setString(5, remarks);

                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        result.put("success", true);
                        result.put("message", "Bonus added successfully");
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
