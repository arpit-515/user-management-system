
package com.company.usercreation.dto;

import java.util.List;

public record DatacardExportDto(
        Long projectId,
        String projectName,
        Long subsystemId,
        String subsystemName,
        String subIdCode,
        Long unitId,
        String unitDescription,
        String unitIdCode,
        String panel,
        Long connectorId,
        String connectorCode,
        String type,
        String polarity,
        String noOfPins,
        Integer usedPins,
        List<PinExportDto> pins
) {
    public record PinExportDto(
            Long id,
            String pinNumber,
            String signalVal,
            String amplitude,
            String functionalDescription,
            String route,
            String wire,
            String gauge,
            String patch1,
            String patch2,
            String patch3,
            Boolean notConnected
    ) {}
}
