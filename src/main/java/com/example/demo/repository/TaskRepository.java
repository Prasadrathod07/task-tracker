package com.example.demo.repository;

import com.example.demo.dto.TaskResponseDto;
import com.example.demo.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Integer> {

    boolean existsByProjectIdAndTitleIgnoreCase(Integer projectId, String title);

    // same check for update, but skip the task that is being updated
    boolean existsByProjectIdAndTitleIgnoreCaseAndIdNot(Integer projectId, String title, Integer id);

    // get tasks page with project name
    // status and projectId are optional
    // sort: due date (empty last), then priority (HIGH first), then id
    @Query(
            value = """
                    SELECT new com.example.demo.dto.TaskResponseDto(
                        t.id, p.name, t.title, t.description, t.status, t.priority,
                        t.dueDate, t.projectId, t.createdAt, t.updatedAt)
                    FROM Task t
                    JOIN Project p ON p.id = t.projectId
                    WHERE (:status IS NULL OR t.status = :status)
                      AND (:projectId IS NULL OR t.projectId = :projectId)
                    ORDER BY t.dueDateMissing ASC,
                             t.dueDate ASC,
                             t.priority DESC,
                             t.id ASC
                    """,
            countQuery = """
                    SELECT COUNT(t)
                    FROM Task t
                    WHERE (:status IS NULL OR t.status = :status)
                      AND (:projectId IS NULL OR t.projectId = :projectId)
                    """)
    Page<TaskResponseDto> findTaskPage(@Param("status") Task.Status status,
                                       @Param("projectId") Integer projectId,
                                       Pageable pageable);
}
