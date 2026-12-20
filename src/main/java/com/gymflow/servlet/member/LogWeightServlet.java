package com.gymflow.servlet.member;

import com.gymflow.dao.WeightDAO;
import com.gymflow.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Member: log today's weight for the progress tracker. */
@WebServlet("/member/logweight")
public class LogWeightServlet extends HttpServlet {

    private final WeightDAO weightDAO = new WeightDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = (User) req.getSession().getAttribute("user");
        double weight = Double.parseDouble(req.getParameter("weightKg"));
        boolean ok = weightDAO.addLog(member.getId(), weight);
        resp.sendRedirect("home?msg=" + (ok ? "weight_logged" : "weight_failed"));
    }
}
