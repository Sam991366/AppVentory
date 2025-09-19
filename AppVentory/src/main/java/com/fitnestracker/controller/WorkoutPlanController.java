package com.fitnestracker.controller;

import com.fitnestracker.dto.WorkoutPlanRequestDto;
import com.fitnestracker.dto.WorkoutPlanResponseDto;
import com.fitnestracker.mapper.WorkoutPlanMapper;
import com.fitnestracker.service.WorkoutPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users/{userId}/plans")
@Tag(name = "Workout Plan Management", description = "APIs for managing workout plans")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutPlanController {

    private final WorkoutPlanService workoutPlanService;
    private final WorkoutPlanMapper workoutPlanMapper;

    public WorkoutPlanController(WorkoutPlanService workoutPlanService, WorkoutPlanMapper workoutPlanMapper) {
        this.workoutPlanService = workoutPlanService;
        this.workoutPlanMapper = workoutPlanMapper;
    }

    @PostMapping
    @Operation(summary = "Create a new workout plan", description = "Creates a new workout plan for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Workout plan created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<WorkoutPlanResponseDto> create(
            @Parameter(description = "User ID") @PathVariable Long userId, 
            @Valid @RequestBody WorkoutPlanRequestDto planDto) {
        var plan = workoutPlanMapper.toEntity(planDto);
        var created = workoutPlanService.create(userId, plan);
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutPlanMapper.toResponseDto(created));
    }

    @GetMapping
    @Operation(summary = "Get workout plans by user", description = "Retrieves all workout plans for a specific user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<WorkoutPlanResponseDto>> getByUser(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        var plans = workoutPlanService.getByUser(userId).stream()
                .map(workoutPlanMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get workout plan by ID", description = "Retrieves a specific workout plan by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workout plan retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Workout plan not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<WorkoutPlanResponseDto> get(@Parameter(description = "Workout plan ID") @PathVariable Long id) {
        var plan = workoutPlanService.getById(id);
        return ResponseEntity.ok(workoutPlanMapper.toResponseDto(plan));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update workout plan", description = "Updates an existing workout plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workout plan updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Workout plan not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<WorkoutPlanResponseDto> update(
            @Parameter(description = "Workout plan ID") @PathVariable Long id, 
            @Valid @RequestBody WorkoutPlanRequestDto planDto) {
        var plan = workoutPlanService.getById(id);
        workoutPlanMapper.updateEntityFromDto(plan, planDto);
        var updated = workoutPlanService.update(id, plan);
        return ResponseEntity.ok(workoutPlanMapper.toResponseDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete workout plan", description = "Deletes a workout plan by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Workout plan deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Workout plan not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User or Admin role required")
    })
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> delete(@Parameter(description = "Workout plan ID") @PathVariable Long id) {
        workoutPlanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}


