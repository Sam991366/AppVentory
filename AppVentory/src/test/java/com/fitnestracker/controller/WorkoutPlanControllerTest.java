package com.fitnestracker.controller;

import com.fitnestracker.dto.WorkoutPlanRequestDto;
import com.fitnestracker.dto.WorkoutPlanResponseDto;
import com.fitnestracker.mapper.WorkoutPlanMapper;
import com.fitnestracker.model.User;
import com.fitnestracker.model.WorkoutPlan;
import com.fitnestracker.service.WorkoutPlanService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WorkoutPlanController.class)
class WorkoutPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorkoutPlanService workoutPlanService;

    @MockBean
    private WorkoutPlanMapper workoutPlanMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private WorkoutPlan testPlan;
    private WorkoutPlanRequestDto requestDto;
    private WorkoutPlanResponseDto responseDto;

    @BeforeEach
    void setup() {
        User user = new User();
        user.setId(1L);
        user.setUsername("john");

        testPlan = new WorkoutPlan();
        testPlan.setId(1L);
        testPlan.setName("Test Plan");
        testPlan.setDescription("Test Description");
        testPlan.setStartDate(LocalDate.now());
        testPlan.setEndDate(LocalDate.now().plusDays(30));
        testPlan.setUser(user);

        requestDto = new WorkoutPlanRequestDto();
        requestDto.setName("Test Plan");
        requestDto.setDescription("Test Description");
        requestDto.setStartDate(LocalDate.now());
        requestDto.setEndDate(LocalDate.now().plusDays(30));

        responseDto = new WorkoutPlanResponseDto();
        responseDto.setId(1L);
        responseDto.setName("Test Plan");
        responseDto.setDescription("Test Description");
        responseDto.setStartDate(LocalDate.now());
        responseDto.setEndDate(LocalDate.now().plusDays(30));
        responseDto.setUserId(1L);
    }

    @Test
    void createWorkoutPlan_returnsCreated() throws Exception {
        when(workoutPlanMapper.toEntity(requestDto)).thenReturn(testPlan);
        when(workoutPlanService.create(1L, testPlan)).thenReturn(testPlan);
        when(workoutPlanMapper.toResponseDto(testPlan)).thenReturn(responseDto);

        mockMvc.perform(post("/api/users/1/plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getWorkoutPlansByUser_returnsOk() throws Exception {
        when(workoutPlanService.getByUser(1L)).thenReturn(List.of(testPlan));
        when(workoutPlanMapper.toResponseDto(testPlan)).thenReturn(responseDto);

        mockMvc.perform(get("/api/users/1/plans").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getWorkoutPlanById_returnsOk() throws Exception {
        when(workoutPlanService.getById(1L)).thenReturn(testPlan);
        when(workoutPlanMapper.toResponseDto(testPlan)).thenReturn(responseDto);

        mockMvc.perform(get("/api/users/1/plans/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
