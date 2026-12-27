package com.prepai.repository;

import com.prepai.entity.JobRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JobRoleRepository extends JpaRepository<JobRole, Long> {
    Optional<JobRole> findBySlug(String slug);
    Optional<JobRole> findByNameIgnoreCase(String name);
}
