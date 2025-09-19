package com.fitnestracker.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WorkoutPlanResponseDto extends BaseDto {
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long userId;

    public WorkoutPlanResponseDto() {}

    public WorkoutPlanResponseDto(Long id, String name, String description, LocalDate startDate, 
                                 LocalDate endDate, Long userId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        setId(id);
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.userId = userId;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
