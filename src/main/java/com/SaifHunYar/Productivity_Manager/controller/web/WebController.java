package com.SaifHunYar.Productivity_Manager.controller.web;

import com.SaifHunYar.Productivity_Manager.dto.*;
import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.service.CourseService;
import com.SaifHunYar.Productivity_Manager.service.TaskService;
import com.SaifHunYar.Productivity_Manager.service.UserService;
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
    private final UserService userService;

    public WebController(TaskService taskService, CourseService courseService, UserService userService) {
        this.taskService = taskService;
        this.courseService = courseService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboardPage(
            @RequestParam(required = false) String filter,
            Model model) {

        List<TaskResponse> tasks =
                taskService.getTasksForDashboard(filter);

        model.addAttribute("tasks", tasks);
        model.addAttribute("currentFilter",
                filter == null ? "all" : filter);

        return "dashboard";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        CreateUserRequest request = new CreateUserRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);

        userService.createUser(request);

        return "redirect:/login?registered";
    }

    @GetMapping("/tasks/new")
    public String createTaskPage(Model model) {

        List<CourseResponse> courses =
                courseService.getCoursesForCurrentUser();

        model.addAttribute("courses", courses);

        return "create-task";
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

    @GetMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {

        taskService.deleteTask(id);

        return "redirect:/dashboard";
    }

    @GetMapping("/web/courses")
    public String coursesPage(Model model) {

        List<CourseResponse> courses =
                courseService.getCoursesForCurrentUser();

        model.addAttribute("courses", courses);

        return "courses";
    }

    @GetMapping("/web/courses/new")
    public String createCoursePage() {
        return "create-course";
    }

    @PostMapping("/web/courses/new")
    public String createCourse(
            @RequestParam String name,
            @RequestParam String code,
            @RequestParam String teacher,
            @RequestParam int creditHours) {

        CreateCourseRequest request = new CreateCourseRequest();
        request.setName(name);
        request.setCode(code);
        request.setTeacher(teacher);
        request.setCreditHours(creditHours);

        courseService.addCourse(request);

        return "redirect:/web/courses";
    }

    @GetMapping("/web/courses/{id}/edit")
    public String editCoursePage(
            @PathVariable Long id,
            Model model) {

        CourseResponse course = courseService.getCourseById(id);

        model.addAttribute("course", course);

        return "edit-course";
    }

    @PostMapping("/web/courses/{id}/edit")
    public String updateCourse(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String code,
            @RequestParam String teacher,
            @RequestParam int creditHours) {

        CreateCourseRequest request = new CreateCourseRequest();
        request.setName(name);
        request.setCode(code);
        request.setTeacher(teacher);
        request.setCreditHours(creditHours);

        courseService.updateCourse(id, request);

        return "redirect:/web/courses";
    }

    @GetMapping("/web/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {

        courseService.deleteCourse(id);

        return "redirect:/web/courses";
    }
}