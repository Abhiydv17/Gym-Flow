package com.gymflow.servlet.admin;

import com.gymflow.dao.FeeDAO;
import com.gymflow.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Owner: verify a member's claimed UPI payment.
 * Approve -> fee PAID + UPI payment record. Reject -> fee back to PENDING.
 * Protected by AdminFilter (/admin/* - OWNER only).
 */
@WebServlet("/admin/verifyfee")
public class VerifyFeeServlet extends HttpServlet {

    private final FeeDAO feeDAO = new FeeDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int feeId = Integer.parseInt(req.getParameter("feeId"));
        String action = req.getParameter("action");
        User owner = (User) req.getSession().getAttribute("user");

        boolean ok;
        String msg;
        if ("approve".equals(action)) {
            ok = feeDAO.approveUpiPayment(feeId, owner.getName());
            msg = ok ? "upi_approved" : "upi_verify_failed";
        } else {
            ok = feeDAO.rejectUpiPayment(feeId);
            msg = ok ? "upi_rejected" : "upi_verify_failed";
        }
        String back = req.getParameter("back");
        resp.sendRedirect(("alerts".equals(back) ? "alerts" : "fees") + "?msg=" + msg);
    }
}
