package com.gymflow.servlet.admin;

import com.gymflow.dao.MembershipDAO;
import com.gymflow.dao.PlanDAO;
import com.gymflow.dao.UserDAO;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: member list (with auto-computed membership status) + add a member. */
@WebServlet("/admin/members")
public class MembersServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();
    private final PlanDAO planDAO = new PlanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("members", userDAO.listByRole("MEMBER"));
        req.setAttribute("trainers", userDAO.listByRole("TRAINER"));
        req.setAttribute("plans", planDAO.getAllPlans());
        req.setAttribute("memberships", membershipDAO.getLatestMembershipsForAllMembers());
        req.getRequestDispatcher("/admin/members.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = new User();
        user.setName(req.getParameter("name"));
        user.setEmail(req.getParameter("email"));
        user.setPassword(req.getParameter("password"));
        user.setPhone(req.getParameter("phone"));
        user.setGoal(req.getParameter("goal"));
        user.setRole("MEMBER");
        boolean ok = userDAO.createUser(user);
        resp.sendRedirect("members?msg=" + (ok ? "member_added" : "member_failed"));
    }
}
