package com.gymflow.servlet.admin;

import com.gymflow.dao.PlanDAO;
import com.gymflow.model.Plan;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: list membership plans, add a new one, or edit an existing one. */
@WebServlet("/admin/plans")
public class PlansServlet extends HttpServlet {

    private final PlanDAO planDAO = new PlanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("plans", planDAO.getAllPlans());
        String editId = req.getParameter("edit");
        if (editId != null) {
            req.setAttribute("editPlan", planDAO.getPlanById(Integer.parseInt(editId)));
        }
        req.getRequestDispatcher("/admin/plans.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Plan plan = new Plan();
        plan.setName(req.getParameter("name"));
        plan.setDurationMonths(Integer.parseInt(req.getParameter("durationMonths")));
        plan.setPrice(Double.parseDouble(req.getParameter("price")));
        plan.setDescription(req.getParameter("description"));

        String id = req.getParameter("id");
        boolean ok;
        if (id != null && !id.isEmpty()) {
            plan.setId(Integer.parseInt(id));
            ok = planDAO.updatePlan(plan);
        } else {
            ok = planDAO.addPlan(plan);
        }
        resp.sendRedirect("plans?msg=" + (ok ? "plan_saved" : "plan_failed"));
    }
}
