import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateProfileServlet")
public class UpdateProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            out.print("NOT_LOGGED_IN");
            return;
        }

        String email = (String) session.getAttribute("email");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String dob = request.getParameter("dob");
        String gender = request.getParameter("gender");

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = DBConnection.getConnection();

            String sql = "UPDATE users SET name = ?, phone = ?, dob = TO_DATE(?, 'YYYY-MM-DD'), gender = ? WHERE email = ?";
            ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, dob);
            ps.setString(4, gender);
            ps.setString(5, email);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("SUCCESS");
            } else {
                out.print("FAILED");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.print("ERROR");
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
