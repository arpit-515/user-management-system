package com.company.usercreation.Services;

import com.company.usercreation.model.DcConnector;
import com.company.usercreation.model.DcPin;
import com.company.usercreation.model.DcProject;
import com.company.usercreation.model.DcSubsystem;
import com.company.usercreation.model.DcUnit;
import com.company.usercreation.repository.DcConnectorRepository;
import com.company.usercreation.repository.DcPinRepository;
import com.company.usercreation.repository.DcProjectRepository;
import com.company.usercreation.repository.DcSubsystemRepository;
import com.company.usercreation.repository.DcUnitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.usercreation.dto.DatacardExportDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DatacardEditorService {

    private final DcProjectRepository projectRepository;
    private final DcSubsystemRepository subsystemRepository;
    private final DcUnitRepository unitRepository;
    private final DcConnectorRepository connectorRepository;
    private final DcPinRepository pinRepository;

    public DatacardEditorService(DcProjectRepository projectRepository,
                                 DcSubsystemRepository subsystemRepository,
                                 DcUnitRepository unitRepository,
                                 DcConnectorRepository connectorRepository,
                                 DcPinRepository pinRepository) {
        this.projectRepository = projectRepository;
        this.subsystemRepository = subsystemRepository;
        this.unitRepository = unitRepository;
        this.connectorRepository = connectorRepository;
        this.pinRepository = pinRepository;
    }

    @Transactional
    public DcProject createProject(String projectName) {
        String cleaned = requireText(projectName, "Project Name");
        projectRepository.findByNameIgnoreCase(cleaned).ifPresent(existing -> {
            throw new IllegalArgumentException("Project already exists: " + existing.getName());
        });

        DcProject project = new DcProject();
        project.setName(cleaned);
        return projectRepository.save(project);
    }

    @Transactional
    public DcConnector addConnector(AddConnectorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Connector request is required.");
        }

        Long projectId = request.projectId();
        if (projectId == null) {
            throw new IllegalArgumentException("Project is required.");
        }

        DcProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));

        DcSubsystem subsystem = resolveSubsystem(project, request);
        DcUnit unit = resolveUnit(subsystem, request);

        DcConnector connector = new DcConnector();
        connector.setUnit(unit);
        connector.setConnectorCode(requireText(request.connectorCode(), "Connector Code"));
        connector.setType(requireText(request.type(), "Type"));
        connector.setPolarity(requireText(request.polarity(), "Polarity"));
        connector.setNoOfPins(requireText(request.noOfPins(), "No. of Pins"));

        DcConnector savedConnector = connectorRepository.save(connector);
        
        // Auto-create blank pins based on noOfPins
        createBlankPins(savedConnector);
        
        return savedConnector;
    }

    public List<DcProject> listProjects() {
        List<DcProject> projects = projectRepository.findAll();
        projects.sort(Comparator.comparing(DcProject::getName, String.CASE_INSENSITIVE_ORDER));
        return projects;
    }

    public List<DcSubsystem> listSubsystems(Long projectId) {
        return subsystemRepository.findByProjectIdOrderByNameAsc(projectId);
    }

    public List<DcUnit> listUnits(Long subsystemId) {
        return unitRepository.findBySubsystemIdOrderByDescriptionAsc(subsystemId);
    }

    public Page<DcConnector> listConnectorsForManagement(Long projectId, Long subsystemId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        return connectorRepository.findManagePage(projectId, subsystemId, PageRequest.of(safePage, safeSize));
    }

    @Transactional
    public DcConnector updateUsedPins(Long connectorId, Integer usedPins) {
        if (usedPins == null) {
            throw new IllegalArgumentException("Used Pins is required.");
        }

        DcConnector connector = connectorRepository.findById(connectorId)
                .orElseThrow(() -> new IllegalArgumentException("Connector not found."));

        int maxPins = parseMaxPins(connector);
        if (usedPins < 1 || usedPins > maxPins) {
            throw new IllegalArgumentException("Used Pins must be between 1 and " + maxPins + ".");
        }

        connector.setUsedPins(usedPins);
        return connectorRepository.save(connector);
    }

    @Transactional
    public void deleteConnector(Long connectorId) {
        DcConnector connector = connectorRepository.findById(connectorId)
                .orElseThrow(() -> new IllegalArgumentException("Connector not found."));

        // Delete all pins associated with this connector first
        List<DcPin> pins = pinRepository.findByConnectorIdOrderByPinNumber(connectorId);
        pinRepository.deleteAll(pins);

        // Now delete the connector
        connectorRepository.delete(connector);
        }

        @Transactional(readOnly = true)
        public DatacardExportDto exportConnector(Long connectorId) {
        DcConnector connector = connectorRepository.findById(connectorId)
            .orElseThrow(() ->
                new IllegalArgumentException("Connector not found: " + connectorId));

        DcUnit unit = connector.getUnit();
        DcSubsystem subsystem = unit.getSubsystem();
        DcProject project = subsystem.getProject();

        List<DatacardExportDto.PinExportDto> pins =
            pinRepository.findByConnectorIdOrderByPinNumber(connectorId)
                .stream()
                .map(pin -> new DatacardExportDto.PinExportDto(
                    pin.getId(),
                    pin.getPinNumber(),
                    pin.getSignalVal(),
                    pin.getAmplitude(),
                    pin.getFunctionalDescription(),
                    pin.getRoute(),
                    pin.getWire(),
                    pin.getGauge(),
                    pin.getPatch1(),
                    pin.getPatch2(),
                    pin.getPatch3(),
                    pin.getNotConnected()
                ))
                .toList();

        return new DatacardExportDto(
            project.getId(),
            project.getName(),
            subsystem.getId(),
            subsystem.getName(),
            subsystem.getSubIdCode(),
            unit.getId(),
            unit.getDescription(),
            unit.getUnitIdCode(),
            unit.getPanel(),
            connector.getId(),
            connector.getConnectorCode(),
            connector.getType(),
            connector.getPolarity(),
            connector.getNoOfPins(),
            connector.getUsedPins(),
            pins
        );
        }

    public TreeNode buildTree(Long projectId) {
        DcProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));

        TreeNode projectNode = new TreeNode("project", project.getId(), project.getName());
        List<DcSubsystem> subsystems = subsystemRepository.findByProjectIdOrderByNameAsc(projectId);
        for (DcSubsystem subsystem : subsystems) {
            TreeNode subsystemNode = new TreeNode("subsystem", subsystem.getId(),
                    subsystem.getName() + " [" + subsystem.getSubIdCode() + "]");
            List<DcUnit> units = unitRepository.findBySubsystemIdOrderByDescriptionAsc(subsystem.getId());
            for (DcUnit unit : units) {
                TreeNode unitNode = new TreeNode("unit", unit.getId(),
                        unit.getDescription() + " [" + unit.getUnitIdCode() + "]");
                List<DcConnector> connectors = connectorRepository.findByUnitIdOrderByConnectorCodeAsc(unit.getId());
                for (DcConnector connector : connectors) {
                    unitNode.children().add(new TreeNode(
                            "connector",
                            connector.getId(),
                            connector.getConnectorCode() + " (" + connector.getType() + ", " + connector.getNoOfPins() + " Pins)"
                    ));
                }
                subsystemNode.children().add(unitNode);
            }
            projectNode.children().add(subsystemNode);
        }
        return projectNode;
    }

    private DcSubsystem resolveSubsystem(DcProject project, AddConnectorRequest request) {
        if (request.subsystemId() != null) {
            return subsystemRepository.findByIdAndProjectId(request.subsystemId(), project.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected Subsystem does not belong to project."));
        }

        String newSubsystemName = requireText(request.newSubsystemName(), "Subsystem");
        String subIdCode = requireText(request.subIdCode(), "Sub. ID");

        return subsystemRepository.findByProjectIdAndNameIgnoreCase(project.getId(), newSubsystemName)
                .orElseGet(() -> {
                    DcSubsystem subsystem = new DcSubsystem();
                    subsystem.setProject(project);
                    subsystem.setName(newSubsystemName);
                    subsystem.setSubIdCode(subIdCode);
                    return subsystemRepository.save(subsystem);
                });
    }

    private DcUnit resolveUnit(DcSubsystem subsystem, AddConnectorRequest request) {
        if (request.unitId() != null) {
            return unitRepository.findByIdAndSubsystemId(request.unitId(), subsystem.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected Unit does not belong to subsystem."));
        }

        String unitDescription = requireText(request.newUnitDescription(), "Unit Desc.");
        String unitIdCode = requireText(request.unitIdCode(), "Unit ID");
        String panel = requireText(request.panelType(), "Panel");

        return unitRepository.findBySubsystemIdAndDescriptionIgnoreCase(subsystem.getId(), unitDescription)
                .orElseGet(() -> {
                    DcUnit unit = new DcUnit();
                    unit.setSubsystem(subsystem);
                    unit.setDescription(unitDescription);
                    unit.setUnitIdCode(unitIdCode);
                    unit.setPanel(panel);
                    return unitRepository.save(unit);
                });
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    public int parseMaxPins(DcConnector connector) {
        String noOfPins = connector.getNoOfPins();
        if (noOfPins == null || noOfPins.trim().isEmpty()) {
            throw new IllegalArgumentException("Connector has no maximum pin count configured.");
        }
        try {
            int maxPins = Integer.parseInt(noOfPins.trim());
            if (maxPins < 1) {
                throw new IllegalArgumentException("Connector maximum pin count must be greater than 0.");
            }
            return maxPins;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Connector maximum pin count is invalid.");
        }
    }

    private void createBlankPins(DcConnector connector) {
        String noOfPinsStr = connector.getNoOfPins();
        if (noOfPinsStr == null || noOfPinsStr.trim().isEmpty()) {
            return;
        }

        int numPins;
        try {
            numPins = Integer.parseInt(noOfPinsStr.trim());
        } catch (NumberFormatException e) {
            return;
        }

        for (int i = 1; i <= numPins; i++) {
            DcPin pin = new DcPin();
            pin.setConnector(connector);
            // Format pin number with leading zeros (001, 002, ..., 010, ..., 100)
            pin.setPinNumber(String.format("%03d", i));
            pin.setNotConnected(false); // Default to connected
            // All other fields remain null (blank) and can be edited in EID editor
            pinRepository.save(pin);
        }
    }

    public record AddConnectorRequest(
            Long projectId,
            Long subsystemId,
            String newSubsystemName,
            String subIdCode,
            Long unitId,
            String newUnitDescription,
            String unitIdCode,
            String panelType,
            String connectorCode,
            String type,
            String polarity,
            String noOfPins
    ) {
    }

    public record TreeNode(String nodeType, Long nodeId, String label, List<TreeNode> children) {
        public TreeNode(String nodeType, Long nodeId, String label) {
            this(nodeType, nodeId, label, new ArrayList<>());
        }
    }
}
