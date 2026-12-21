package com.gymflow.model;

/** Gym-wide settings the owner controls (used for UPI fee payments). */
public class GymSettings {

    private String gymName;   // payee name shown in the member's UPI app
    private String upiId;     // e.g. yourgym@okhdfcbank - fees are paid to this ID

    public GymSettings() {
    }

    public GymSettings(String gymName, String upiId) {
        this.gymName = gymName;
        this.upiId = upiId;
    }

    /** True while the demo placeholder UPI ID is still in place. */
    public boolean isDemoUpi() {
        return upiId == null || "gymflow@upi".equalsIgnoreCase(upiId.trim());
    }

    public String getGymName() { return gymName; }
    public void setGymName(String gymName) { this.gymName = gymName; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
}
