package com.gymflow.servlet.admin;

import com.gymflow.dao.SettingsDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Owner settings: gym/payee name + UPI ID that members pay fees to.
 * Protected by AdminFilter (/admin/* - OWNER only).
 */
@WebServlet("/admin/settings")
public class SettingsServlet extends HttpServlet {

    private final SettingsDAO settingsDAO = new SettingsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("settings", settingsDAO.getSettings());
        req.getRequestDispatcher("/admin/settings.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String gymName = trim(req.getParameter("gymName"));
        String upiId = trim(req.getParameter("upiId"));
        boolean valid = !gymName.isEmpty() && upiId.matches("[A-Za-z0-9._-]{2,}@[A-Za-z][A-Za-z0-9]*");
        boolean ok = valid && settingsDAO.saveSettings(gymName, upiId);
        resp.sendRedirect("settings?msg=" + (ok ? "settings_saved" : "settings_invalid"));
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
