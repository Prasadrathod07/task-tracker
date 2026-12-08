package com.example.demo.service;

import com.example.demo.dto.TaskRequestDto;
import com.example.demo.dto.TaskResponseDto;
import com.example.demo.entity.Project;
import com.example.demo.entity.Task;
import com.example.demo.exception.DuplicateTaskTitleException;
import com.example.demo.exception.InvalidTaskRequestException;
import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    public TaskResponseDto createTask(TaskRequestDto request) {

        // title is required and must be 3 to 100 characters after trimming
        String title = request.getTitle();

        if (title == null || title.isBlank()) {
            throw new InvalidTaskRequestException("Title is Required");
        }

        String trimmedTitle = title.trim();
        if (trimmedTitle.length() < 3 || trimmedTitle.length() > 100) {
            throw new InvalidTaskRequestException("Title must be between 3 to 100 character");
        }
        System.out.println(trimmedTitle);

        // dueDate is optional, but it cannot be in the past
        LocalDate dueDate = request.getDueDate();
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new InvalidTaskRequestException("Due date cannot be in the past");
        }

        // projectId is required and must refer to an existing project
        Integer projectId = request.getProjectId();

        if (projectId == null) {
            throw new InvalidTaskRequestException("Project ID is required");
        }

        // keep the project, its name is needed in the response
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new InvalidTaskRequestException(
                        "Project with ID " + projectId + " does not exist"
                ));

        // same title cannot be used twice in one project
        if (taskRepository.existsByProjectIdAndTitleIgnoreCase(projectId, trimmedTitle)) {
            throw new DuplicateTaskTitleException();
        }

        // build task from valid request
        Task task = new Task();
        task.setTitle(trimmedTitle);
        task.setDescription(request.getDescription());
        task.setProjectId(projectId);
        task.setDueDate(dueDate);

        // new task always starts as TODO
        task.setStatus(Task.Status.TODO);

        // priority is optional, default is MEDIUM
        Task.Priority priority = request.getPriority();
        task.setPriority(priority == null ? Task.Priority.MEDIUM : priority);

        LocalDateTime now = LocalDateTime.now();
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        // save once and use the generated id in the response
        Task savedTask = taskRepository.save(task);

        return toResponse(savedTask, project.getName());
    }

    public TaskResponseDto getTaskById(Integer id) {

        // unknown id -> 404
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        // project always exists because of the foreign key,
        // so a missing project is a server problem, not a client mistake
        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new IllegalStateException("Project missing for stored task"));

        return toResponse(task, project.getName());
    }

    // convert Task entity to response DTO, used by every endpoint that returns a task
    private TaskResponseDto toResponse(Task task, String projectName) {
        return new TaskResponseDto(
                task.getId(),
                projectName,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getProjectId(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
