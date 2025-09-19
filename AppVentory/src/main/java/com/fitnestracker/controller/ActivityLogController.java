package com.fitnestracker.controller;

import com.fitnestracker.dto.ActivityLogRequestDto;
import com.fitnestracker.dto.ActivityLogResponseDto;
import com.fitnestracker.mapper.ActivityLogMapper;
import com.fitnestracker.service.ActivityLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/plans/{planId}/logs")
@Tag(name = "Activity Log Management", description = "APIs for managing activity logs")
@SecurityRequirement(name = "bearerAuth")
public class ActivityLogController {

    private final ActivityLogService activityLogService;
    private final ActivityLogMapper activityLogMapper;

    public ActivityLogController(ActivityLogService activityLogService, ActivityLogMapper activityLogMapper) {
        this.activityLogService = activityLogService;
        this.activityLogMapper = activityLogMapper;
    }

    @PostMapping
    @Operation(summary = "Create a new activity log", description = "Creates a new activity log for a workout plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Activity log created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<ActivityLogResponseDto> create(
            @Parameter(description = "Workout plan ID") @PathVariable("planId") Long planId, 
            @Valid @RequestBody ActivityLogRequestDto logDto) {
        var log = activityLogMapper.toEntity(logDto);
        var created = activityLogService.create(planId, log);
        return ResponseEntity.status(HttpStatus.CREATED).body(activityLogMapper.toResponseDto(created));
    }

    @GetMapping
    @Operation(summary = "Get activity logs", description = "Retrieves activity logs for a workout plan, optionally filtered by date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<List<ActivityLogResponseDto>> list(
            @Parameter(description = "Workout plan ID") @PathVariable("planId") Long planId,
            @Parameter(description = "Start date for filtering") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(description = "End date for filtering") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        List<com.fitnestracker.model.ActivityLog> logs;
        if (start != null && end != null) {
            logs = activityLogService.getByWorkoutPlanBetween(planId, start, end);
        } else {
            logs = activityLogService.getByWorkoutPlan(planId);
        }
        
        var responseDtos = logs.stream()
                .map(activityLogMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get activity log by ID", description = "Retrieves a specific activity log by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Activity log retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Activity log not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ActivityLogResponseDto> get(@Parameter(description = "Activity log ID") @PathVariable Long id) {
        var log = activityLogService.getById(id);
        return ResponseEntity.ok(activityLogMapper.toResponseDto(log));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update activity log", description = "Updates an existing activity log")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Activity log updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Activity log not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ActivityLogResponseDto> update(
            @Parameter(description = "Activity log ID") @PathVariable Long id, 
            @Valid @RequestBody ActivityLogRequestDto logDto) {
        var log = activityLogService.getById(id);
        activityLogMapper.updateEntityFromDto(log, logDto);
        var updated = activityLogService.update(id, log);
        return ResponseEntity.ok(activityLogMapper.toResponseDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete activity log", description = "Deletes an activity log by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Activity log deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Activity log not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User or Admin role required")
    })
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> delete(@Parameter(description = "Activity log ID") @PathVariable Long id) {
        activityLogService.delete(id);
        return ResponseEntity.noContent().build();
    }
}


