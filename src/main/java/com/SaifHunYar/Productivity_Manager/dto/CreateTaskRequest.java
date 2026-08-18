package com.SaifHunYar.Productivity_Manager.dto;

import com.SaifHunYar.Productivity_Manager.entity.Priority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CreateTaskRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private boolean completed;

    private Priority priority = Priority.MEDIUM;

    // Not Blank is for Strings and not null is for objects like LONG
    @NotNull
    private Long courseId;

    @NotNull
    private Long userId;

    @FutureOrPresent
    private LocalDate dueDate;


    public CreateTaskRequest() {
    }

    public CreateTaskRequest(String title, String description, boolean completed, Long courseId) {
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.courseId = courseId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}
