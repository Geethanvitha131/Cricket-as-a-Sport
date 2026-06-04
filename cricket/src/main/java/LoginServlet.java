import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM USERS WHERE EMAIL=? AND PASSWORD=?")) {

            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // ✅ Clear old session if any
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) oldSession.invalidate();

                // ✅ Create new session
                HttpSession session = request.getSession(true);
                session.setAttribute("email", email);
                session.setMaxInactiveInterval(30 * 60); // 30 minutes

                response.sendRedirect("profile.html");
            } else {
                out.println("<script type='text/javascript'>");
                out.println("alert('Invalid credentials! Please register first.');");
                out.println("location='login.html';");
                out.println("</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("Error: " + e.getMessage());
        }
    }
}
