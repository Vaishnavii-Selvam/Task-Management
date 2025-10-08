package com.TaskManagement.TaskManagement.repository;

import com.TaskManagement.TaskManagement.entity.Task;
import com.TaskManagement.TaskManagement.enums.Priority;
import com.TaskManagement.TaskManagement.enums.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void findByStatus_ShouldReturnTasksWithGivenStatus() {
        // Given
        Task task = new Task("Test Task", "Test Description", TaskStatus.PENDING, Priority.MEDIUM, LocalDate.now().plusDays(7));
        taskRepository.save(task);

        // When
        List<Task> tasks = taskRepository.findByStatus(TaskStatus.PENDING);

        // Then
        assertThat(tasks).isNotEmpty();
        assertThat(tasks.get(0).getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void findByTitleContainingIgnoreCase_ShouldReturnMatchingTasks() {
        // Given
        Task task = new Task("Spring Boot Assignment", "Complete the assignment", TaskStatus.PENDING, Priority.HIGH, LocalDate.now().plusDays(5));
        taskRepository.save(task);

        // When
        List<Task> tasks = taskRepository.findByTitleContainingIgnoreCase("spring");

        // Then
        assertThat(tasks).isNotEmpty();
        assertThat(tasks.get(0).getTitle()).containsIgnoringCase("spring");
    }

    @Test
    void saveTask_ShouldPersistTask() {
        // Given
        Task task = new Task("New Task", "Task Description", TaskStatus.IN_PROGRESS, Priority.LOW, LocalDate.now().plusDays(3));

        // When
        Task savedTask = taskRepository.save(task);

        // Then
        assertThat(savedTask).isNotNull();
        assertThat(savedTask.getId()).isNotNull();
        assertThat(savedTask.getTitle()).isEqualTo("New Task");
    }
}
