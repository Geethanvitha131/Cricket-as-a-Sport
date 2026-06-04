import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/GetUserTicketsServlet")
public class GetUserTicketsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            out.print("<p>Please login to view your bookings.</p>");
            return;
        }

        String email = (String) session.getAttribute("email");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT SEAT_ID, MATCH_NAME, STADIUM, TO_CHAR(MATCH_DATE, 'YYYY-MM-DD') AS MATCH_DATE, " +
                 "MATCH_TIME, CATEGORY, TO_CHAR(BOOKED_AT, 'YYYY-MM-DD HH24:MI:SS') AS BOOKED_AT " +
                 "FROM TICKETBOOKHISTORY WHERE EMAIL=? ORDER BY BOOKED_AT DESC")) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            out.println("<html><head><title>My Tickets</title></head><body>");
            out.println("<h2>My Booked Tickets</h2>");
            out.println("<table border='1' cellspacing='0' cellpadding='8'>");
            out.println("<tr><th>Seat</th><th>Match</th><th>Stadium</th><th>Date</th><th>Time</th><th>Category</th><th>Booked At</th></tr>");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                out.println("<tr>");
                out.println("<td>" + rs.getString("SEAT_ID") + "</td>");
                out.println("<td>" + rs.getString("MATCH_NAME") + "</td>");
                out.println("<td>" + rs.getString("STADIUM") + "</td>");
                out.println("<td>" + rs.getString("MATCH_DATE") + "</td>");
                out.println("<td>" + rs.getString("MATCH_TIME") + "</td>");
                out.println("<td>" + rs.getString("CATEGORY") + "</td>");
                out.println("<td>" + rs.getString("BOOKED_AT") + "</td>");
                out.println("</tr>");
            }

            if (!hasData) {
                out.println("<tr><td colspan='7'>No tickets booked yet.</td></tr>");
            }

            out.println("</table></body></html>");

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
