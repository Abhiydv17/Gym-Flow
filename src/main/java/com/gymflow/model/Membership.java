package com.gymflow.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Membership {

    private int id;
    private int memberId;
    private String memberName;
    private int planId;
    private String planName;
    private Date startDate;
    private Date endDate;
    private Integer trainerId;   // nullable
    private String trainerName;  // nullable

    public Membership() {
    }

    /**
     * AUTOMATION: membership status is computed from the dates every time -
     * it is never stored or set by hand.
     *   end date in the past            -> EXPIRED
     *   end date within the next 7 days -> EXPIRING SOON
     *   otherwise                       -> ACTIVE
     */
    public String getStatus() {
        if (endDate == null) return "EXPIRED";
        LocalDate today = LocalDate.now();
        LocalDate end = endDate.toLocalDate();
        if (end.isBefore(today)) return "EXPIRED";
        if (ChronoUnit.DAYS.between(today, end) <= 7) return "EXPIRING SOON";
        return "ACTIVE";
    }

    /** Days left until the membership ends (negative if already expired). */
    public long getDaysLeft() {
        if (endDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), endDate.toLocalDate());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public Integer getTrainerId() { return trainerId; }
    public void setTrainerId(Integer trainerId) { this.trainerId = trainerId; }

    public String getTrainerName() { return trainerName; }
    public void setTrainerName(String trainerName) { this.trainerName = trainerName; }
}
