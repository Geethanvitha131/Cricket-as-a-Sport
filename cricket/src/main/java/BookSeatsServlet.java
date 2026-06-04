import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/BookSeatsServlet")
public class BookSeatsServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            out.print("Please login first!");
            return;
        }

        String email = (String) session.getAttribute("email");
        String seats = request.getParameter("seats");
        String match = request.getParameter("match");
        String stadium = request.getParameter("stadium");
        String date = request.getParameter("date");
        String time = request.getParameter("time");
        String category = request.getParameter("category");

        if (seats == null || match == null || stadium == null || date == null || time == null || category == null) {
            out.print("Invalid booking details!");
            return;
        }

        String[] seatArray = seats.split(",");
        int successCount = 0, failedCount = 0;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO TICKETBOOKHISTORY (EMAIL, SEAT_ID, MATCH_NAME, STADIUM, MATCH_DATE, MATCH_TIME, CATEGORY, BOOKED_AT) " +
                "VALUES (?, ?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?, ?, SYSTIMESTAMP)"
            );

            for (String seat : seatArray) {
                try {
                    ps.setString(1, email);
                    ps.setString(2, seat.trim());
                    ps.setString(3, match);
                    ps.setString(4, stadium);
                    ps.setString(5, date);
                    ps.setString(6, time);
                    ps.setString(7, category);
                    ps.executeUpdate();
                    successCount++;
                } catch (SQLIntegrityConstraintViolationException dup) {
                    failedCount++; // duplicate seat
                }
            }

            con.commit();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("❌ Booking failed due to a system error!");
            return;
        }

        if (successCount > 0 && failedCount == 0)
            out.print("✅ Successfully booked " + successCount + " seat(s)!");
        else if (successCount > 0 && failedCount > 0)
            out.print("⚠️ " + successCount + " seat(s) booked, but " + failedCount + " were already taken.");
        else
            out.print("❌ All selected seats are already booked!");
    }
}
