package com.fitnestracker.service;

import com.fitnestracker.model.WorkoutPlan;

import java.util.List;

public interface WorkoutPlanService {
    WorkoutPlan create(Long userId, WorkoutPlan workoutPlan);
    WorkoutPlan update(Long id, WorkoutPlan workoutPlan);
    void delete(Long id);
    WorkoutPlan getById(Long id);
    List<WorkoutPlan> getByUser(Long userId);
}


