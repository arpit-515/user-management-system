package com.company.usercreation.repository;

import com.company.usercreation.model.DcConnector;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DcConnectorRepository extends JpaRepository<DcConnector, Long> {
    List<DcConnector> findByUnitIdOrderByConnectorCodeAsc(Long unitId);

    @Query(
            value = """
                    select c
                    from DcConnector c
                    join fetch c.unit u
                    join fetch u.subsystem s
                    join fetch s.project p
                    where (:projectId is null or p.id = :projectId)
                      and (:subsystemId is null or s.id = :subsystemId)
                    order by p.name, s.name, u.description, c.connectorCode
                    """,
            countQuery = """
                    select count(c)
                    from DcConnector c
                    join c.unit u
                    join u.subsystem s
                    join s.project p
                    where (:projectId is null or p.id = :projectId)
                      and (:subsystemId is null or s.id = :subsystemId)
                    """
    )
    Page<DcConnector> findManagePage(
            @Param("projectId") Long projectId,
            @Param("subsystemId") Long subsystemId,
            Pageable pageable
    );

    @Query("""
            SELECT c FROM DcConnector c
            JOIN c.unit u
            JOIN u.subsystem s
            WHERE s.project.id = :projectId
            ORDER BY c.connectorCode
            """)
    List<DcConnector> findAllByProjectId(@Param("projectId") Long projectId);
}
