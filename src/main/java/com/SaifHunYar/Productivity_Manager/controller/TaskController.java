package com.SaifHunYar.Productivity_Manager.controller;

import com.SaifHunYar.Productivity_Manager.dto.CreateTaskRequest;
import com.SaifHunYar.Productivity_Manager.dto.TaskResponse;
import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PatchMapping("/tasks/{id}/complete")
    public TaskResponse completeTask(@PathVariable Long id) {

        return taskServ.updateTaskCompletion(id, true);
    }

    @GetMapping("/tasks/stats")
    public Map<String, Long> getTaskStats() {

        return taskServ.getTaskStats();
    }

    @PatchMapping("/tasks/{id}/incomplete")
    public TaskResponse incompleteTask(@PathVariable Long id) {

        return taskServ.updateTaskCompletion(id, false);
    }

    // Required = false means that the parameter is optional
    @GetMapping("/tasks")
    public Page<TaskResponse> getTasks(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return taskServ.getTasks(
                completed,
                courseId,
                priority,
                search,
                sort,
                page,
                size
        );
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
