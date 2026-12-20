package com.gymflow.servlet.admin;

import com.gymflow.dao.MembershipDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: assign a trainer to a member's current membership. */
@WebServlet("/admin/assigntrainer")
public class AssignTrainerServlet extends HttpServlet {

    private final MembershipDAO membershipDAO = new MembershipDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int memberId = Integer.parseInt(req.getParameter("memberId"));
        int trainerId = Integer.parseInt(req.getParameter("trainerId"));
        boolean ok = membershipDAO.assignTrainer(memberId, trainerId);
        resp.sendRedirect("members?msg=" + (ok ? "trainer_assigned" : "trainer_assign_failed"));
    }
}
