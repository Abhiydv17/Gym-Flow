package com.gymflow.servlet.member;

import com.gymflow.dao.AssignedPlanDAO;
import com.gymflow.dao.AttendanceDAO;
import com.gymflow.dao.FeeDAO;
import com.gymflow.dao.MembershipDAO;
import com.gymflow.dao.WeightDAO;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Member home: my membership, my fees, my plans, my attendance, my weight progress. */
@WebServlet("/member/home")
public class MemberHomeServlet extends HttpServlet {

    private final MembershipDAO membershipDAO = new MembershipDAO();
    private final FeeDAO feeDAO = new FeeDAO();
    private final AssignedPlanDAO planDAO = new AssignedPlanDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final WeightDAO weightDAO = new WeightDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User member = (User) req.getSession().getAttribute("user");
        req.setAttribute("membership", membershipDAO.getLatestMembership(member.getId()));
        req.setAttribute("fees", feeDAO.getFeesForMember(member.getId()));
        req.setAttribute("payments", feeDAO.getPaymentsForMember(member.getId()));
        req.setAttribute("workoutPlans", planDAO.getPlansForMember("workout", member.getId()));
        req.setAttribute("dietPlans", planDAO.getPlansForMember("diet", member.getId()));
        req.setAttribute("attendance", attendanceDAO.getAttendanceForMember(member.getId()));
        req.setAttribute("weightLogs", weightDAO.getLogsForMember(member.getId()));
        req.getRequestDispatcher("/member/home.jsp").forward(req, resp);
    }
}
