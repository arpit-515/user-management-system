package com.company.usercreation.repository;

import com.company.usercreation.model.DcPin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DcPinRepository extends JpaRepository<DcPin, Long> {
    List<DcPin> findByConnectorIdOrderByPinNumberAsc(Long connectorId);

    @Query("SELECT p FROM DcPin p WHERE p.connector.id = :connectorId ORDER BY CAST(p.pinNumber AS INTEGER) ASC")
    List<DcPin> findByConnectorIdOrderedNumerically(@Param("connectorId") Long connectorId);

    List<DcPin> findByConnectorIdOrderByPinNumber(Long connectorId);

    @Query("SELECT p FROM DcPin p WHERE p.destinationPin.id = :destinationPinId")
    List<DcPin> findByDestinationPinId(@Param("destinationPinId") Long destinationPinId);
}
