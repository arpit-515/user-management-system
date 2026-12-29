package com.company.usercreation.controller;

import com.company.usercreation.Services.DatacardEditorService;
import com.company.usercreation.Services.DatacardPinService;
import com.company.usercreation.dto.PinListWrapper;
import com.company.usercreation.model.DcConnector;
import com.company.usercreation.model.DcProject;
import com.company.usercreation.model.DcSubsystem;
import com.company.usercreation.model.DcPin;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.company.usercreation.dto.DatacardExportDto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/datacard")
public class DatacardEditorController {

    private static final String NEW_OPTION_TOKEN = "__NEW__";
    private static final Logger log = LoggerFactory.getLogger(DatacardEditorController.class);
    private final DatacardEditorService datacardEditorService;
    private final DatacardPinService datacardPinService;

    public DatacardEditorController(DatacardEditorService datacardEditorService,
            DatacardPinService datacardPinService) {
        this.datacardEditorService = datacardEditorService;
        this.datacardPinService = datacardPinService;
    }

    @GetMapping("/home")
    public String datacardHome(HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        return "datacard_home";
    }

    @GetMapping("/project/new")
    public String createProjectPageAlias(HttpSession session, Model model) {
        return createProjectPage(session, model);
    }

    @GetMapping("/project")
    public String projectRedirect(HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        return "redirect:/admin/datacard/projects/new";
    }

    @GetMapping("/projects/new")
    public String createProjectPage(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("projects", datacardEditorService.listProjects());
        return "admin-create-project";
    }

