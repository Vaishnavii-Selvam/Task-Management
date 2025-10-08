package com.TaskManagement.TaskManagement.service;

import com.TaskManagement.TaskManagement.dto.TaskRequestDto;
import com.TaskManagement.TaskManagement.dto.TaskResponseDto;
import com.TaskManagement.TaskManagement.entity.Task;
import com.TaskManagement.TaskManagement.enums.TaskStatus;
import com.TaskManagement.TaskManagement.exceptions.TaskNotFoundException;
import com.TaskManagement.TaskManagement.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    private TaskResponseDto convertToDto(Task task) {
        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private Task convertToEntity(TaskRequestDto taskRequestDto){
        return new Task(
                taskRequestDto.getTitle(),
                taskRequestDto.getDescription(),
                taskRequestDto.getStatus(),
                taskRequestDto.getPriority(),
                taskRequestDto.getDueDate()
        );
    }

    public List<TaskResponseDto> getAllTasks() {
        return taskRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public TaskResponseDto getTaskById(Long id) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task not found" + id));
        return convertToDto(task);
    }

    public TaskResponseDto createTask(TaskRequestDto taskRequestDto) {
        Task task = convertToEntity(taskRequestDto);
        Task savedTask = taskRepository.save(task);
        return convertToDto(savedTask);
    }

    public TaskResponseDto updateTask(Long id, TaskRequestDto taskRequestDto) {
        Task existingTask = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task not found" + id));
        existingTask.setTitle(taskRequestDto.getTitle());
        existingTask.setDescription(taskRequestDto.getDescription());
        existingTask.setStatus(taskRequestDto.getStatus());
        existingTask.setPriority(taskRequestDto.getPriority());
        existingTask.setDueDate(taskRequestDto.getDueDate());
        Task updatedTask = taskRepository.save(existingTask);
        return convertToDto(updatedTask);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    public List<TaskResponseDto> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<TaskResponseDto> searchTasksByTitle(String title) {
        return taskRepository.findByTitleContainingIgnoreCase(title).stream().map(this::convertToDto).collect(Collectors.toList());
    }

}
