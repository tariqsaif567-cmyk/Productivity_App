package com.SaifHunYar.Productivity_Manager.repository;

import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

// JpaSpecificationExecutor<Task> This lets us build dynamic queries at runtime.
public interface TaskRepository extends
        JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    List<Task> findByCompleted(boolean completed);

    List<Task> findByCourseId(Long courseId);

    List<Task> findByCompletedAndCourseId(
            boolean completed,
            Long courseId
    );

    List<Task> findByOrderByCreatedAtDesc();

    List<Task> findByOrderByCreatedAtAsc();

    List<Task> findByCompletedFalseAndDueDateBefore(LocalDate date);

    List<Task> findByTitleContainingIgnoreCase(String search);

    List<Task> findByPriority(Priority priority);

    List<Task> findByUserId(Long id);
}
