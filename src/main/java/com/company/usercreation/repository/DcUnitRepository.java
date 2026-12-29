package com.company.usercreation.repository;

import com.company.usercreation.model.DcUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DcUnitRepository extends JpaRepository<DcUnit, Long> {
    List<DcUnit> findBySubsystemIdOrderByDescriptionAsc(Long subsystemId);
    Optional<DcUnit> findBySubsystemIdAndDescriptionIgnoreCase(Long subsystemId, String description);
    Optional<DcUnit> findByIdAndSubsystemId(Long id, Long subsystemId);
}
