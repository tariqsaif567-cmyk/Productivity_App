package com.SaifHunYar.Productivity_Manager.service;

import com.SaifHunYar.Productivity_Manager.entity.Course;
import com.SaifHunYar.Productivity_Manager.exception.CourseNotFoundException;
import com.SaifHunYar.Productivity_Manager.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    private final CourseRepository repo;

    public CourseService(CourseRepository repo) {
        this.repo = repo;
    }

    public Course addCourse(Course course) {
        return repo.save(course);
    }

    public List<Course> getCourses() {
        return repo.findAll();
    }

    public Course getCourseById(Long id) {
        Optional<Course> coursePossibly = repo.findById(id);
        // Temporarily used to in case of course not existing
        return coursePossibly.orElseThrow(() ->
                new CourseNotFoundException(
                        "Course with ID " + id + " does not exist"
                ));
    }

    public void deleteCourse(Long id) {

        if (!repo.existsById(id)) {
            throw new CourseNotFoundException(
                    "Course with ID " + id + " does not exist"
            );
        }

        repo.deleteById(id);
    }

    public Course updateCourse(Long id, Course updatedCourse) {

        Course existingCourse = repo.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with id " + id + " Not Exist"));

        existingCourse.setName(updatedCourse.getName());
        existingCourse.setCode(updatedCourse.getCode());
        existingCourse.setTeacher(updatedCourse.getTeacher());
        existingCourse.setCreditHours(updatedCourse.getCreditHours());

        return repo.save(existingCourse);
    }
}
