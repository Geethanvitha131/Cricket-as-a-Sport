import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            out.print("NOT_LOGGED_IN");
            return;
        }

        String email = (String) session.getAttribute("email");

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT name, phone, TO_CHAR(dob, 'YYYY-MM-DD') AS dob, gender, email FROM users WHERE email = ?"
            );
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.print(rs.getString("name") + "," +
                          rs.getString("phone") + "," +
                          rs.getString("dob") + "," +
                          rs.getString("gender") + "," +
                          rs.getString("email"));
            } else {
                out.print("NOT_FOUND");
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.print("ERROR");
        }
    }
}
