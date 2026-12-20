package com.gymflow.servlet.admin;

import com.gymflow.dao.UserDAO;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: trainer list + add a trainer. */
@WebServlet("/admin/trainers")
public class TrainersServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("trainers", userDAO.listByRole("TRAINER"));
        req.getRequestDispatcher("/admin/trainers.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = new User();
        user.setName(req.getParameter("name"));
        user.setEmail(req.getParameter("email"));
        user.setPassword(req.getParameter("password"));
        user.setPhone(req.getParameter("phone"));
        user.setRole("TRAINER");
        boolean ok = userDAO.createUser(user);
        resp.sendRedirect("trainers?msg=" + (ok ? "trainer_added" : "trainer_failed"));
    }
}
