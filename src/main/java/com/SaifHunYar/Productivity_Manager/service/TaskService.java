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
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

        User user = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        task.setUser(user);

        LocalDateTime now = LocalDateTime.now();

        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority());

        taskRepo.save(task);

        return convertToResponse(task);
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

        Specification<Task> spec = Specification
                .where(TaskSpecifications.hasCompleted(completed))
                .and(TaskSpecifications.hasCourseId(courseId))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.titleContains(search));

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
}
