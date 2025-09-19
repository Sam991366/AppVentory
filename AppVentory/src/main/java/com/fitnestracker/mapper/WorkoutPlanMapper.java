package com.fitnestracker.mapper;

import com.fitnestracker.dto.WorkoutPlanRequestDto;
import com.fitnestracker.dto.WorkoutPlanResponseDto;
import com.fitnestracker.model.WorkoutPlan;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class WorkoutPlanMapper {

    public WorkoutPlan toEntity(WorkoutPlanRequestDto dto) {
        WorkoutPlan plan = new WorkoutPlan();
        plan.setName(dto.getName());
        plan.setDescription(dto.getDescription());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        return plan;
    }

    public WorkoutPlanResponseDto toResponseDto(WorkoutPlan plan) {
        return new WorkoutPlanResponseDto(
            plan.getId(),
            plan.getName(),
            plan.getDescription(),
            plan.getStartDate(),
            plan.getEndDate(),
            plan.getUser() != null ? plan.getUser().getId() : null,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }

    public void updateEntityFromDto(WorkoutPlan plan, WorkoutPlanRequestDto dto) {
        plan.setName(dto.getName());
        plan.setDescription(dto.getDescription());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
    }
}
