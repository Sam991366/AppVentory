package com.fitnestracker.service.impl;

import com.fitnestracker.model.User;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.repository.UserRepository;
import com.fitnestracker.repository.WorkoutPlanRepository;
import com.fitnestracker.service.WorkoutPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkoutPlanServiceImpl implements WorkoutPlanService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final UserRepository userRepository;

    public WorkoutPlanServiceImpl(WorkoutPlanRepository workoutPlanRepository, UserRepository userRepository) {
        this.workoutPlanRepository = workoutPlanRepository;
        this.userRepository = userRepository;
    }

    @Override
    public WorkoutPlan create(Long userId, WorkoutPlan workoutPlan) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        workoutPlan.setUser(user);
        return workoutPlanRepository.save(workoutPlan);
    }

    @Override
    public WorkoutPlan update(Long id, WorkoutPlan updated) {
        WorkoutPlan existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        return workoutPlanRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        workoutPlanRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutPlan getById(Long id) {
        return workoutPlanRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Workout plan not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getByUser(Long userId) {
        return workoutPlanRepository.findByUserId(userId);
    }
}


