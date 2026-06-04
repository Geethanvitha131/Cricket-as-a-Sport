import java.io.*;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/GetBookedSeatsServlet")
public class GetBookedSeatsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String match = request.getParameter("match");
        String stadium = request.getParameter("stadium");
        String date = request.getParameter("date");
        String time = request.getParameter("time");

        if (match == null || stadium == null || date == null || time == null) {
            out.print("[]");
            return;
        }

        List<String> bookedSeats = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT SEAT_ID FROM TICKETBOOKHISTORY WHERE MATCH_NAME=? AND STADIUM=? AND MATCH_DATE=TO_DATE(?, 'YYYY-MM-DD') AND MATCH_TIME=?"
             )) {

            ps.setString(1, match);
            ps.setString(2, stadium);
            ps.setString(3, date);
            ps.setString(4, time);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                bookedSeats.add(rs.getString("SEAT_ID"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Manual JSON array
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < bookedSeats.size(); i++) {
            json.append("\"").append(bookedSeats.get(i)).append("\"");
            if (i < bookedSeats.size() - 1) json.append(",");
        }
        json.append("]");

        out.print(json.toString());
    }
}
