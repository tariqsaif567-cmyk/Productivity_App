package com.SaifHunYar.Productivity_Manager.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateCourseRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    @NotBlank
    private String teacher;

    @Min(1)
    @Max(4)
    private int creditHours;

    @NotNull
    private Long userId;

    public CreateCourseRequest() {
    }

    public CreateCourseRequest(
            String name,
            String code,
            String teacher,
            int creditHours,
            Long userId) {

        this.name = name;
        this.code = code;
        this.teacher = teacher;
        this.creditHours = creditHours;
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}