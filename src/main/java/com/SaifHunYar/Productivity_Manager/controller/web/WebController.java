package com.SaifHunYar.Productivity_Manager.controller.web;

import com.SaifHunYar.Productivity_Manager.dto.CourseResponse;
import com.SaifHunYar.Productivity_Manager.dto.CreateTaskRequest;
import com.SaifHunYar.Productivity_Manager.dto.TaskResponse;
import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.service.CourseService;
import com.SaifHunYar.Productivity_Manager.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class WebController {

    private final TaskService taskService;
    private final CourseService courseService;

    public WebController(TaskService taskService, CourseService courseService) {
        this.taskService = taskService;
        this.courseService = courseService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboardPage(Model model) {

        List<TaskResponse> tasks = taskService.getTasksForCurrentUser();

        model.addAttribute("tasks", tasks);

        return "dashboard";
    }

    @GetMapping("/tasks/new")
    public String createTaskPage(Model model) {

        List<CourseResponse> courses = courseService.getCoursesForCurrentUser();

        model.addAttribute("courses", courses);

        return "create-task";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskPage(
            @PathVariable Long id,
            Model model) {

        TaskResponse task = taskService.getTaskById(id);

        List<CourseResponse> courses =
                courseService.getCoursesForCurrentUser();

        model.addAttribute("task", task);
        model.addAttribute("courses", courses);

        return "edit-task";
    }

    @PostMapping("/tasks/{id}/edit")
    public String updateTask(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) LocalDate dueDate,
            @RequestParam Priority priority,
            @RequestParam boolean completed,
            @RequestParam Long courseId) {

        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setDueDate(dueDate);
        request.setPriority(priority);
        request.setCompleted(completed);
        request.setCourseId(courseId);

        taskService.updateTask(id, request);

        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/new")
    public String createTask(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) LocalDate dueDate,
            @RequestParam Priority priority,
            @RequestParam Long courseId) {

        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setDueDate(dueDate);
        request.setPriority(priority);
        request.setCourseId(courseId);

        taskService.addTask(request);

        return "redirect:/dashboard";
    }
}