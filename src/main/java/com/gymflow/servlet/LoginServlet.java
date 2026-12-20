package com.gymflow.servlet;

import com.gymflow.dao.UserDAO;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        User user = userDAO.login(email, password);
        if (user != null) {
            HttpSession session = req.getSession();
            session.setAttribute("user", user);
            // Each role lands on its own home page
            if (user.isOwner()) {
                resp.sendRedirect("admin/dashboard");
            } else if (user.isTrainer()) {
                resp.sendRedirect("trainer/dashboard");
            } else {
                resp.sendRedirect("member/home");
            }
        } else {
            resp.sendRedirect("login.jsp?error=invalid");
        }
    }
}
