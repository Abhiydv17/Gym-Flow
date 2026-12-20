package com.gymflow.model;

import java.sql.Timestamp;

/**
 * A workout plan or a diet plan assigned to a member by a trainer.
 * (Both kinds share the same shape, so one model + one table pattern is reused.)
 */
public class AssignedPlan {

    private int id;
    private int memberId;
    private String memberName;
    private Integer trainerId;
    private String trainerName;
    private String title;
    private String details;
    private Timestamp createdAt;

    public AssignedPlan() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public Integer getTrainerId() { return trainerId; }
    public void setTrainerId(Integer trainerId) { this.trainerId = trainerId; }

    public String getTrainerName() { return trainerName; }
    public void setTrainerName(String trainerName) { this.trainerName = trainerName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
