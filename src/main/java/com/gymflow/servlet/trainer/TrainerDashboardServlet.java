package com.gymflow.servlet.trainer;

import com.gymflow.dao.MembershipDAO;
import com.gymflow.dao.UserDAO;
import com.gymflow.model.Membership;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Trainer home: my assigned members with their membership status. */
@WebServlet("/trainer/dashboard")
public class TrainerDashboardServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User trainer = (User) req.getSession().getAttribute("user");
        List<User> members = userDAO.getMembersOfTrainer(trainer.getId());

        Map<Integer, Membership> membershipByMember = new HashMap<>();
        for (User member : members) {
            membershipByMember.put(member.getId(), membershipDAO.getLatestMembership(member.getId()));
        }

        req.setAttribute("members", members);
        req.setAttribute("membershipByMember", membershipByMember);
        req.getRequestDispatcher("/trainer/dashboard.jsp").forward(req, resp);
    }
}
