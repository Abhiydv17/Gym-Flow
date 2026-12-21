package com.gymflow.servlet.member;

import com.gymflow.dao.FeeDAO;
import com.gymflow.dao.SettingsDAO;
import com.gymflow.model.FeeSchedule;
import com.gymflow.model.GymSettings;
import com.gymflow.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Member: pay a fee via UPI from their own dashboard.
 * GET  shows the QR code + tappable UPI link for one of their PENDING fees.
 * POST ("I have paid") only claims the payment - the fee moves to
 * VERIFY_PENDING and the owner approves it after checking their UPI
 * account. A member can never mark their own fee PAID.
 * Protected by MemberFilter (/member/*) plus an ownership check here.
 */
@WebServlet("/member/payfee")
public class PayFeeServlet extends HttpServlet {

    private final FeeDAO feeDAO = new FeeDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User member = (User) req.getSession().getAttribute("user");
        FeeSchedule fee = ownFee(req, member);
        if (fee == null || "PAID".equals(fee.getStatus())) {
            resp.sendRedirect("home?msg=pay_unavailable");
            return;
        }
        GymSettings settings = settingsDAO.getSettings();
        req.setAttribute("fee", fee);
        req.setAttribute("settings", settings);
        req.setAttribute("upiLink", upiLink(settings, fee));
        req.getRequestDispatcher("/member/pay.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = (User) req.getSession().getAttribute("user");
        FeeSchedule fee = ownFee(req, member);
        boolean ok = fee != null && feeDAO.claimUpiPayment(fee.getId(), member.getId());
        resp.sendRedirect("home?msg=" + (ok ? "payment_claimed" : "payment_claim_failed"));
    }

    /** The requested fee, only if it belongs to the logged-in member. */
    private FeeSchedule ownFee(HttpServletRequest req, User member) {
        try {
            int feeId = Integer.parseInt(req.getParameter("feeId"));
            FeeSchedule fee = feeDAO.getFeeById(feeId);
            return (fee != null && fee.getMemberId() == member.getId()) ? fee : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Standard UPI deep link: upi://pay?pa=<upiId>&pn=<payee>&am=<amount>&cu=INR&tn=<note> */
    private String upiLink(GymSettings settings, FeeSchedule fee) {
        return "upi://pay?pa=" + enc(settings.getUpiId())
                + "&pn=" + enc(settings.getGymName())
                + "&am=" + String.format(Locale.US, "%.2f", fee.getAmount())
                + "&cu=INR"
                + "&tn=" + enc("GymFlow Fee #" + fee.getId());
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value.trim(), StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
