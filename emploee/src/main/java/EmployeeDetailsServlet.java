import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/saveEmployeeDetails")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
                 maxFileSize = 1024 * 1024 * 50,       // 50MB
                 maxRequestSize = 1024 * 1024 * 100)   // 100MB
public class EmployeeDetailsServlet extends HttpServlet {
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        // File upload directory
        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdir();
            System.out.println("[DEBUG] Upload directory created: " + created + " at " + uploadPath);
        }

        Connection con = null;
        PreparedStatement pst = null;

        try {
            System.out.println("[DEBUG] Connecting to DB...");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ems?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    "root", "12345678");
            System.out.println("[DEBUG] DB Connection Successful!");

            String sql = "INSERT INTO emploeedetails " +
                         "(fullName, gender, dob, maritalStatus, nationality, bloodGroup, fatherName, motherName, " +
                         "mobileNumber, alternateNumber, email, permanentAddress, presentAddress, emergencyContactName, emergencyContactNumber, " +
                         "employeeID, department, designation, dateOfJoining, employmentType, reportingManager, workLocation, shift, status, " +
                         "salary, bankName, accountHolderName, accountNumber, ifscCode, panNumber, aadhaarNumber, uan, esiNumber, " +
                         "highestQualification, university, yearOfPassing, grade, resume, idProof, educationalCertificates, offerLetter, experienceLetters, profilePhoto) " +
                         "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

            pst = con.prepareStatement(sql);

            // Example: log some inputs
            System.out.println("[DEBUG] fullName=" + request.getParameter("fullName"));
            System.out.println("[DEBUG] email=" + request.getParameter("email"));
            System.out.println("[DEBUG] employeeID=" + request.getParameter("employeeID"));

            // map text fields
            pst.setString(1, request.getParameter("fullName"));
            pst.setString(2, request.getParameter("gender"));
            pst.setString(3, request.getParameter("dob"));
            pst.setString(4, request.getParameter("maritalStatus"));
            pst.setString(5, request.getParameter("nationality"));
            pst.setString(6, request.getParameter("bloodGroup"));
            pst.setString(7, request.getParameter("fatherName"));
            pst.setString(8, request.getParameter("motherName"));
            pst.setString(9, request.getParameter("mobileNumber"));
            pst.setString(10, request.getParameter("alternateNumber"));
            pst.setString(11, request.getParameter("email"));
            pst.setString(12, request.getParameter("permanentAddress"));
            pst.setString(13, request.getParameter("presentAddress"));
            pst.setString(14, request.getParameter("emergencyContactName"));
            pst.setString(15, request.getParameter("emergencyContactNumber"));
            pst.setString(16, request.getParameter("employeeID"));
            pst.setString(17, request.getParameter("department"));
            pst.setString(18, request.getParameter("designation"));
            pst.setString(19, request.getParameter("dateOfJoining"));
            pst.setString(20, request.getParameter("employmentType"));
            pst.setString(21, request.getParameter("reportingManager"));
            pst.setString(22, request.getParameter("workLocation"));
            pst.setString(23, request.getParameter("shift"));
            pst.setString(24, request.getParameter("status"));
            pst.setString(25, request.getParameter("salary"));
            pst.setString(26, request.getParameter("bankName"));
            pst.setString(27, request.getParameter("accountHolderName"));
            pst.setString(28, request.getParameter("accountNumber"));
            pst.setString(29, request.getParameter("ifscCode"));
            pst.setString(30, request.getParameter("panNumber"));
            pst.setString(31, request.getParameter("aadhaarNumber"));
            pst.setString(32, request.getParameter("uan"));
            pst.setString(33, request.getParameter("esiNumber"));
            pst.setString(34, request.getParameter("highestQualification"));
            pst.setString(35, request.getParameter("university"));
            pst.setString(36, request.getParameter("yearOfPassing"));
            pst.setString(37, request.getParameter("grade"));

            // handle file uploads
            pst.setString(38, saveFile(request.getPart("resume"), uploadPath, "resume"));
            pst.setString(39, saveFile(request.getPart("idProof"), uploadPath, "idProof"));
            pst.setString(40, saveFile(request.getPart("educationalCertificates"), uploadPath, "educationalCertificates"));
            pst.setString(41, saveFile(request.getPart("offerLetter"), uploadPath, "offerLetter"));
            pst.setString(42, saveFile(request.getPart("experienceLetters"), uploadPath, "experienceLetters"));
            pst.setString(43, saveFile(request.getPart("profilePhoto"), uploadPath, "profilePhoto"));

            int rows = pst.executeUpdate();
            System.out.println("[DEBUG] Rows inserted: " + rows);

            out.println("<h3>✅ Employee details saved successfully!</h3>");
        } catch (Exception e) {
            e.printStackTrace(); // full error in Tomcat logs
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("<h3>❌ Error: " + e.getMessage() + "</h3>");
        } finally {
            try { if (pst != null) pst.close(); } catch (Exception ex) {}
            try { if (con != null) con.close(); } catch (Exception ex) {}
        }
    }

    private String saveFile(Part part, String uploadPath, String fieldName) throws IOException {
        if (part != null && part.getSize() > 0) {
            String fileName = new File(part.getSubmittedFileName()).getName();
            String filePath = uploadPath + File.separator + fileName;
            part.write(filePath);
            System.out.println("[DEBUG] Saved file for " + fieldName + " at: " + filePath);
            return "uploads/" + fileName;
        } else {
            System.out.println("[DEBUG] No file uploaded for " + fieldName);
        }
        return null;
    }
}
