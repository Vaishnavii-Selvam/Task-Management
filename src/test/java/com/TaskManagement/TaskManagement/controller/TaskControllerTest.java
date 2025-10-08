package com.TaskManagement.TaskManagement.controller;

import com.TaskManagement.TaskManagement.dto.TaskRequestDto;
import com.TaskManagement.TaskManagement.dto.TaskResponseDto;
import com.TaskManagement.TaskManagement.enums.Priority;
import com.TaskManagement.TaskManagement.enums.TaskStatus;
import com.TaskManagement.TaskManagement.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public TaskService taskService() {
            return mock(TaskService.class);
        }
    }

    private TaskResponseDto createSampleTaskResponse() {
        return new TaskResponseDto(
                1L,
                "Complete Spring Boot Assignment",
                "Build a task management API",
                TaskStatus.PENDING,
                Priority.HIGH,
                LocalDate.of(2024, 2, 15),
                LocalDate.now(),
                LocalDate.now()
        );
    }

    private TaskRequestDto createValidTaskRequest() {
        return new TaskRequestDto(
                "Complete Spring Boot Assignment",
                "Build a task management API",
                TaskStatus.PENDING,
                Priority.HIGH,
                LocalDate.of(2024, 2, 15)
        );
    }

    @Test
    void createTask_ValidRequest_ReturnsCreated() throws Exception {
        TaskRequestDto requestDto = createValidTaskRequest();
        TaskResponseDto responseDto = createSampleTaskResponse();

        when(taskService.createTask(any(TaskRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Complete Spring Boot Assignment"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(taskService, times(1)).createTask(any(TaskRequestDto.class));
    }

    @Test
    void createTask_InvalidRequest_ReturnsBadRequest() throws Exception {
        TaskRequestDto requestDto = new TaskRequestDto(
                "Hi", // Too short title
                "",
                null, // Missing status
                null, // Missing priority
                null  // Missing due date
        );

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists())
                .andExpect(jsonPath("$.errors.title").exists());

        verify(taskService, never()).createTask(any());
    }

    @Test
    void getTaskById_ExistingId_ReturnsTask() throws Exception {
        TaskResponseDto responseDto = createSampleTaskResponse();

        when(taskService.getTaskById(1L)).thenReturn(responseDto);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Complete Spring Boot Assignment"));

        verify(taskService, times(1)).getTaskById(1L);
    }

    @Test
    void getAllTasks_ReturnsTaskList() throws Exception {
        TaskResponseDto responseDto = createSampleTaskResponse();
        List<TaskResponseDto> tasks = List.of(responseDto);

        when(taskService.getAllTasks()).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Complete Spring Boot Assignment"));

        verify(taskService, times(1)).getAllTasks();
    }

    @Test
    void updateTask_ValidRequest_ReturnsUpdatedTask() throws Exception {
        TaskRequestDto requestDto = createValidTaskRequest();
        TaskResponseDto responseDto = createSampleTaskResponse();

        when(taskService.updateTask(eq(1L), any(TaskRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(taskService, times(1)).updateTask(eq(1L), any(TaskRequestDto.class));
    }

    @Test
    void deleteTask_ExistingId_ReturnsNoContent() throws Exception {
        doNothing().when(taskService).deleteTask(1L);

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService, times(1)).deleteTask(1L);
    }

    @Test
    void getTasksByStatus_ReturnsFilteredTasks() throws Exception {
        TaskResponseDto responseDto = createSampleTaskResponse();
        List<TaskResponseDto> tasks = List.of(responseDto);

        when(taskService.getTasksByStatus(TaskStatus.PENDING)).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(taskService, times(1)).getTasksByStatus(TaskStatus.PENDING);
    }

    @Test
    void searchTasksByTitle_ReturnsMatchingTasks() throws Exception {
        TaskResponseDto responseDto = createSampleTaskResponse();
        List<TaskResponseDto> tasks = List.of(responseDto);

        when(taskService.searchTasksByTitle("Spring")).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks/search")
                        .param("title", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Complete Spring Boot Assignment"));

        verify(taskService, times(1)).searchTasksByTitle("Spring");
    }
}
