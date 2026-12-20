package com.gymflow.servlet.admin;

import com.gymflow.dao.FeeDAO;
import com.gymflow.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Owner: record a fee payment (flips the fee to PAID and logs the payment). */
@WebServlet("/admin/payfee")
public class PayFeeServlet extends HttpServlet {

    private final FeeDAO feeDAO = new FeeDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int feeId = Integer.parseInt(req.getParameter("feeId"));
        String method = req.getParameter("method");
        User owner = (User) req.getSession().getAttribute("user");
        boolean ok = feeDAO.recordPayment(feeId, method, owner.getName());
        String back = req.getParameter("back");
        resp.sendRedirect(("alerts".equals(back) ? "alerts" : "fees") + "?msg=" + (ok ? "fee_paid" : "fee_pay_failed"));
    }
}
