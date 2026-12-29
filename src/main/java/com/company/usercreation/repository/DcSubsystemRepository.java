package com.company.usercreation.repository;

import com.company.usercreation.model.DcSubsystem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DcSubsystemRepository extends JpaRepository<DcSubsystem, Long> {
    List<DcSubsystem> findByProjectId(Long projectId);
    List<DcSubsystem> findByProjectIdOrderByNameAsc(Long projectId);
    Optional<DcSubsystem> findByProjectIdAndNameIgnoreCase(Long projectId, String name);
    Optional<DcSubsystem> findByIdAndProjectId(Long id, Long projectId);
}
