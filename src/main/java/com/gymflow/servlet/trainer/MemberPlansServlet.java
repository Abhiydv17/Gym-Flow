package com.gymflow.servlet.trainer;

import com.gymflow.dao.AssignedPlanDAO;
import com.gymflow.dao.TemplateDAO;
import com.gymflow.dao.UserDAO;
import com.gymflow.dao.WeightDAO;
import com.gymflow.model.PlanTemplate;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Trainer: everything about one assigned member - their workout plans,
 * diet plans, weight progress, and the one-click template suggested
 * for the member's goal.
 */
@WebServlet("/trainer/memberplans")
public class MemberPlansServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final AssignedPlanDAO planDAO = new AssignedPlanDAO();
    private final TemplateDAO templateDAO = new TemplateDAO();
    private final WeightDAO weightDAO = new WeightDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User trainer = (User) req.getSession().getAttribute("user");
        int memberId = Integer.parseInt(req.getParameter("memberId"));
        if (!userDAO.isAssignedTo(memberId, trainer.getId())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "This member is not assigned to you");
            return;
        }
        User member = userDAO.getById(memberId);
        req.setAttribute("member", member);
        req.setAttribute("workoutPlans", planDAO.getPlansForMember("workout", memberId));
        req.setAttribute("dietPlans", planDAO.getPlansForMember("diet", memberId));
        req.setAttribute("weightLogs", weightDAO.getLogsForMember(memberId));
        // AUTOMATION: the template matching this member's goal, ready to assign in 1 click
        req.setAttribute("suggestedTemplate", templateDAO.getByGoal(member.getGoal()));
        req.getRequestDispatcher("/trainer/memberplans.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User trainer = (User) req.getSession().getAttribute("user");
        int memberId = Integer.parseInt(req.getParameter("memberId"));
        if (!userDAO.isAssignedTo(memberId, trainer.getId())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "This member is not assigned to you");
            return;
        }
        String action = req.getParameter("action");
        boolean ok = false;
        if ("assignTemplate".equals(action)) {
            User member = userDAO.getById(memberId);
            PlanTemplate template = templateDAO.getByGoal(member.getGoal());
            if (template != null) {
                ok = templateDAO.assignTemplateToMember(template, memberId, trainer.getId());
            }
        } else if ("addWorkout".equals(action)) {
            ok = planDAO.addPlan("workout", memberId, trainer.getId(),
                    req.getParameter("title"), req.getParameter("details"));
        } else if ("addDiet".equals(action)) {
            ok = planDAO.addPlan("diet", memberId, trainer.getId(),
                    req.getParameter("title"), req.getParameter("details"));
        } else if ("deleteWorkout".equals(action)) {
            ok = planDAO.deletePlan("workout", Integer.parseInt(req.getParameter("planId")));
        } else if ("deleteDiet".equals(action)) {
            ok = planDAO.deletePlan("diet", Integer.parseInt(req.getParameter("planId")));
        }
        resp.sendRedirect("memberplans?memberId=" + memberId + "&msg=" + (ok ? "saved" : "failed"));
    }
}
