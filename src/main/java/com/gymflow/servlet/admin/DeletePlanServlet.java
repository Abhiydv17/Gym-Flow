package com.gymflow.servlet.admin;

import com.gymflow.dao.PlanDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/deleteplan")
public class DeletePlanServlet extends HttpServlet {

    private final PlanDAO planDAO = new PlanDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("planId"));
        boolean ok = planDAO.deletePlan(id);
        resp.sendRedirect("plans?msg=" + (ok ? "plan_deleted" : "plan_delete_failed"));
    }
}
