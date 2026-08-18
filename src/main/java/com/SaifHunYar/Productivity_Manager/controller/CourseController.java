package com.SaifHunYar.Productivity_Manager.controller;

import com.SaifHunYar.Productivity_Manager.dto.CreateCourseRequest;
import com.SaifHunYar.Productivity_Manager.dto.CourseResponse;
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

    @PostMapping("/courses")
    public ResponseEntity<CourseResponse> addCourse(
            @Valid @RequestBody CreateCourseRequest request) {

        CourseResponse savedCourse = service.addCourse(request);

        return new ResponseEntity<>(savedCourse, HttpStatus.CREATED);
    }

    @GetMapping("/courses")
    public List<CourseResponse> getCourses() {
        return service.getCourses();
    }

    @GetMapping("/courses/{id}")
    public CourseResponse getCourseById(@PathVariable Long id) {
        return service.getCourseById(id);
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/courses/{id}")
    public CourseResponse updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CreateCourseRequest request) {

        return service.updateCourse(id, request);
    }
}