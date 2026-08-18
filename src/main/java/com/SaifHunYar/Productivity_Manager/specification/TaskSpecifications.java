package com.SaifHunYar.Productivity_Manager.specification;

import com.SaifHunYar.Productivity_Manager.entity.Priority;
import com.SaifHunYar.Productivity_Manager.entity.Task;
import org.springframework.data.jpa.domain.Specification;

public class TaskSpecifications {

    public static Specification<Task> hasCompleted(Boolean completed) {
        return (root, query, cb) ->
                completed == null
                        ? cb.conjunction()
                        : cb.equal(root.get("completed"), completed);
    }

    public static Specification<Task> hasCourseId(Long courseId) {
        return (root, query, cb) ->
                courseId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("course").get("id"), courseId);
    }

    public static Specification<Task> hasPriority(Priority priority) {
        return (root, query, cb) ->
                priority == null
                        ? cb.conjunction()
                        : cb.equal(root.get("priority"), priority);
    }

    public static Specification<Task> titleContains(String search) {
        return (root, query, cb) ->
                search == null || search.isBlank()
                        ? cb.conjunction()
                        : cb.like(
                        cb.lower(root.get("title")),
                        "%" + search.toLowerCase() + "%"
                );
    }

    public static Specification<Task> hasUser(Long userId) {
        return (root, query, cb) ->
                userId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("user").get("id"), userId);
    }
}