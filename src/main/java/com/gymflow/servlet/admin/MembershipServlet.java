package com.gymflow.servlet.admin;

import com.gymflow.dao.MembershipDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Owner: create a membership for a member, or renew an existing one.
 * Either way the monthly fee schedule is generated automatically.
 */
@WebServlet("/admin/membership")
public class MembershipServlet extends HttpServlet {

    private final MembershipDAO membershipDAO = new MembershipDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int memberId = Integer.parseInt(req.getParameter("memberId"));
        int planId = Integer.parseInt(req.getParameter("planId"));
        String trainerParam = req.getParameter("trainerId");
        // "Membership Without Trainer" button, or the dropdown's no-trainer
        // option (empty value): trainer_id stays NULL, never forced.
        boolean withoutTrainer = req.getParameter("withoutTrainer") != null
                || trainerParam == null || trainerParam.isEmpty();
        Integer trainerId = withoutTrainer ? null : Integer.parseInt(trainerParam);
        String action = req.getParameter("action");

        boolean ok;
        if ("renew".equals(action)) {
            ok = membershipDAO.renewMembership(memberId, planId, trainerId, withoutTrainer);
        } else {
            String startParam = req.getParameter("startDate");
            LocalDate start = (startParam == null || startParam.isEmpty())
                    ? LocalDate.now() : LocalDate.parse(startParam);
            ok = membershipDAO.createMembership(memberId, planId, start, trainerId);
        }
        resp.sendRedirect("members?msg=" + (ok ? "membership_saved" : "membership_failed"));
    }
}
