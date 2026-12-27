package com.prepai.controller;

import com.prepai.entity.JobRole;
import com.prepai.repository.JobRoleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/job-roles")
public class JobRoleController {

    private final JobRoleRepository jobRoleRepository;

    public JobRoleController(JobRoleRepository jobRoleRepository) {
        this.jobRoleRepository = jobRoleRepository;
    }

    @GetMapping
    public ResponseEntity<List<JobRole>> listAll() {
        return ResponseEntity.ok(jobRoleRepository.findAll());
    }
}
