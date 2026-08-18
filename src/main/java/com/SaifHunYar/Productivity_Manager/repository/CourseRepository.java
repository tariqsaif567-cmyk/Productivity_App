package com.SaifHunYar.Productivity_Manager.repository;

import com.SaifHunYar.Productivity_Manager.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByUserId(Long userId);
}
