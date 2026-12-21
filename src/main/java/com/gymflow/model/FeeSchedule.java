package com.gymflow.model;

import java.sql.Date;

public class FeeSchedule {

    private int id;
    private int membershipId;
    private int memberId;
    private String memberName;
    private String memberPhone;
    private Date dueDate;
    private double amount;
    private String status;   // PENDING, VERIFY_PENDING (member paid via UPI, owner to verify) or PAID
    private Date paidDate;

    public FeeSchedule() {
    }

    /** True when the fee is still unpaid and its due date has passed. */
    public boolean isOverdue() {
        return "PENDING".equals(status) && dueDate != null
                && dueDate.toLocalDate().isBefore(java.time.LocalDate.now());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMembershipId() { return membershipId; }
    public void setMembershipId(int membershipId) { this.membershipId = membershipId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMemberPhone() { return memberPhone; }
    public void setMemberPhone(String memberPhone) { this.memberPhone = memberPhone; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getPaidDate() { return paidDate; }
    public void setPaidDate(Date paidDate) { this.paidDate = paidDate; }
}
