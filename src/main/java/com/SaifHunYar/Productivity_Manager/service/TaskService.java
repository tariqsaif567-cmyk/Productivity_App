package com.SaifHunYar.Productivity_Manager.service;

import com.SaifHunYar.Productivity_Manager.dto.CreateTaskRequest;
import com.SaifHunYar.Productivity_Manager.dto.TaskResponse;
import com.SaifHunYar.Productivity_Manager.entity.Course;
import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.entity.Task;
import com.SaifHunYar.Productivity_Manager.entity.User;
import com.SaifHunYar.Productivity_Manager.exception.CourseNotFoundException;
import com.SaifHunYar.Productivity_Manager.exception.InvalidSortException;
import com.SaifHunYar.Productivity_Manager.exception.TaskNotFoundException;
import com.SaifHunYar.Productivity_Manager.exception.UserNotFoundException;
import com.SaifHunYar.Productivity_Manager.repository.CourseRepository;
import com.SaifHunYar.Productivity_Manager.repository.TaskRepository;
import com.SaifHunYar.Productivity_Manager.repository.UserRepository;
import com.SaifHunYar.Productivity_Manager.specification.TaskSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {

    private final TaskRepository taskRepo;
    private final CourseRepository courseRepo;
    private final UserRepository userRepo;

    public TaskService(TaskRepository taskRepo, CourseRepository courseRepo, UserRepository userRepo) {
        this.taskRepo = taskRepo;
        this.courseRepo = courseRepo;
        this.userRepo = userRepo;
    }

    public TaskResponse addTask(CreateTaskRequest request) {

        Course course = courseRepo.findById(request.getCourseId()).orElseThrow(
                () -> new CourseNotFoundException(
                        "Course with ID " + request.getCourseId() + " does not exist"
                ));


        Task task = new Task(
                request.getTitle(),
                request.getDescription(),
                request.isCompleted(),
                course
        );

        User user = getCurrentUser();

        task.setUser(user);

        LocalDateTime now = LocalDateTime.now();

        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority());

        taskRepo.save(task);

        return convertToResponse(task);
    }

    public Map<String, Long> getTaskStats() {

        User currentUser = getCurrentUser();

        List<Task> userTasks = taskRepo.findByUserId(currentUser.getId());

        long total = userTasks.size();

        long completed = userTasks.stream()
                .filter(Task::isCompleted)
                .count();

        long pending = total - completed;

        long overdue = userTasks.stream()
                .filter(task -> !task.isCompleted())
                .filter(task -> task.getDueDate() != null)
                .filter(task -> task.getDueDate().isBefore(LocalDate.now()))
                .count();

        long highPriority = userTasks.stream()
                .filter(task -> task.getPriority() == Priority.HIGH)
                .count();

        Map<String, Long> stats = new LinkedHashMap<>();

        stats.put("totalTasks", total);
        stats.put("completedTasks", completed);
        stats.put("pendingTasks", pending);
        stats.put("overdueTasks", overdue);
        stats.put("highPriorityTasks", highPriority);

        return stats;
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(
                        "Logged-in user not found"
                ));
    }


    // Method to give and limit data per pages and content
    public Page<TaskResponse> getTasks(
            Boolean completed,
            Long courseId,
            Priority priority,
            String search,
            String sort,
            int page,
            int size) {

        User currentUser = getCurrentUser();

        Specification<Task> spec = Specification
                .where(TaskSpecifications.hasCompleted(completed))
                .and(TaskSpecifications.hasCourseId(courseId))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.titleContains(search))
                .and(TaskSpecifications.hasUser(currentUser.getId()));

        Sort sorting = Sort.by(
                sort != null && sort.equalsIgnoreCase("oldest")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(page, size, sorting);

        Page<Task> taskPage = taskRepo.findAll(spec, pageable);

        return taskPage.map(this::convertToResponse);
    }

    private void verifyTaskOwnership(Task task) {

        User currentUser = getCurrentUser();

        if (task.getUser() == null ||
                !task.getUser().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "You do not have permission to access this task"
            );
        }
    }

    public TaskResponse updateTaskCompletion(Long id, boolean completed) {

        Task task = taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "No Task with id " + id + " exists."
                ));

        verifyTaskOwnership(task);

        task.setCompleted(completed);
        task.setUpdatedAt(LocalDateTime.now());

        Task saved = taskRepo.save(task);

        return convertToResponse(saved);
    }

    public TaskResponse getTaskById(Long id) {

        Task task = taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "No Task with id " + id + " exists."
                ));

        verifyTaskOwnership(task);

        return convertToResponse(task);
    }

    public void deleteTask(Long id) {

        Task task = taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "Task with ID " + id + " does not exist"
                ));

        verifyTaskOwnership(task);

        taskRepo.deleteById(id);
    }

    public TaskResponse updateTask(Long id, CreateTaskRequest request) {

        Task original = taskRepo.findById(id).orElseThrow(
                () -> new TaskNotFoundException("No Task with id " + id + " exists.")
        );

        verifyTaskOwnership(original);

        Course updatedCourse = courseRepo.
                findById(request.getCourseId()).orElseThrow(
                        () -> new CourseNotFoundException("No Course with id " + request.getCourseId() + " exists.")
                );

        original.setTitle(request.getTitle());
        original.setDescription(request.getDescription());
        original.setCompleted(request.isCompleted());
        original.setCourse(updatedCourse);
        original.setDueDate(request.getDueDate());
        original.setPriority(request.getPriority());
        original.setUpdatedAt(LocalDateTime.now());

        taskRepo.save(original);

        return convertToResponse(original);
    }


    private TaskResponse convertToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCourse().getId(),
                task.getCourse().getName(),
                task.getCreatedAt(),
                task.getDueDate(),
                task.getPriority(),
                task.getUpdatedAt()
        );
    }

    public List<TaskResponse> getTasksForCurrentUser() {

        User currentUser = getCurrentUser();

        List<Task> tasks = taskRepo.findByUserId(currentUser.getId());

        tasks.sort((task1, task2) ->
                task2.getCreatedAt().compareTo(task1.getCreatedAt()));

        return tasks.stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TaskResponse> getTasksForDashboard(String filter) {

        User currentUser = getCurrentUser();

        List<Task> tasks = new ArrayList<>(
                taskRepo.findByUserId(currentUser.getId())
        );

        if (filter == null || filter.equalsIgnoreCase("all")) {
            // keep all tasks
        } else if (filter.equalsIgnoreCase("pending")) {

            tasks = new ArrayList<>(tasks.stream()
                    .filter(task -> !task.isCompleted())
                    .toList());

        } else if (filter.equalsIgnoreCase("completed")) {

            tasks = new ArrayList<>(tasks.stream()
                    .filter(Task::isCompleted)
                    .toList());

        } else if (filter.equalsIgnoreCase("overdue")) {

            LocalDate today = LocalDate.now();

            tasks = new ArrayList<>(tasks.stream()
                    .filter(task -> !task.isCompleted())
                    .filter(task -> task.getDueDate() != null)
                    .filter(task -> task.getDueDate().isBefore(today))
                    .toList());

        } else {
            throw new InvalidSortException(
                    "filter must be all, pending, completed or overdue"
            );
        }

        tasks.sort((task1, task2) ->
                task2.getCreatedAt().compareTo(task1.getCreatedAt()));

        return tasks.stream()
                .map(this::convertToResponse)
                .toList();
    }
}
