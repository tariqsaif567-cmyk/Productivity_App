package com.SaifHunYar.Productivity_Manager.dto;

public class CourseResponse {

    private Long id;
    private String name;
    private String code;
    private String teacher;
    private int creditHours;
    private Long userId;

    public CourseResponse() {
    }

    public CourseResponse(
            Long id,
            String name,
            String code,
            String teacher,
            int creditHours,
            Long userId) {

        this.id = id;
        this.name = name;
        this.code = code;
        this.teacher = teacher;
        this.creditHours = creditHours;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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