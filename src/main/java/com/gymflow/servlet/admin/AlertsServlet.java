package com.gymflow.servlet.admin;

import com.gymflow.dao.FeeDAO;
import com.gymflow.dao.MembershipDAO;
import com.gymflow.model.Alert;
import com.gymflow.model.FeeSchedule;
import com.gymflow.model.Membership;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * AUTOMATION: the Alerts page is generated live from the data -
 *   - fees already overdue
 *   - fees due within the next 3 days
 *   - memberships in their last 5 days before expiry
 * Every alert carries a ready-made WhatsApp link (wa.me) with the
 * reminder message pre-filled, so the owner reminds a member in 1 click.
 */
@WebServlet("/admin/alerts")
public class AlertsServlet extends HttpServlet {

    private final FeeDAO feeDAO = new FeeDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Alert> alerts = new ArrayList<>();

        for (FeeSchedule f : feeDAO.getOverdueFees()) {
            String msg = "Hi " + f.getMemberName() + ", this is a reminder from GymFlow. "
                    + "Your gym fee of Rs. " + trimAmount(f.getAmount()) + " was due on " + f.getDueDate()
                    + " and is now overdue. Please pay at the gym or via UPI to continue your workouts. Thank you!";
            alerts.add(new Alert("OVERDUE FEE", f.getMemberName(), f.getMemberPhone(),
                    "Fee of ₹" + f.getAmount() + " was due on " + f.getDueDate(), waLink(f.getMemberPhone(), msg)));
        }

        for (FeeSchedule f : feeDAO.getFeesDueWithin(3)) {
            String msg = "Hi " + f.getMemberName() + ", this is a friendly reminder from GymFlow. "
                    + "Your gym fee of Rs. " + trimAmount(f.getAmount()) + " is due on " + f.getDueDate()
                    + ". Please pay on time to keep your membership active. Thank you!";
            alerts.add(new Alert("FEE DUE SOON", f.getMemberName(), f.getMemberPhone(),
                    "Fee of ₹" + f.getAmount() + " due on " + f.getDueDate(), waLink(f.getMemberPhone(), msg)));
        }

        for (Membership m : membershipDAO.getExpiringWithin(5)) {
            String phone = phoneOf(m.getMemberId());
            String msg = "Hi " + m.getMemberName() + ", your GymFlow membership (" + m.getPlanName()
                    + ") expires on " + m.getEndDate() + ". Renew soon so your workouts don't stop. "
                    + "Visit the gym desk to renew. Thank you!";
            alerts.add(new Alert("MEMBERSHIP EXPIRING", m.getMemberName(), phone,
                    m.getPlanName() + " expires on " + m.getEndDate() + " (" + m.getDaysLeft() + " days left)",
                    waLink(phone, msg)));
        }

        req.setAttribute("alerts", alerts);
        req.setAttribute("pendingVerifications", feeDAO.getPendingVerifications());
        req.getRequestDispatcher("/admin/alerts.jsp").forward(req, resp);
    }

    private String phoneOf(int memberId) {
        com.gymflow.model.User u = new com.gymflow.dao.UserDAO().getById(memberId);
        return u == null ? "" : u.getPhone();
    }

    /** Builds a wa.me link. Indian numbers get the 91 country code if missing. */
    private String waLink(String phone, String message) {
        if (phone == null) phone = "";
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 10) digits = "91" + digits;
        return "https://wa.me/" + digits + "?text=" + URLEncoder.encode(message, StandardCharsets.UTF_8);
    }

    private String trimAmount(double amount) {
        return amount == Math.floor(amount) ? String.valueOf((long) amount) : String.valueOf(amount);
    }
}
