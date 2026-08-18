package com.SaifHunYar.Productivity_Manager.service;

import com.SaifHunYar.Productivity_Manager.dto.CreateCourseRequest;
import com.SaifHunYar.Productivity_Manager.dto.CourseResponse;
import com.SaifHunYar.Productivity_Manager.entity.Course;
import com.SaifHunYar.Productivity_Manager.entity.User;
import com.SaifHunYar.Productivity_Manager.exception.CourseNotFoundException;
import com.SaifHunYar.Productivity_Manager.exception.UserNotFoundException;
import com.SaifHunYar.Productivity_Manager.repository.CourseRepository;
import com.SaifHunYar.Productivity_Manager.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repo;
    private final UserRepository userRepo;

    public CourseService(CourseRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public CourseResponse addCourse(CreateCourseRequest request) {

        User user = getCurrentUser();

        Course course = new Course();
        course.setName(request.getName());
        course.setCode(request.getCode());
        course.setTeacher(request.getTeacher());
        course.setCreditHours(request.getCreditHours());
        course.setUser(user);

        Course saved = repo.save(course);

        return convertToResponse(saved);
    }

    public List<CourseResponse> getCourses() {

        User currentUser = getCurrentUser();

        return repo.findByUserId(currentUser.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private void verifyCourseOwnership(Course course) {

        User currentUser = getCurrentUser();

        if (course.getUser() == null ||
                !course.getUser().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "You do not have permission to access this course"
            );
        }
    }

    public CourseResponse getCourseById(Long id) {

        Course course = repo.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(
                        "Course with ID " + id + " does not exist"
                ));

        verifyCourseOwnership(course);

        return convertToResponse(course);
    }

    public void deleteCourse(Long id) {

        Course course = repo.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(
                        "Course with ID " + id + " does not exist"
                ));

        verifyCourseOwnership(course);

        repo.deleteById(id);
    }

    public CourseResponse updateCourse(
            Long id,
            CreateCourseRequest request) {

        Course existingCourse = repo.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(
                        "Course with id " + id + " Not Exist"
                ));

        verifyCourseOwnership(existingCourse);

        User user = getCurrentUser();

        existingCourse.setName(request.getName());
        existingCourse.setCode(request.getCode());
        existingCourse.setTeacher(request.getTeacher());
        existingCourse.setCreditHours(request.getCreditHours());
        existingCourse.setUser(user);

        Course saved = repo.save(existingCourse);

        return convertToResponse(saved);
    }

    private CourseResponse convertToResponse(Course course) {

        return new CourseResponse(
                course.getId(),
                course.getName(),
                course.getCode(),
                course.getTeacher(),
                course.getCreditHours(),
                course.getUser().getId()
        );
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(
                        "Logged-in user not found"
                ));
    }

    public List<CourseResponse> getCoursesForCurrentUser() {

        User currentUser = getCurrentUser();

        return repo.findByUserId(currentUser.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    
}