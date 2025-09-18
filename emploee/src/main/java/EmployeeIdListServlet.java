import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.json.JSONArray;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

@WebServlet("/employeeIds")
public class EmployeeIdListServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONArray arr = new JSONArray();

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "12345678")) {

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT employeeID FROM emploeedetails ORDER BY employeeID");

            while (rs.next()) {
                arr.put(rs.getString("employeeID"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        out.print(arr.toString());
    }
}
