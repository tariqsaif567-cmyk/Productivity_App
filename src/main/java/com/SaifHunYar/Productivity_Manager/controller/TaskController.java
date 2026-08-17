package com.SaifHunYar.Productivity_Manager.controller;

import com.SaifHunYar.Productivity_Manager.dto.CreateTaskRequest;
import com.SaifHunYar.Productivity_Manager.dto.TaskResponse;
import com.SaifHunYar.Productivity_Manager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaskController {

    private final TaskService taskServ;

    public TaskController(TaskService taskServ) {
        this.taskServ = taskServ;
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponse> addTask(@Valid @RequestBody CreateTaskRequest request) {

        TaskResponse taskResp = taskServ.addTask(request);

        return new ResponseEntity<>(taskResp, HttpStatus.CREATED);
    }

    // Required = false means that the parameter is optional
    @GetMapping("/tasks")
    public List<TaskResponse> getTasks(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String sort) {

        return taskServ.getTasks(completed, courseId, sort);
    }

    @GetMapping("/tasks/overdue")
    public List<TaskResponse> getOverdueTasks() {

        return taskServ.getOverdueTasks();
    }

    @GetMapping("/tasks/search")
    public List<TaskResponse> searchTasks(
            @RequestParam String query) {

        return taskServ.searchTasks(query);
    }

    @GetMapping("/tasks/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {

        return taskServ.getTaskById(id);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {

        taskServ.deleteTask(id);

        return ResponseEntity.noContent().build();
    }


    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id, @Valid @RequestBody CreateTaskRequest request) {

        return taskServ.updateTask(id, request);

    }

}