    @PostMapping("/projects")
    public String createProject(@RequestParam String projectName,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            DcProject project = datacardEditorService.createProject(projectName);
            redirectAttributes.addFlashAttribute("success", "Project created: " + project.getName());
            return "redirect:/admin/datacard/connectors/new?projectId=" + project.getId();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/datacard/projects/new";
        }
    }

    @GetMapping("/eid/new")
    public String createEidMenu(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("projects", datacardEditorService.listProjects());
        return "admin-eid-datacard-menu";
    }

    @GetMapping("/connectors/new")
    public String addConnectorPage(@RequestParam(required = false) Long projectId,
            HttpSession session,
            Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        List<DcProject> projects = datacardEditorService.listProjects();
        model.addAttribute("projects", projects);
        model.addAttribute("panels", List.of("MAIN", "SIDE", "TOP", "BOTTOM"));
        model.addAttribute("types", List.of("ELECTRICAL", "RF", "DATA", "POWER"));
        model.addAttribute("polarities", List.of("MALE", "FEMALE", "BI-DIRECTIONAL"));
        model.addAttribute("pinCounts", List.of(9, 15, 25, 37, 50, 78));

        Long selectedProjectId = projectId;
        if (selectedProjectId == null && !projects.isEmpty()) {
            selectedProjectId = projects.get(0).getId();
        }
        model.addAttribute("selectedProjectId", selectedProjectId);
        model.addAttribute("newOptionToken", NEW_OPTION_TOKEN);

        if (selectedProjectId != null) {
            model.addAttribute("subsystems", datacardEditorService.listSubsystems(selectedProjectId));
        } else {
            model.addAttribute("subsystems", List.of());
        }
        model.addAttribute("units", List.of());
        return "admin-add-new-connector";
    }

    @GetMapping("/connector/new")
    public String addConnectorPageAlias(@RequestParam(required = false) Long projectId,
            HttpSession session,
            Model model) {
        return addConnectorPage(projectId, session, model);
    }

    @GetMapping("/connectors")
    public String connectorsRedirect(@RequestParam(required = false) Long projectId,
            HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        if (projectId != null) {
            return "redirect:/admin/datacard/connectors/new?projectId=" + projectId;
        }
        return "redirect:/admin/datacard/connectors/new";
    }

    @GetMapping("/manage")
    public String manageDatacards(@RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long subsystemId,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            List<DcProject> projects = datacardEditorService.listProjects();
            List<DcSubsystem> subsystemOptions = projectId != null
                    ? datacardEditorService.listSubsystems(projectId)
                    : List.of();

            Page<DcConnector> connectorPage = datacardEditorService.listConnectorsForManagement(projectId, subsystemId,
                    page, 10);
            model.addAttribute("projects", projects);
            model.addAttribute("subsystemOptions", subsystemOptions);
            model.addAttribute("connectorPage", connectorPage);
            model.addAttribute("connectors", connectorPage.getContent());
            model.addAttribute("usedPinsOptions", connectorPage.getContent().stream()
                    .collect(Collectors.toMap(
                            DcConnector::getId,
                            connector -> {
                                try {
                                    return java.util.stream.IntStream
                                            .rangeClosed(1, datacardEditorService.parseMaxPins(connector))
                                            .boxed()
                                            .toList();
                                } catch (IllegalArgumentException ex) {
                                    return List.of();
                                }
                            })));
            model.addAttribute("selectedProjectId", projectId);
            model.addAttribute("selectedSubsystemId", subsystemId);
            model.addAttribute("currentPage", connectorPage.getNumber());
            model.addAttribute("totalPages", connectorPage.getTotalPages());
        } catch (RuntimeException ex) {
            log.error("Failed to load datacard manage page", ex);
            model.addAttribute("projects", datacardEditorService.listProjects());
            model.addAttribute("subsystemOptions", List.of());
            model.addAttribute("connectors", List.of());
            model.addAttribute("selectedProjectId", projectId);
            model.addAttribute("selectedSubsystemId", subsystemId);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 0);
            model.addAttribute("error", true);
        }
        return "admin-manage-datacards";
    }

    @PostMapping("/connector/{id}/used-pins")
    public String updateUsedPins(@PathVariable Long id,
            @RequestParam Integer usedPins,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long subsystemId,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        if (projectId != null) {
            redirectAttributes.addAttribute("projectId", projectId);
        }
        if (subsystemId != null) {
            redirectAttributes.addAttribute("subsystemId", subsystemId);
        }
        redirectAttributes.addAttribute("page", Math.max(page, 0));

        try {
            datacardEditorService.updateUsedPins(id, usedPins);
            redirectAttributes.addFlashAttribute("success", "Used Pins updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/datacard/manage";
    }

    @PostMapping("/connectors")
    public String addConnector(@RequestParam Long projectId,
            @RequestParam String subsystemSelection,
            @RequestParam(required = false) String newSubsystemName,
            @RequestParam String subIdCode,
            @RequestParam String unitSelection,
            @RequestParam(required = false) String newUnitDescription,
            @RequestParam String unitIdCode,
            @RequestParam String panelType,
            @RequestParam String connectorCode,
            @RequestParam String type,
            @RequestParam String polarity,
            @RequestParam String noOfPins,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            Long subsystemId = parseIdSelection(subsystemSelection);
            Long unitId = parseIdSelection(unitSelection);
            datacardEditorService.addConnector(new DatacardEditorService.AddConnectorRequest(
                    projectId,
                    subsystemId,
                    subsystemId == null ? newSubsystemName : null,
                    subIdCode,
                    unitId,
                    unitId == null ? newUnitDescription : null,
                    unitIdCode,
                    panelType,
                    connectorCode,
                    type,
                    polarity,
                    noOfPins));

            redirectAttributes.addFlashAttribute("success", "Connector added successfully.");
            return "redirect:/admin/datacard/connectors/new?projectId=" + projectId;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/datacard/connectors/new?projectId=" + projectId;
        }
    }

    @PostMapping("/connector/delete/{id}")
    public String deleteConnector(@PathVariable Long id,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long subsystemId,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        if (projectId != null) {
            redirectAttributes.addAttribute("projectId", projectId);
        }
        if (subsystemId != null) {
            redirectAttributes.addAttribute("subsystemId", subsystemId);
        }
        redirectAttributes.addAttribute("page", Math.max(page, 0));

        try {
            datacardEditorService.deleteConnector(id);
            redirectAttributes.addFlashAttribute("success", "Datacard deleted successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete datacard: " + ex.getMessage());
        }
        return "redirect:/admin/datacard/manage";
    }

    @GetMapping("/api/projects/{projectId}/subsystems")
    @ResponseBody
    public List<Map<String, Object>> fetchSubsystems(@PathVariable Long projectId, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            throw new IllegalArgumentException("Unauthorized.");
        }
        return datacardEditorService.listSubsystems(projectId).stream().map(subsystem -> {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", subsystem.getId());
            data.put("name", subsystem.getName());
            data.put("subIdCode", subsystem.getSubIdCode());
            return data;
        }).toList();
    }

    @GetMapping("/api/subsystems/{subsystemId}/units")
    @ResponseBody
    public List<Map<String, Object>> fetchUnits(@PathVariable Long subsystemId, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            throw new IllegalArgumentException("Unauthorized.");
        }
        return datacardEditorService.listUnits(subsystemId).stream().map(unit -> {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", unit.getId());
            data.put("description", unit.getDescription());
            data.put("unitIdCode", unit.getUnitIdCode());
            data.put("panelType", unit.getPanel());
            return data;
        }).toList();
    }

    @GetMapping("/api/projects/{projectId}/tree")
    @ResponseBody
    public DatacardEditorService.TreeNode fetchTree(@PathVariable Long projectId, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            throw new IllegalArgumentException("Unauthorized.");
        }
        return datacardEditorService.buildTree(projectId);
    }

    // EID Editor Endpoints
    @GetMapping("/eid/editor/{connectorId}")
    public String eidEditor(@PathVariable Long connectorId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            DcConnector connector = datacardPinService.getConnectorById(connectorId);

            // Load all pins for this connector (no limit)
            List<DcPin> pins = datacardPinService.getPinsByConnectorId(connectorId);
            Long projectId = connector.getUnit().getSubsystem().getProject().getId();
            List<DcConnector> allConnectors = datacardPinService.getAllConnectorsInProject(projectId);

            model.addAttribute("connector", connector);
            model.addAttribute("pins", pins);
            model.addAttribute("allConnectors", allConnectors);

            return "eid_editor";
        } catch (Exception ex) {
            log.error("Failed to load EID editor for connector " + connectorId, ex);
            model.addAttribute("error", "Failed to load EID editor: " + ex.getMessage());
            return "error";
        }
    }

    @GetMapping("/api/connectors/{connectorId}/export")
    @ResponseBody
    public DatacardExportDto exportConnector(
            @PathVariable Long connectorId,
            HttpSession session) {

        if (!isAdminLoggedIn(session)) {
            throw new IllegalArgumentException("Unauthorized.");
        }

        return datacardEditorService.exportConnector(connectorId);
    }

    @GetMapping("/api/connectors/{connectorId}/pins")
    @ResponseBody
    public List<Map<String, Object>> getPinsByConnector(@PathVariable Long connectorId, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            throw new IllegalArgumentException("Unauthorized.");
        }

        List<DcPin> pins = datacardPinService.getPinsByConnectorId(connectorId);
        return pins.stream().map(pin -> {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", pin.getId());
            data.put("pinNumber", pin.getPinNumber());
            return data;
        }).toList();
    }

    @PostMapping("/eid/save")
    public String saveEidData(@ModelAttribute PinListWrapper wrapper,
            @RequestParam Long connectorId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            datacardPinService.batchSavePinsForConnector(connectorId, wrapper.getPins());
            redirectAttributes.addFlashAttribute("success", "EID data saved successfully!");
            return "redirect:/admin/datacard/eid/editor/" + connectorId;
        } catch (Exception ex) {
            log.error("Failed to save EID data", ex);
            redirectAttributes.addFlashAttribute("error", "Failed to save: " + ex.getMessage());
            return "redirect:/admin/datacard/eid/editor/" + connectorId;
        }
    }

    private boolean isAdminLoggedIn(HttpSession session) {
        return session.getAttribute("ADMIN_ID") != null;
    }

    private Long parseIdSelection(String value) {
        if (value == null || value.isBlank() || NEW_OPTION_TOKEN.equals(value)) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid selection value.");
        }
    }
}
