package com.gymflow.model;

public class User {

    private int id;
    private String name;
    private String email;
    private String password; // SHA-256 hash
    private String phone;
    private String role;     // OWNER, TRAINER or MEMBER
    private String goal;     // members only: Weight Loss / Weight Gain / Muscle Gain / Maintenance

    public User() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public boolean isOwner() { return "OWNER".equalsIgnoreCase(role); }
    public boolean isTrainer() { return "TRAINER".equalsIgnoreCase(role); }
    public boolean isMember() { return "MEMBER".equalsIgnoreCase(role); }
}
