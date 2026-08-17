package com.SaifHunYar.Productivity_Manager.controller;

import com.SaifHunYar.Productivity_Manager.entity.Course;
import com.SaifHunYar.Productivity_Manager.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    // @Valid annotation is used to verify all the constrictions
    @PostMapping("/courses")
    public ResponseEntity<Course> addCourse(
            @Valid @RequestBody Course course) {

        Course savedCourse = service.addCourse(course);

        return new ResponseEntity<>(
                savedCourse,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return service.getCourses();
    }

    @GetMapping("/courses/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return service.getCourseById(id);
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    // Path Variable means that id is part of url
    // Request Body means that Course is required in JSON format
    @PutMapping("/courses/{id}")
    public Course updateCourse(
            @PathVariable Long id,
            @RequestBody Course updatedCourse) {

        return service.updateCourse(id, updatedCourse);
    }
}
