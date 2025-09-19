package com.fitnestracker.service;

import com.fitnestracker.model.ActivityLog;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.repository.ActivityLogRepository;
import com.fitnestracker.repository.WorkoutPlanRepository;
import com.fitnestracker.service.impl.ActivityLogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ActivityLogServiceImplTest {

    private ActivityLogRepository activityLogRepository;
    private WorkoutPlanRepository workoutPlanRepository;
    private ActivityLogService activityLogService;

    @BeforeEach
    void setup() {
        activityLogRepository = Mockito.mock(ActivityLogRepository.class);
        workoutPlanRepository = Mockito.mock(WorkoutPlanRepository.class);
        activityLogService = new ActivityLogServiceImpl(activityLogRepository, workoutPlanRepository);
    }

    @Test
    void create_assignsWorkoutPlan_andSaves() {
        Long planId = 1L;
        WorkoutPlan plan = new WorkoutPlan();
        plan.setId(planId);
        plan.setName("Test Plan");

        ActivityLog log = new ActivityLog();
        log.setActivityType("RUNNING");
        log.setDurationMinutes(30);
        log.setCaloriesBurned(300);

        when(workoutPlanRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(activityLogRepository.save(ArgumentMatchers.any(ActivityLog.class))).thenAnswer(i -> i.getArgument(0));

        ActivityLog created = activityLogService.create(planId, log);
        
        assertEquals(plan, created.getWorkoutPlan());
        verify(activityLogRepository).save(log);
    }

    @Test
    void create_workoutPlanNotFound_throws() {
        Long planId = 1L;
        ActivityLog log = new ActivityLog();
        
        when(workoutPlanRepository.findById(planId)).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> activityLogService.create(planId, log));
    }

    @Test
    void getById_notFound_throws() {
        when(activityLogRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> activityLogService.getById(1L));
    }

    @Test
    void getByWorkoutPlan_returnsLogs() {
        Long planId = 1L;
        List<ActivityLog> logs = List.of(new ActivityLog(), new ActivityLog());
        
        when(activityLogRepository.findByWorkoutPlanId(planId)).thenReturn(logs);
        
        List<ActivityLog> result = activityLogService.getByWorkoutPlan(planId);
        assertEquals(2, result.size());
    }

    @Test
    void getByWorkoutPlanBetween_returnsFilteredLogs() {
        Long planId = 1L;
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();
        List<ActivityLog> logs = List.of(new ActivityLog());
        
        when(activityLogRepository.findByWorkoutPlanIdAndActivityTimeBetween(planId, start, end)).thenReturn(logs);
        
        List<ActivityLog> result = activityLogService.getByWorkoutPlanBetween(planId, start, end);
        assertEquals(1, result.size());
    }
}
