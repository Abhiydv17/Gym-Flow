package com.gymflow.servlet.admin;

import com.gymflow.dao.AttendanceDAO;
import com.gymflow.dao.MembershipDAO;
import com.gymflow.dao.UserDAO;
import com.gymflow.model.Attendance;
import com.gymflow.model.Membership;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Owner attendance: mark ANY member present today (including members with
 * no trainer assigned), see present vs absent, and view past days.
 */
@WebServlet("/admin/attendance")
public class AttendanceOverviewServlet extends HttpServlet {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String dateParam = req.getParameter("date");
        LocalDate date = (dateParam == null || dateParam.isEmpty())
                ? LocalDate.now() : LocalDate.parse(dateParam);
        boolean isToday = date.equals(LocalDate.now());

        List<User> members = userDAO.listByRole("MEMBER");
        Map<Integer, Membership> membershipByMember = new HashMap<>();
        for (Membership m : membershipDAO.getLatestMembershipsForAllMembers()) {
            membershipByMember.put(m.getMemberId(), m);
        }
        List<Attendance> records = attendanceDAO.getAttendanceForDate(Date.valueOf(date));
        Map<Integer, String> markedByByMember = new HashMap<>();
        for (Attendance a : records) {
            markedByByMember.put(a.getMemberId(), a.getMarkedBy());
        }
        Set<Integer> presentIds = attendanceDAO.getPresentMemberIdsToday();
        int presentCount = 0;
        for (User u : members) {
            if (presentIds.contains(u.getId())) presentCount++;
        }

        req.setAttribute("date", date.toString());
        req.setAttribute("isToday", isToday);
        req.setAttribute("records", records);
        req.setAttribute("members", members);
        req.setAttribute("membershipByMember", membershipByMember);
        req.setAttribute("markedByByMember", markedByByMember);
        req.setAttribute("presentIds", presentIds);
        req.setAttribute("presentCount", presentCount);
        req.setAttribute("absentCount", members.size() - presentCount);
        req.setAttribute("totalMembers", members.size());
        req.getRequestDispatcher("/admin/attendance.jsp").forward(req, resp);
    }

    /** Saves today's checklist: ticked = present, unticked = absent (today's mark removed). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User owner = (User) req.getSession().getAttribute("user");
        Set<Integer> ticked = new HashSet<>();
        String[] present = req.getParameterValues("present");
        if (present != null) {
            for (String value : present) {
                try {
                    ticked.add(Integer.parseInt(value));
                } catch (NumberFormatException ignored) {
                    // skip malformed values
                }
            }
        }
        for (User member : userDAO.listByRole("MEMBER")) {
            if (ticked.contains(member.getId())) {
                attendanceDAO.markToday(member.getId(), owner.getName());
            } else {
                attendanceDAO.unmarkToday(member.getId());
            }
        }
        resp.sendRedirect("attendance?msg=saved");
    }
}
