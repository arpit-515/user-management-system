package com.company.usercreation.Services;

import com.company.usercreation.model.DcConnector;
import com.company.usercreation.model.DcPin;
import com.company.usercreation.repository.DcConnectorRepository;
import com.company.usercreation.repository.DcPinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DatacardPinService {

    private final DcPinRepository dcPinRepository;
    private final DcConnectorRepository dcConnectorRepository;

    public DatacardPinService(DcPinRepository dcPinRepository, DcConnectorRepository dcConnectorRepository) {
        this.dcPinRepository = dcPinRepository;
        this.dcConnectorRepository = dcConnectorRepository;
    }

    public List<DcPin> getPinsByConnectorId(Long connectorId) {
        return dcPinRepository.findByConnectorIdOrderByPinNumber(connectorId);
    }

    public List<DcPin> getPinsByConnectorId(Long connectorId, int limitPins) {
        return dcPinRepository.findByConnectorIdOrderByPinNumberAsc(connectorId).stream()
                .filter(pin -> parsePinNumber(pin.getPinNumber()) <= limitPins)
                .toList();
    }

    public List<DcConnector> getAllConnectorsInProject(Long projectId) {
        return dcConnectorRepository.findAllByProjectId(projectId);
    }

    public DcConnector getConnectorById(Long connectorId) {
        return dcConnectorRepository.findById(connectorId)
                .orElseThrow(() -> new IllegalArgumentException("Connector not found with ID: " + connectorId));
    }

    @Transactional
    public void batchSavePins(List<DcPin> pins) {
        // Collect all pins being updated and their new destination states
        Map<Long, DcPin> submittedPinsById = new HashMap<>();
        Map<Long, DcPin> newDestinationPins = new HashMap<>();
        Map<Long, DcPin> savedPinsById = new HashMap<>();

        for (DcPin pin : pins) {
            if (pin.getId() == null) {
                throw new IllegalArgumentException("Pin ID is required for update. Please ensure all pins have valid IDs.");
            }
            submittedPinsById.put(pin.getId(), pin);

            // Collect destination pins for reciprocal reference
            if (pin.getDestinationPinId() != null) {
                DcPin destPin = dcPinRepository.findById(pin.getDestinationPinId()).orElse(null);
                if (destPin != null) {
                    newDestinationPins.put(pin.getDestinationPinId(), pin);
                }
            }
        }

        // PHASE 1: Load current state and identify pins that need cleanup
        Set<Long> affectedPinIds = new HashSet<>();
        Map<Long, DcPin> allAffectedPins = new HashMap<>();

        for (Long pinId : submittedPinsById.keySet()) {
            DcPin existing = dcPinRepository.findById(pinId).orElse(null);
            if (existing != null) {
                affectedPinIds.add(pinId);
                allAffectedPins.put(pinId, existing);
                
                // Any pin that currently has this pin as destination is also affected
                if (existing.getDestinationPin() != null) {
                    affectedPinIds.add(existing.getDestinationPin().getId());
                }
            }
        }

        // Load all pins that currently have this connector's pins as destinations (back-references)
        for (Long destPinId : newDestinationPins.keySet()) {
            List<DcPin> backRefs = dcPinRepository.findByDestinationPinId(destPinId);
            for (DcPin backRef : backRefs) {
                if (!submittedPinsById.containsKey(backRef.getId())) {
                    affectedPinIds.add(backRef.getId());
                }
            }
        }

        // Load ALL affected pins from DB to ensure we have current state
        Map<Long, DcPin> dbPins = new HashMap<>();
        for (Long pinId : affectedPinIds) {
            dcPinRepository.findById(pinId).ifPresent(p -> dbPins.put(pinId, p));
        }

        // PHASE 2: Clear stale back-references
        // For each pin that's in the DB but NOT in the new destinations, clear its destination if it points to a submitted pin
        for (DcPin dbPin : dbPins.values()) {
            if (dbPin.getDestinationPin() != null && submittedPinsById.containsKey(dbPin.getDestinationPin().getId())) {
                // This pin points to a submitted pin that no longer exists as destination
                // Only clear if the destination pin is not in newDestinationPins (wasn't in submission)
                if (!newDestinationPins.containsKey(dbPin.getId())) {
                    dbPin.setDestinationConnector(null);
                    dbPin.setDestinationPin(null);
                    dcPinRepository.save(dbPin);
                }
            }
        }

        // PHASE 3: Update submitted pins with their new fields and destinations
        for (DcPin submitPin : pins) {
            DcPin existingPin = dcPinRepository.findById(submitPin.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Pin not found with ID: " + submitPin.getId()));

            // Update all editable fields
            existingPin.setPinNumber(submitPin.getPinNumber());
            existingPin.setSignalVal(submitPin.getSignalVal());
            existingPin.setAmplitude(submitPin.getAmplitude());
            existingPin.setFunctionalDescription(submitPin.getFunctionalDescription());
            existingPin.setRoute(submitPin.getRoute());
            existingPin.setWire(submitPin.getWire());
            existingPin.setGauge(submitPin.getGauge());
            existingPin.setPatch1(submitPin.getPatch1());
            existingPin.setPatch2(submitPin.getPatch2());
            existingPin.setPatch3(submitPin.getPatch3());
            existingPin.setNotConnected(submitPin.getNotConnected() != null ? submitPin.getNotConnected() : false);

            DcConnector destinationConnector = null;
            DcPin destinationPin = null;

            // Handle destination connector
            if (submitPin.getDestinationConnectorId() != null) {
                destinationConnector = dcConnectorRepository.findById(submitPin.getDestinationConnectorId())
                        .orElse(null);
            }
            existingPin.setDestinationConnector(destinationConnector);

            // Handle destination pin
            if (submitPin.getDestinationPinId() != null) {
                destinationPin = dcPinRepository.findById(submitPin.getDestinationPinId())
                        .orElse(null);
            }
            existingPin.setDestinationPin(destinationPin);

            dcPinRepository.save(existingPin);
            savedPinsById.put(existingPin.getId(), existingPin);
        }

        // PHASE 4: Apply reciprocal links (bidirectional consistency)
        // For each destination pin, set its back-reference to point to the source pin
        for (Map.Entry<Long, DcPin> entry : newDestinationPins.entrySet()) {
            Long destPinId = entry.getKey();
            DcPin submittedSourcePin = entry.getValue();
            DcPin managedSourcePin = savedPinsById.get(submittedSourcePin.getId());

            DcPin destPin = dcPinRepository.findById(destPinId).orElse(null);
            if (destPin != null && managedSourcePin != null && !destPin.getId().equals(managedSourcePin.getId())) {
                destPin.setDestinationConnector(managedSourcePin.getConnector());
                destPin.setDestinationPin(managedSourcePin);
                dcPinRepository.save(destPin);
            }
        }
    }

    @Transactional
    public void batchSavePinsForConnector(Long connectorId, List<DcPin> pins) {
        if (pins == null || pins.isEmpty()) {
            return;
        }

        // Get all valid pins for this connector
        Set<Long> validPinIds = new HashSet<>(
                getPinsByConnectorId(connectorId).stream()
                        .map(DcPin::getId)
                        .toList()
        );

        // Filter to only pins that belong to this connector
        List<DcPin> validPins = pins.stream()
                .filter(pin -> pin.getId() != null && validPinIds.contains(pin.getId()))
                .toList();

        if (validPins.isEmpty()) {
            return;
        }

        batchSavePins(validPins);
    }

    public int countUsedPins(Long connectorId) {
        List<DcPin> pins = dcPinRepository.findByConnectorIdOrderByPinNumber(connectorId);
        return (int) pins.stream()
                .filter(pin -> pin.getSignalVal() != null && !pin.getSignalVal().trim().isEmpty())
                .count();
    }

    private int parsePinNumber(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception ex) {
            return Integer.MAX_VALUE;
        }
    }
}
