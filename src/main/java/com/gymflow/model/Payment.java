package com.gymflow.model;

import java.sql.Date;

public class Payment {

    private int id;
    private int feeId;
    private int memberId;
    private String memberName;
    private double amount;
    private Date paymentDate;
    private String method;      // Cash / UPI / Card
    private String recordedBy;  // name of the owner/trainer who took the payment

    public Payment() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFeeId() { return feeId; }
    public void setFeeId(int feeId) { this.feeId = feeId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getRecordedBy() { return recordedBy; }
    public void setRecordedBy(String recordedBy) { this.recordedBy = recordedBy; }
}
