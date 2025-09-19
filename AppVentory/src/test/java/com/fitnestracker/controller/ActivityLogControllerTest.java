package com.fitnestracker.controller;

import com.fitnestracker.dto.ActivityLogRequestDto;
import com.fitnestracker.dto.ActivityLogResponseDto;
import com.fitnestracker.mapper.ActivityLogMapper;
import com.fitnestracker.model.ActivityLog;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.service.ActivityLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ActivityLogController.class)
class ActivityLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ActivityLogService activityLogService;

    @MockBean
    private ActivityLogMapper activityLogMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private ActivityLog testLog;
    private ActivityLogRequestDto requestDto;
    private ActivityLogResponseDto responseDto;

    @BeforeEach
    void setup() {
        WorkoutPlan plan = new WorkoutPlan();
        plan.setId(1L);
        plan.setName("Test Plan");

        testLog = new ActivityLog();
        testLog.setId(1L);
        testLog.setActivityTime(LocalDateTime.now());
        testLog.setActivityType("RUNNING");
        testLog.setDurationMinutes(30);
        testLog.setCaloriesBurned(300);
        testLog.setWorkoutPlan(plan);

        requestDto = new ActivityLogRequestDto();
        requestDto.setActivityTime(LocalDateTime.now());
        requestDto.setActivityType("RUNNING");
        requestDto.setDurationMinutes(30);
        requestDto.setCaloriesBurned(300);

        responseDto = new ActivityLogResponseDto();
        responseDto.setId(1L);
        responseDto.setActivityTime(LocalDateTime.now());
        responseDto.setActivityType("RUNNING");
        responseDto.setDurationMinutes(30);
        responseDto.setCaloriesBurned(300);
        responseDto.setWorkoutPlanId(1L);
    }

    @Test
    void createActivityLog_returnsCreated() throws Exception {
        when(activityLogMapper.toEntity(requestDto)).thenReturn(testLog);
        when(activityLogService.create(1L, testLog)).thenReturn(testLog);
        when(activityLogMapper.toResponseDto(testLog)).thenReturn(responseDto);

        mockMvc.perform(post("/api/plans/1/logs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getActivityLogs_returnsOk() throws Exception {
        when(activityLogService.getByWorkoutPlan(1L)).thenReturn(List.of(testLog));
        when(activityLogMapper.toResponseDto(testLog)).thenReturn(responseDto);

        mockMvc.perform(get("/api/plans/1/logs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getActivityLogById_returnsOk() throws Exception {
        when(activityLogService.getById(1L)).thenReturn(testLog);
        when(activityLogMapper.toResponseDto(testLog)).thenReturn(responseDto);

        mockMvc.perform(get("/api/plans/1/logs/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
