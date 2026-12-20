package com.gymflow.servlet.admin;

import com.gymflow.dao.UserDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/deletemember")
public class DeleteMemberServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("memberId"));
        boolean ok = userDAO.deleteUser(id);
        resp.sendRedirect("members?msg=" + (ok ? "member_deleted" : "member_delete_failed"));
    }
}
