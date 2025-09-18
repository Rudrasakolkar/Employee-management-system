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
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONObject jsonResponse = new JSONObject();

        Connection con = null;

        try {
            // Parse JSON input
            StringBuilder buffer = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                buffer.append(line);
            }
            JSONObject jsonRequest = new JSONObject(buffer.toString());

            String username = jsonRequest.getString("username");
            String password = jsonRequest.getString("password");

            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678"
            );

            // SQL query
            PreparedStatement pst = con.prepareStatement(
                "SELECT * FROM users WHERE username = ? AND password = ?");

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("username", username);

                jsonResponse.put("success", true);
                jsonResponse.put("message", "Login successful");
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Invalid username or password");
            }

        } catch (SQLException e) {
            e.printStackTrace(); // show full error in Tomcat logs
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
