package com.SaifHunYar.Productivity_Manager.service;

import com.SaifHunYar.Productivity_Manager.dto.CreateTaskRequest;
import com.SaifHunYar.Productivity_Manager.dto.TaskResponse;
import com.SaifHunYar.Productivity_Manager.entity.Course;
import com.SaifHunYar.Productivity_Manager.entity.Task;
import com.SaifHunYar.Productivity_Manager.exception.CourseNotFoundException;
import com.SaifHunYar.Productivity_Manager.exception.InvalidSortException;
import com.SaifHunYar.Productivity_Manager.exception.TaskNotFoundException;
import com.SaifHunYar.Productivity_Manager.repository.CourseRepository;
import com.SaifHunYar.Productivity_Manager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepo;
    private final CourseRepository courseRepo;

    public TaskService(TaskRepository taskRepo, CourseRepository courseRepo) {
        this.taskRepo = taskRepo;
        this.courseRepo = courseRepo;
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

        LocalDateTime now = LocalDateTime.now();

        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority());

        taskRepo.save(task);

        return convertToResponse(task);
    }

    public List<TaskResponse> getOverdueTasks() {

        LocalDate today = LocalDate.now();

        List<Task> tasks =
                taskRepo.findByCompletedFalseAndDueDateBefore(today);

        return tasks.stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TaskResponse> getTasks(
            Boolean completed,
            Long courseId,
            String sort) {

        List<Task> tasks;

        if (completed == null && courseId == null) {
            tasks = taskRepo.findAll();

        } else if (completed != null && courseId == null) {
            tasks = taskRepo.findByCompleted(completed);

        } else if (completed == null && courseId != null) {

            if (!courseRepo.existsById(courseId)) {
                throw new CourseNotFoundException(
                        "Course with ID " + courseId + " does not exist"
                );
            }

            tasks = taskRepo.findByCourseId(courseId);

        } else {

            if (!courseRepo.existsById(courseId)) {
                throw new CourseNotFoundException(
                        "Course with ID " + courseId + " does not exist"
                );
            }

            tasks = taskRepo.findByCompletedAndCourseId(
                    completed,
                    courseId
            );
        }

        tasks = applySorting(tasks, sort);

        return tasks.stream()
                .map(this::convertToResponse)
                .toList();
    }

    public TaskResponse getTaskById(Long id) {

        Task task = taskRepo.findById(id)
                .orElseThrow(
                        () -> new TaskNotFoundException(
                                "No Task with id " + id + " exists."
                        )
                );

        return convertToResponse(task);
    }

    public void deleteTask(Long id) {

        if (!taskRepo.existsById(id)) {
            throw new TaskNotFoundException(
                    "Task with ID " + id + " does not exist"
            );
        }

        taskRepo.deleteById(id);
    }

    public TaskResponse updateTask(Long id, CreateTaskRequest request) {

        Task original = taskRepo.findById(id).orElseThrow(
                () -> new TaskNotFoundException("No Task with id " + id + " exists.")
        );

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

    public List<TaskResponse> searchTasks(String query) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        List<Task> tasks =
                taskRepo.findByTitleContainingIgnoreCase(query);

        return tasks.stream()
                .map(this::convertToResponse)
                .toList();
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

    private List<Task> applySorting(List<Task> tasks, String sort) {

        if (sort == null || sort.equalsIgnoreCase("newest")) {

            tasks.sort((task1, task2) ->
                    task2.getCreatedAt().compareTo(task1.getCreatedAt()));

        } else if (sort.equalsIgnoreCase("oldest")) {

            tasks.sort((task1, task2) ->
                    task1.getCreatedAt().compareTo(task2.getCreatedAt()));

        } else {
            throw new InvalidSortException(
                    "sort must be either 'newest' or 'oldest'"
            );
        }

        return tasks;
    }
}
