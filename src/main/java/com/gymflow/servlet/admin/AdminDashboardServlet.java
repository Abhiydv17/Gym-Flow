package com.gymflow.servlet.admin;

import com.gymflow.dao.FeeDAO;
import com.gymflow.dao.MembershipDAO;
import com.gymflow.dao.StatsDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final StatsDAO statsDAO = new StatsDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();
    private final FeeDAO feeDAO = new FeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // AUTOMATION: all figures are computed live from the database
        req.setAttribute("totalMembers", statsDAO.totalMembers());
        req.setAttribute("totalTrainers", statsDAO.totalTrainers());
        req.setAttribute("activeMemberships", statsDAO.activeMemberships());
        req.setAttribute("todayAttendance", statsDAO.todayAttendance());
        req.setAttribute("todayAbsent", statsDAO.todayAbsent());
        req.setAttribute("todayCollections", statsDAO.todayCollections());
        req.setAttribute("monthCollections", statsDAO.monthCollections());
        req.setAttribute("overdueCount", statsDAO.overdueFeesCount());
        req.setAttribute("memberships", membershipDAO.getLatestMembershipsForAllMembers());
        req.setAttribute("overdueFees", feeDAO.getOverdueFees());
        req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
    }
}
