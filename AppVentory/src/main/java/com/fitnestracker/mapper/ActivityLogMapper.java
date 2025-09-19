package com.fitnestracker.mapper;

import com.fitnestracker.dto.ActivityLogRequestDto;
import com.fitnestracker.dto.ActivityLogResponseDto;
import com.fitnestracker.model.ActivityLog;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ActivityLogMapper {

    public ActivityLog toEntity(ActivityLogRequestDto dto) {
        ActivityLog log = new ActivityLog();
        log.setActivityTime(dto.getActivityTime());
        log.setActivityType(dto.getActivityType());
        log.setDurationMinutes(dto.getDurationMinutes());
        log.setCaloriesBurned(dto.getCaloriesBurned());
        return log;
    }

    public ActivityLogResponseDto toResponseDto(ActivityLog log) {
        return new ActivityLogResponseDto(
            log.getId(),
            log.getActivityTime(),
            log.getActivityType(),
            log.getDurationMinutes(),
            log.getCaloriesBurned(),
            log.getWorkoutPlan() != null ? log.getWorkoutPlan().getId() : null,
            LocalDateTime.now(), 
            LocalDateTime.now()
        );
    }

    public void updateEntityFromDto(ActivityLog log, ActivityLogRequestDto dto) {
        log.setActivityTime(dto.getActivityTime());
        log.setActivityType(dto.getActivityType());
        log.setDurationMinutes(dto.getDurationMinutes());
        log.setCaloriesBurned(dto.getCaloriesBurned());
    }
}
