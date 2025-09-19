package com.fitnestracker.service.impl;

import com.fitnestracker.model.ActivityLog;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.repository.ActivityLogRepository;
import com.fitnestracker.repository.WorkoutPlanRepository;
import com.fitnestracker.service.ActivityLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final WorkoutPlanRepository workoutPlanRepository;

    public ActivityLogServiceImpl(ActivityLogRepository activityLogRepository, WorkoutPlanRepository workoutPlanRepository) {
        this.activityLogRepository = activityLogRepository;
        this.workoutPlanRepository = workoutPlanRepository;
    }

    
    @Override
    public ActivityLog create(Long workoutPlanId, ActivityLog log) {
        WorkoutPlan plan = workoutPlanRepository.findById(workoutPlanId).orElseThrow(() -> new IllegalArgumentException("Workout plan not found"));
        log.setWorkoutPlan(plan);
        return activityLogRepository.save(log);
    }

    @Override
    public ActivityLog update(Long id, ActivityLog updated) {
        ActivityLog existing = getById(id);
        existing.setActivityTime(updated.getActivityTime());
        existing.setActivityType(updated.getActivityType());
        existing.setDurationMinutes(updated.getDurationMinutes());
        existing.setCaloriesBurned(updated.getCaloriesBurned());
        return activityLogRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        activityLogRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ActivityLog getById(Long id) {
        return activityLogRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Activity log not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLog> getByWorkoutPlan(Long workoutPlanId) {
        return activityLogRepository.findByWorkoutPlanId(workoutPlanId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLog> getByWorkoutPlanBetween(Long workoutPlanId, LocalDateTime start, LocalDateTime end) {
        return activityLogRepository.findByWorkoutPlanIdAndActivityTimeBetween(workoutPlanId, start, end);
    }
}


