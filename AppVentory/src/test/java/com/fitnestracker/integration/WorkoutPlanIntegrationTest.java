package com.fitnestracker.integration;

import com.fitnestracker.dto.UserRequestDto;
import com.fitnestracker.dto.WorkoutPlanRequestDto;
import com.fitnestracker.dto.WorkoutPlanResponseDto;
import com.fitnestracker.model.User;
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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class WorkoutPlanIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private User testUser;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        
        userRepository.deleteAll();
        workoutPlanRepository.deleteAll();
        
        // Create test user
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("Password123!"));
        testUser.setRole("ROLE_USER");
        testUser = userRepository.save(testUser);
    }

    @Test
    @WithMockUser(roles = "USER")
    void createWorkoutPlan_returnsCreated() throws Exception {
        WorkoutPlanRequestDto planDto = new WorkoutPlanRequestDto();
        planDto.setName("Morning Workout");
        planDto.setDescription("Daily morning exercise routine");
        planDto.setStartDate(LocalDate.now());
        planDto.setEndDate(LocalDate.now().plusDays(30));

        mockMvc.perform(post("/api/users/{userId}/plans", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Morning Workout"))
                .andExpect(jsonPath("$.description").value("Daily morning exercise routine"))
                .andExpect(jsonPath("$.userId").value(testUser.getId()));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createWorkoutPlan_invalidData_returnsBadRequest() throws Exception {
        WorkoutPlanRequestDto planDto = new WorkoutPlanRequestDto();
        planDto.setName("ab"); // Too short
        planDto.setStartDate(LocalDate.now().minusDays(1)); // Past date
        planDto.setEndDate(LocalDate.now());

        mockMvc.perform(post("/api/users/{userId}/plans", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getWorkoutPlansByUser_returnsPlans() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/plans", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteWorkoutPlan_returnsNoContent() throws Exception {
        // First create a workout plan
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

        // Then delete it
        mockMvc.perform(delete("/api/users/{userId}/plans/{id}", testUser.getId(), createdPlan.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void createWorkoutPlan_withoutAuth_returnsUnauthorized() throws Exception {
        WorkoutPlanRequestDto planDto = new WorkoutPlanRequestDto();
        planDto.setName("Test Plan");
        planDto.setStartDate(LocalDate.now());
        planDto.setEndDate(LocalDate.now().plusDays(30));

        mockMvc.perform(post("/api/users/{userId}/plans", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planDto)))
                .andExpect(status().isUnauthorized());
    }
}
