package com.fitnestracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public class ActivityLogRequestDto {
    
    @NotNull(message = "Activity time is required")
    private LocalDateTime activityTime;

    @NotBlank(message = "Activity type is required")
    @Pattern(regexp = "^(RUNNING|CYCLING|WEIGHT_LIFTING|SWIMMING|WALKING|YOGA|CARDIO|STRENGTH_TRAINING)$", 
             message = "Activity type must be one of: RUNNING, CYCLING, WEIGHT_LIFTING, SWIMMING, WALKING, YOGA, CARDIO, STRENGTH_TRAINING")
    private String activityType;

    @Min(value = 1, message = "Duration must be at least 1 minute")
    private int durationMinutes;

    @Min(value = 0, message = "Calories burned cannot be negative")
    private int caloriesBurned;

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
}
