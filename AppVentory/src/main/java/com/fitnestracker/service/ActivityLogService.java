package com.fitnestracker.service;

import com.fitnestracker.model.ActivityLog;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityLogService {
    ActivityLog create(Long workoutPlanId, ActivityLog log);
    ActivityLog update(Long id, ActivityLog log);
    void delete(Long id);
    ActivityLog getById(Long id);
    List<ActivityLog> getByWorkoutPlan(Long workoutPlanId);
    List<ActivityLog> getByWorkoutPlanBetween(Long workoutPlanId, LocalDateTime start, LocalDateTime end);
}


