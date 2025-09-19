package com.fitnestracker.service;

import com.fitnestracker.model.User;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.repository.UserRepository;
import com.fitnestracker.repository.WorkoutPlanRepository;
import com.fitnestracker.service.impl.WorkoutPlanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WorkoutPlanServiceImplTest {

    private WorkoutPlanRepository workoutPlanRepository;
    private UserRepository userRepository;
    private WorkoutPlanService workoutPlanService;

    @BeforeEach
    void setup() {
        workoutPlanRepository = Mockito.mock(WorkoutPlanRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        workoutPlanService = new WorkoutPlanServiceImpl(workoutPlanRepository, userRepository);
    }

    @Test
    void create_assignsUser_andSaves() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setUsername("john");

        WorkoutPlan plan = new WorkoutPlan();
        plan.setName("Test Plan");
        plan.setStartDate(LocalDate.now());
        plan.setEndDate(LocalDate.now().plusDays(30));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workoutPlanRepository.save(ArgumentMatchers.any(WorkoutPlan.class))).thenAnswer(i -> i.getArgument(0));

        WorkoutPlan created = workoutPlanService.create(userId, plan);
        
        assertEquals(user, created.getUser());
        verify(workoutPlanRepository).save(plan);
    }

    @Test
    void create_userNotFound_throws() {
        Long userId = 1L;
        WorkoutPlan plan = new WorkoutPlan();
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> workoutPlanService.create(userId, plan));
    }

    @Test
    void getById_notFound_throws() {
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> workoutPlanService.getById(1L));
    }

    @Test
    void getByUser_returnsPlans() {
        Long userId = 1L;
        List<WorkoutPlan> plans = List.of(new WorkoutPlan(), new WorkoutPlan());
        
        when(workoutPlanRepository.findByUserId(userId)).thenReturn(plans);
        
        List<WorkoutPlan> result = workoutPlanService.getByUser(userId);
        assertEquals(2, result.size());
    }
}
