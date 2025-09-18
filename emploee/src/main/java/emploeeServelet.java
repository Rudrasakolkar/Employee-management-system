import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


@WebServlet("/emploeeServelet")
public class emploeeServelet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL database
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems", "root", "12345678");

            // Prepare SQL insert statement
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO users(fullname, email, username, password) VALUES (?, ?, ?, ?)");

            pst.setString(1, fullname);
            pst.setString(2, email);
            pst.setString(3, username);
            pst.setString(4, password);

            int rows = pst.executeUpdate();

            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            if (rows > 0) {
                response.sendRedirect("success.html");
            } else {
                out.println("Registration failed!");
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
