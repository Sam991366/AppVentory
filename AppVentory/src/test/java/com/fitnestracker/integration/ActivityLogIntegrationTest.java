package com.fitnestracker.integration;

import com.fitnestracker.dto.ActivityLogRequestDto;
import com.fitnestracker.dto.ActivityLogResponseDto;
import com.fitnestracker.dto.WorkoutPlanRequestDto;
import com.fitnestracker.dto.WorkoutPlanResponseDto;
import com.fitnestracker.model.User;
import com.fitnestracker.repository.ActivityLogRepository;
import com.fitnestracker.repository.UserRepository;
import com.fitnestracker.repository.WorkoutPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class ActivityLogIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private User testUser;
    private Long workoutPlanId;

    @BeforeEach
    void setup() throws Exception {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        
        userRepository.deleteAll();
        workoutPlanRepository.deleteAll();
        activityLogRepository.deleteAll();
        
        // Create test user
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("Password123!"));
        testUser.setRole("ROLE_USER");
        testUser = userRepository.save(testUser);

        // Create test workout plan
        WorkoutPlanRequestDto planDto = new WorkoutPlanRequestDto();
        planDto.setName("Test Plan");
        planDto.setStartDate(LocalDate.now());
        planDto.setEndDate(LocalDate.now().plusDays(30));

        String response = mockMvc.perform(post("/api/users/{userId}/plans", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        WorkoutPlanResponseDto createdPlan = objectMapper.readValue(response, WorkoutPlanResponseDto.class);
        workoutPlanId = createdPlan.getId();
    }

    @Test
    @WithMockUser(roles = "USER")
    void createActivityLog_returnsCreated() throws Exception {
        ActivityLogRequestDto logDto = new ActivityLogRequestDto();
        logDto.setActivityTime(LocalDateTime.now());
        logDto.setActivityType("RUNNING");
        logDto.setDurationMinutes(30);
        logDto.setCaloriesBurned(300);

        mockMvc.perform(post("/api/plans/{planId}/logs", workoutPlanId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activityType").value("RUNNING"))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.caloriesBurned").value(300))
                .andExpect(jsonPath("$.workoutPlanId").value(workoutPlanId));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createActivityLog_invalidData_returnsBadRequest() throws Exception {
        ActivityLogRequestDto logDto = new ActivityLogRequestDto();
        logDto.setActivityTime(LocalDateTime.now());
        logDto.setActivityType("INVALID_TYPE"); // Invalid activity type
        logDto.setDurationMinutes(0); // Invalid duration
        logDto.setCaloriesBurned(-1); // Invalid calories

        mockMvc.perform(post("/api/plans/{planId}/logs", workoutPlanId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getActivityLogs_returnsLogs() throws Exception {
        mockMvc.perform(get("/api/plans/{planId}/logs", workoutPlanId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getActivityLogs_withDateRange_returnsFilteredLogs() throws Exception {
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(1);

        mockMvc.perform(get("/api/plans/{planId}/logs", workoutPlanId)
                .param("start", start.toString())
                .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteActivityLog_returnsNoContent() throws Exception {
        // First create an activity log
        ActivityLogRequestDto logDto = new ActivityLogRequestDto();
        logDto.setActivityTime(LocalDateTime.now());
        logDto.setActivityType("RUNNING");
        logDto.setDurationMinutes(30);
        logDto.setCaloriesBurned(300);

        String response = mockMvc.perform(post("/api/plans/{planId}/logs", workoutPlanId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ActivityLogResponseDto createdLog = objectMapper.readValue(response, ActivityLogResponseDto.class);

        // Then delete it
        mockMvc.perform(delete("/api/plans/{planId}/logs/{id}", workoutPlanId, createdLog.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void createActivityLog_withoutAuth_returnsUnauthorized() throws Exception {
        ActivityLogRequestDto logDto = new ActivityLogRequestDto();
        logDto.setActivityTime(LocalDateTime.now());
        logDto.setActivityType("RUNNING");
        logDto.setDurationMinutes(30);
        logDto.setCaloriesBurned(300);

        mockMvc.perform(post("/api/plans/{planId}/logs", workoutPlanId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logDto)))
                .andExpect(status().isUnauthorized());
    }
}
