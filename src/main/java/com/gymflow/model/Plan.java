package com.gymflow.model;

public class Plan {

    private int id;
    private String name;
    private int durationMonths;
    private double price;
    private String description;

    public Plan() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    /** Price split into equal monthly dues. */
    public double getMonthlyFee() {
        if (durationMonths <= 0) return price;
        return Math.round((price / durationMonths) * 100.0) / 100.0;
    }
}
