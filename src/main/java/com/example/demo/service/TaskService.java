package com.example.demo.service;

import com.example.demo.dto.StatusUpdateRequestDto;
import com.example.demo.dto.TaskPageResponseDto;
import com.example.demo.dto.TaskRequestDto;
import com.example.demo.dto.TaskResponseDto;
import com.example.demo.entity.Project;
import com.example.demo.entity.Task;
import com.example.demo.exception.ActionNotAllowedException;
import com.example.demo.exception.DuplicateTaskTitleException;
import com.example.demo.exception.InvalidTaskRequestException;
import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TaskService {
    private static final int MAX_PAGE_SIZE = 50;
    private static final int MIN_TITLE_LENGTH = 3;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    // POST /tasks - create a task
    @Transactional
    public TaskResponseDto createTask(TaskRequestDto request) {
        String title = validateTitle(request.getTitle());
        validateDescription(request.getDescription());
        validateDueDate(request.getDueDate());
        Project project = findProject(request.getProjectId());

        // same title cannot be used twice in one project
        if (taskRepository.existsByProjectIdAndTitleIgnoreCase(project.getId(), title)) {
            throw new DuplicateTaskTitleException();
        }

        // build task from valid request
        Task task = new Task();
        setEditableFields(task, request, title, project);

        // new task always starts as TODO
        task.setStatus(Task.Status.TODO);

        LocalDateTime now = LocalDateTime.now();
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        Task savedTask = taskRepository.save(task);
        return toResponse(savedTask, project.getName());
    }

    // GET /tasks/{id} - get one task
    public TaskResponseDto getTaskById(Integer id) {
        Task task = findTask(id);
        return toResponse(task, findProjectName(task));
    }

    // GET /tasks - get tasks page
    public TaskPageResponseDto getTasks(int page, int size, Task.Status status, Integer projectId) {

        // page starts at 0
        if (page < 0) {
            throw new InvalidTaskRequestException("Page must be 0 or more");
        }

        // size must be 1 to 50
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidTaskRequestException("Size must be between 1 and " + MAX_PAGE_SIZE);
        }

        // unknown projectId gives an empty page, not an error
        Page<TaskResponseDto> taskPage =
                taskRepository.findTaskPage(status, projectId, PageRequest.of(page, size));

        return new TaskPageResponseDto(
                taskPage.getContent(),
                taskPage.getNumber(),
                taskPage.getSize(),
                taskPage.getTotalElements(),
                taskPage.getTotalPages()
        );
    }

    // PUT /tasks/{id} - replace the editable fields, status does not change
    @Transactional
    public TaskResponseDto updateTask(Integer id, TaskRequestDto request) {
        String title = validateTitle(request.getTitle());
        validateDescription(request.getDescription());
        validateDueDate(request.getDueDate());

        Task task = findTask(id);

        // DONE task is final
        if (task.getStatus() == Task.Status.DONE) {
            throw new ActionNotAllowedException("DONE task cannot be edited");
        }

        Project project = findProject(request.getProjectId());

        // same title cannot be used by another task in this project
        if (taskRepository.existsByProjectIdAndTitleIgnoreCaseAndIdNot(project.getId(), title, id)) {
            throw new DuplicateTaskTitleException();
        }

        setEditableFields(task, request, title, project);
        task.setUpdatedAt(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);
        return toResponse(savedTask, project.getName());
    }

    // PATCH /tasks/{id} - change only the status
    @Transactional
    public TaskResponseDto updateStatus(Integer id, StatusUpdateRequestDto request) {

        // new status is required
        Task.Status newStatus = request.getStatus();
        if (newStatus == null) {
            throw new InvalidTaskRequestException("Status is required");
        }

        Task task = findTask(id);

        // only allowed changes, see Status.canMoveTo
        if (!task.getStatus().canMoveTo(newStatus)) {
            throw new ActionNotAllowedException(
                    "Status cannot change from " + task.getStatus() + " to " + newStatus);
        }

        task.setStatus(newStatus);
        task.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(task);

        return toResponse(savedTask, findProjectName(savedTask));
    }

    // DELETE /tasks/{id} - delete a task
    @Transactional
    public void deleteTask(Integer id) {
        Task task = findTask(id);

        // a task in progress cannot be deleted
        if (task.getStatus() == Task.Status.IN_PROGRESS) {
            throw new ActionNotAllowedException("IN_PROGRESS task cannot be deleted");
        }

        taskRepository.delete(task);
    }

    // title is required, 3 to 100 characters after trimming
    private String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskRequestException("Title is Required");
        }

        String trimmedTitle = title.trim();
        if (trimmedTitle.length() < MIN_TITLE_LENGTH || trimmedTitle.length() > MAX_TITLE_LENGTH) {
            throw new InvalidTaskRequestException(
                    "Title must be between " + MIN_TITLE_LENGTH + " to " + MAX_TITLE_LENGTH + " character");
        }
        return trimmedTitle;
    }

    // description is optional, max 500 characters
    private void validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidTaskRequestException(
                    "Description must be at most " + MAX_DESCRIPTION_LENGTH + " characters");
        }
    }

    // dueDate is optional, but it cannot be in the past
    private void validateDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new InvalidTaskRequestException("Due date cannot be in the past");
        }
    }

    // projectId is required and must be an existing project
    private Project findProject(Integer projectId) {
        if (projectId == null) {
            throw new InvalidTaskRequestException("Project ID is required");
        }

        return projectRepository.findById(projectId)
                .orElseThrow(() -> new InvalidTaskRequestException(
                        "Project with ID " + projectId + " does not exist"));
    }

    // fields the client can set in POST and PUT
    private void setEditableFields(Task task, TaskRequestDto request, String title, Project project) {
        task.setTitle(title);
        task.setDescription(request.getDescription());
        task.setProjectId(project.getId());
        task.setDueDate(request.getDueDate());

        // priority is optional, default is MEDIUM
        Task.Priority priority = request.getPriority();
        task.setPriority(priority == null ? Task.Priority.MEDIUM : priority);
    }

    // find task by id, or not found error
    private Task findTask(Integer id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // project always exists because of the foreign key,
    // so a missing project is a server problem, not a client mistake
    private String findProjectName(Task task) {
        return projectRepository.findById(task.getProjectId())
                .map(Project::getName)
                .orElseThrow(() -> new IllegalStateException("Project missing for stored task"));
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
