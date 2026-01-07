package File_Upload_Download;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/Edit")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 20,
        maxRequestSize = 1024 * 1024 * 25
)
public class Edit extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter pw = response.getWriter();

        String id = request.getParameter("id");

        if (id == null) {
            pw.println("<h3>Invalid File ID</h3>");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/employee",
                    "root",
                    ""
            );

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM file_upload WHERE id=?"
            );
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                pw.println("<h2>Edit File</h2>");
                pw.println("<form action='Edit' method='post' enctype='multipart/form-data'>");

                pw.println("<input type='hidden' name='id' value='" + id + "'>");

                pw.println("File Name:<br>");
                pw.println("<input type='text' name='file_name' value='" +
                        rs.getString("file_name") + "'><br><br>");

                pw.println("Replace File (optional):<br>");
                pw.println("<input type='file' name='file'><br><br>");

                pw.println("<input type='submit' value='Update'>");
                pw.println("</form>");
            } else {
                pw.println("<h3>File not found</h3>");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            pw.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        String fileName = request.getParameter("file_name");
        Part filePart = request.getPart("file");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/employee",
                    "root",
                    ""
            );

            // If new file selected
            if (filePart != null && filePart.getSize() > 0) {

                InputStream fileData = filePart.getInputStream();
                String fileType = filePart.getContentType();

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE file_upload SET file_name=?, file_type=?, file_data=? WHERE id=?"
                );

                ps.setString(1, fileName);
                ps.setString(2, fileType);
                ps.setBlob(3, fileData);
                ps.setInt(4, Integer.parseInt(id));

                ps.executeUpdate();
                ps.close();

            } else {
                // Only update file name
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE file_upload SET file_name=? WHERE id=?"
                );

                ps.setString(1, fileName);
                ps.setInt(2, Integer.parseInt(id));
                ps.executeUpdate();
                ps.close();
            }

            con.close();

            response.sendRedirect("Download");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}
