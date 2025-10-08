package com.TaskManagement.TaskManagement.repository;

import com.TaskManagement.TaskManagement.entity.Task;
import com.TaskManagement.TaskManagement.enums.Priority;
import com.TaskManagement.TaskManagement.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task,Long> {
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByPriority(Priority priority);
    List<Task> findByDueDate(LocalDate dueDate);
    List<Task> findByTitleContainingIgnoreCase(String title);

}
