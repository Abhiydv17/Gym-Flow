package com.gymflow.servlet.admin;

import com.gymflow.dao.FeeDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: the fee desk - full fee schedule plus payment history. */
@WebServlet("/admin/fees")
public class FeesServlet extends HttpServlet {

    private final FeeDAO feeDAO = new FeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("fees", feeDAO.getAllFees());
        req.setAttribute("payments", feeDAO.getAllPayments());
        req.setAttribute("pendingVerifications", feeDAO.getPendingVerifications());
        req.getRequestDispatcher("/admin/fees.jsp").forward(req, resp);
    }
}
