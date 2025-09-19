package com.fitnestracker.dto;

import java.time.LocalDateTime;

public class ActivityLogResponseDto extends BaseDto {
    private LocalDateTime activityTime;
    private String activityType;
    private int durationMinutes;
    private int caloriesBurned;
    private Long workoutPlanId;

    public ActivityLogResponseDto() {}

    public ActivityLogResponseDto(Long id, LocalDateTime activityTime, String activityType, 
                                 int durationMinutes, int caloriesBurned, Long workoutPlanId,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        setId(id);
        this.activityTime = activityTime;
        this.activityType = activityType;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.workoutPlanId = workoutPlanId;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
    }

    public LocalDateTime getActivityTime() {
        return activityTime;
    }

    public void setActivityTime(LocalDateTime activityTime) {
        this.activityTime = activityTime;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(int caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
    }

    public Long getWorkoutPlanId() {
        return workoutPlanId;
    }

    public void setWorkoutPlanId(Long workoutPlanId) {
        this.workoutPlanId = workoutPlanId;
    }
}
