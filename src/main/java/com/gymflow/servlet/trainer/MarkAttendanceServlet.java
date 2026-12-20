package com.gymflow.servlet.trainer;

import com.gymflow.dao.AttendanceDAO;
import com.gymflow.dao.UserDAO;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Trainer: today's checklist of assigned members - tick who is present. */
@WebServlet("/trainer/attendance")
public class MarkAttendanceServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User trainer = (User) req.getSession().getAttribute("user");
        req.setAttribute("members", userDAO.getMembersOfTrainer(trainer.getId()));
        req.setAttribute("presentIds", attendanceDAO.getPresentMemberIdsToday());
        req.getRequestDispatcher("/trainer/attendance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User trainer = (User) req.getSession().getAttribute("user");
        int memberId = Integer.parseInt(req.getParameter("memberId"));
        boolean ok = false;
        if (userDAO.isAssignedTo(memberId, trainer.getId())) {
            ok = attendanceDAO.markToday(memberId, trainer.getName());
        }
        resp.sendRedirect("attendance?msg=" + (ok ? "marked" : "already"));
    }
}
