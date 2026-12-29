package com.company.usercreation.controller;

import com.company.usercreation.Services.DatacardEditorService;
import com.company.usercreation.Services.DatacardPinService;
import com.company.usercreation.model.DcConnector;
import com.company.usercreation.model.DcPin;
import com.company.usercreation.model.DcProject;
import com.company.usercreation.model.DcSubsystem;
import com.company.usercreation.model.DcUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatacardEditorControllerTest {

    @Mock
    private DatacardEditorService datacardEditorService;

    @Mock
    private DatacardPinService datacardPinService;

    @InjectMocks
    private DatacardEditorController controller;

    @Test
    void eidEditorLoadsAllPinsForConnector() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("ADMIN_ID", 1L);

        DcProject project = new DcProject();
        project.setName("Project A");
        ReflectionTestUtils.setField(project, "id", 11L);

        DcSubsystem subsystem = new DcSubsystem();
        subsystem.setName("Subsystem A");
        subsystem.setProject(project);
        ReflectionTestUtils.setField(subsystem, "id", 22L);

        DcUnit unit = new DcUnit();
        unit.setDescription("Unit A");
        unit.setSubsystem(subsystem);
        ReflectionTestUtils.setField(unit, "id", 33L);

        DcConnector connector = new DcConnector();
        connector.setUnit(unit);
        connector.setConnectorCode("J1");
        ReflectionTestUtils.setField(connector, "id", 44L);

        List<DcPin> allPins = List.of(createPin(1L, "1"), createPin(2L, "2"), createPin(3L, "3"));

        when(datacardPinService.getConnectorById(44L)).thenReturn(connector);
        when(datacardPinService.getPinsByConnectorId(44L)).thenReturn(allPins);
        when(datacardPinService.getAllConnectorsInProject(11L)).thenReturn(List.of());

        Model model = new ExtendedModelMap();
        String viewName = controller.eidEditor(44L, session, model, new RedirectAttributesModelMap());

        assertEquals("eid_editor", viewName);
        assertEquals(allPins, model.getAttribute("pins"));
        verify(datacardPinService).getPinsByConnectorId(44L);
        verify(datacardPinService).getConnectorById(44L);
    }

    @Test
    void getPinsByConnectorReturnsAllPins() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("ADMIN_ID", 1L);

        List<DcPin> allPins = List.of(createPin(11L, "1"), createPin(12L, "2"), createPin(13L, "3"));
        when(datacardPinService.getPinsByConnectorId(99L)).thenReturn(allPins);

        List<Map<String, Object>> result = controller.getPinsByConnector(99L, session);

        assertEquals(3, result.size());
        assertEquals(11L, result.get(0).get("id"));
        assertEquals("1", result.get(0).get("pinNumber"));
        verify(datacardPinService).getPinsByConnectorId(99L);
        verify(datacardPinService, never()).getConnectorById(99L);
    }

    private DcPin createPin(Long id, String pinNumber) {
        DcPin pin = new DcPin();
        pin.setId(id);
        pin.setPinNumber(pinNumber);
        return pin;
    }
}