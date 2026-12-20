package com.gymflow.servlet.admin;

import com.gymflow.dao.UserDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/deletetrainer")
public class DeleteTrainerServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("trainerId"));
        boolean ok = userDAO.deleteUser(id);
        resp.sendRedirect("trainers?msg=" + (ok ? "trainer_deleted" : "trainer_delete_failed"));
    }
}
