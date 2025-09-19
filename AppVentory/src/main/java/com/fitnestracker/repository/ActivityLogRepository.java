package com.fitnestracker.repository;

import com.fitnestracker.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByWorkoutPlanId(Long workoutPlanId);
    List<ActivityLog> findByWorkoutPlanIdAndActivityTimeBetween(Long workoutPlanId, LocalDateTime start, LocalDateTime end);
}


