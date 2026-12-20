package com.gymflow.model;

/**
 * A ready-made workout + diet plan for one fitness goal.
 * AUTOMATION: a trainer can assign the matching template to a member
 * with a single click instead of typing a plan from scratch.
 */
public class PlanTemplate {

    private int id;
    private String goal;           // Weight Loss / Weight Gain / Muscle Gain / Maintenance
    private String workoutTitle;
    private String workoutDetails;
    private String dietTitle;
    private String dietDetails;

    public PlanTemplate() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public String getWorkoutTitle() { return workoutTitle; }
    public void setWorkoutTitle(String workoutTitle) { this.workoutTitle = workoutTitle; }

    public String getWorkoutDetails() { return workoutDetails; }
    public void setWorkoutDetails(String workoutDetails) { this.workoutDetails = workoutDetails; }

    public String getDietTitle() { return dietTitle; }
    public void setDietTitle(String dietTitle) { this.dietTitle = dietTitle; }

    public String getDietDetails() { return dietDetails; }
    public void setDietDetails(String dietDetails) { this.dietDetails = dietDetails; }
}
