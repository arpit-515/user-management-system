package com.company.usercreation.repository;

import com.company.usercreation.model.DcProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DcProjectRepository extends JpaRepository<DcProject, Long> {
    Optional<DcProject> findByNameIgnoreCase(String name);
}
