package File_Upload_Download;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/Download")
public class Download extends HttpServlet {

    private static final String SHOW_FILES =
            "SELECT * FROM file_upload";

    private static final String DOWNLOAD_FILE =
            "SELECT * FROM file_upload WHERE id=?";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/employee",
                    "root",
                    ""
            );

            // ================= FILE LIST =================
            if (id == null) {

                response.setContentType("text/html");
                PrintWriter pw = response.getWriter();

                pw.println("<html><body>");
                pw.println("<h2>File List</h2>");

                pw.println("<table border='1'>");
                pw.println("<tr>");
                pw.println("<th>ID</th>");
                pw.println("<th>File Name</th>");
                pw.println("<th>Action</th>");
                pw.println("<th>Delete</th>");
                pw.println("<th>Edit</th>");
                pw.println("</tr>");

                PreparedStatement ps = con.prepareStatement(SHOW_FILES);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    int fileId = rs.getInt("id");

                    pw.println("<tr>");
                    pw.println("<td>" + fileId + "</td>");
                    pw.println("<td>" + rs.getString("file_name") + "</td>");

                    pw.println("<td>");
                    pw.println("<a href='Download?id=" + fileId + "'>Download</a> | ");
                    pw.println("<td>");
                    pw.println("<a href='Delete?id=" + fileId +
                            "' onclick=\"return confirm('Are you sure?')\">Delete</a>|");
                    pw.println("<td>");
                    pw.println("<a href='Edit?id=" + fileId + "'>Edit</a> | ");

                    pw.println("</td>");

                    pw.println("</tr>");
                }

                pw.println("</table>");
                pw.println("</body></html>");

                rs.close();
                ps.close();
            }

            // ================= DOWNLOAD FILE =================
            else {
                PreparedStatement ps = con.prepareStatement(DOWNLOAD_FILE);
                ps.setInt(1, Integer.parseInt(id));
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    response.setContentType(rs.getString("file_type"));
                    response.setHeader(
                            "Content-Disposition",
                            "attachment; filename=\"" + rs.getString("file_name") + "\""
                    );

                    InputStream in = rs.getBinaryStream("file_data");
                    ServletOutputStream out = response.getOutputStream();

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }

                    in.close();
                    out.close();
                }

                rs.close();
                ps.close();
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
