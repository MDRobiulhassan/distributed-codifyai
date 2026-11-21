package com.codifyai.distributed.workspace_service.repository;

import com.codifyai.distributed.common_lib.enums.ProjectRole;
import com.codifyai.distributed.workspace_service.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("""
            SELECT p AS project, pm.projectRole AS projectRole
            FROM Project p
            JOIN ProjectMember pm ON pm.id.projectId = p.id
            WHERE pm.id.userId = :userId
                AND p.deletedAt IS NULL
            ORDER BY p.updatedAt DESC
            """)
    List<ProjectWithRole> findAllAccessibleByUser(@Param("userId") Long userId);


    @Query("""
            SELECT p FROM Project p
            WHERE p.id= :projectId
                AND p.deletedAt IS NULL
                AND EXISTS (
                    SELECT 1 FROM ProjectMember pm
                    WHERE pm.id.userId = :userId
                    AND pm.id.projectId = :projectId
                )
            """)
    Optional<Project> findAccessibleProjectById(@Param("userId") Long userId, @Param("projectId") Long projectId);

    @Query("""
            SELECT p AS project, pm.projectRole AS projectRole
            FROM Project p
            JOIN ProjectMember pm ON pm.id.projectId = p.id
            WHERE p.id = :projectId
                AND pm.id.userId = :userId
                AND p.deletedAt IS NULL
            """)
    Optional<ProjectWithRole> findAccessibleProjectByIdWithRole(@Param("userId") Long userId, @Param("projectId") Long projectId);


    interface ProjectWithRole {
        Project getProject();

        ProjectRole getProjectRole();
    }
}
