package com.gymflow.model;

/**
 * One row on the owner's Alerts page. The WhatsApp URL is pre-built
 * (wa.me link with the reminder message already filled in), so the
 * owner sends a reminder with a single click.
 */
public class Alert {

    private String category;     // OVERDUE FEE / FEE DUE SOON / MEMBERSHIP EXPIRING
    private String memberName;
    private String phone;
    private String detail;       // human-readable line, e.g. "Fee of ₹1000 due on 2026-11-20"
    private String whatsappUrl;  // ready-to-click reminder link

    public Alert() {
    }

    public Alert(String category, String memberName, String phone, String detail, String whatsappUrl) {
        this.category = category;
        this.memberName = memberName;
        this.phone = phone;
        this.detail = detail;
        this.whatsappUrl = whatsappUrl;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getWhatsappUrl() { return whatsappUrl; }
    public void setWhatsappUrl(String whatsappUrl) { this.whatsappUrl = whatsappUrl; }
}
