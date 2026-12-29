package com.company.usercreation.Services;

import com.company.usercreation.model.DcConnector;
import com.company.usercreation.model.DcPin;
import com.company.usercreation.repository.DcConnectorRepository;
import com.company.usercreation.repository.DcPinRepository;
import com.company.usercreation.repository.DcProjectRepository;
import com.company.usercreation.repository.DcSubsystemRepository;
import com.company.usercreation.repository.DcUnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatacardEditorServiceTest {

    @Mock
    private DcProjectRepository projectRepository;
    @Mock
    private DcSubsystemRepository subsystemRepository;
    @Mock
    private DcUnitRepository unitRepository;
    @Mock
    private DcConnectorRepository connectorRepository;
    @Mock
    private DcPinRepository pinRepository;

    @InjectMocks
    private DatacardEditorService datacardEditorService;

    @InjectMocks
    private DatacardPinService datacardPinService;

    @Test
    void updateUsedPinsAcceptsValueWithinMaxRange() {
        DcConnector connector = new DcConnector();
        connector.setNoOfPins("25");

        when(connectorRepository.findById(7L)).thenReturn(Optional.of(connector));
        when(connectorRepository.save(any(DcConnector.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DcConnector saved = datacardEditorService.updateUsedPins(7L, 10);

        assertEquals(10, saved.getUsedPins());
        verify(connectorRepository).save(connector);
    }

    @Test
    void updateUsedPinsRejectsValueOutsideRange() {
        DcConnector connector = new DcConnector();
        connector.setNoOfPins("9");

        when(connectorRepository.findById(9L)).thenReturn(Optional.of(connector));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> datacardEditorService.updateUsedPins(9L, 12)
        );

        assertEquals("Used Pins must be between 1 and 9.", ex.getMessage());
    }

    @Test
    void batchSavePinsForConnectorSavesAllValidConnectorPins() {
        DcPin pin1 = createPin(1L, "1");
        DcPin pin2 = createPin(2L, "2");
        DcPin pin3 = createPin(3L, "3");
        when(pinRepository.findByConnectorIdOrderByPinNumber(5L)).thenReturn(List.of(pin1, pin2, pin3));

        DcPin submittedPin1 = createPin(1L, "1");
        submittedPin1.setSignalVal("Signal1");
        DcPin submittedPin2 = createPin(2L, "2");
        submittedPin2.setSignalVal("Signal2");
        DcPin submittedPin3 = createPin(3L, "3");
        submittedPin3.setSignalVal("Signal3");

        when(pinRepository.findById(1L)).thenReturn(Optional.of(createPin(1L, "1")));
        when(pinRepository.findById(2L)).thenReturn(Optional.of(createPin(2L, "2")));
        when(pinRepository.findById(3L)).thenReturn(Optional.of(createPin(3L, "3")));

        assertDoesNotThrow(() -> datacardPinService.batchSavePinsForConnector(
                5L,
                List.of(submittedPin1, submittedPin2, submittedPin3)
        ));

        verify(pinRepository, atLeastOnce()).findById(1L);
        verify(pinRepository, atLeastOnce()).findById(2L);
        verify(pinRepository, atLeastOnce()).findById(3L);
    }

    @Test
    void destinationIdBindingRetainsSubmittedValues() {
        DcPin pin = new DcPin();

        pin.setDestinationConnectorId(101L);
        pin.setDestinationPinId(202L);

        assertEquals(101L, pin.getDestinationConnectorId());
        assertEquals(202L, pin.getDestinationPinId());
    }

    @Test
    void batchSavePinsForConnectorSetsReciprocalDestinationLink() {
        DcConnector connectorA = new DcConnector();
        connectorA.setConnectorCode("A");
        DcConnector connectorB = new DcConnector();
        connectorB.setConnectorCode("B");

        DcPin sourceExisting = createPin(50L, "50");
        sourceExisting.setConnector(connectorA);
        DcPin targetExisting = createPin(3L, "03");
        targetExisting.setConnector(connectorB);

        DcPin submittedSource = createPin(50L, "50");
        submittedSource.setDestinationConnectorId(2L);
        submittedSource.setDestinationPinId(3L);

        when(pinRepository.findByConnectorIdOrderByPinNumber(10L)).thenReturn(List.of(sourceExisting));
        when(pinRepository.findById(50L)).thenReturn(Optional.of(sourceExisting));
        when(pinRepository.findById(3L)).thenReturn(Optional.of(targetExisting));
        when(connectorRepository.findById(2L)).thenReturn(Optional.of(connectorB));

        assertDoesNotThrow(() -> datacardPinService.batchSavePinsForConnector(10L, List.of(submittedSource)));

        assertEquals(targetExisting, sourceExisting.getDestinationPin());
        assertEquals(connectorB, sourceExisting.getDestinationConnector());
        assertEquals(sourceExisting, targetExisting.getDestinationPin());
        assertEquals(connectorA, targetExisting.getDestinationConnector());
    }

    @Test
    void batchSavePinsIgnoresTransientConnectorFromSubmittedFormBinding() {
        DcConnector connectorA = new DcConnector();
        connectorA.setConnectorCode("A");

        DcConnector connectorB = new DcConnector();
        connectorB.setConnectorCode("B");

        DcPin sourceExisting = createPin(50L, "50");
        sourceExisting.setConnector(connectorA);

        DcPin targetExisting = createPin(3L, "03");
        targetExisting.setConnector(connectorB);

        DcPin submittedSource = createPin(50L, "50");
        submittedSource.setConnector(new DcConnector());
        submittedSource.setDestinationConnectorId(2L);
        submittedSource.setDestinationPinId(3L);

        when(pinRepository.findByConnectorIdOrderByPinNumber(10L)).thenReturn(List.of(sourceExisting));
        when(pinRepository.findById(50L)).thenReturn(Optional.of(sourceExisting));
        when(pinRepository.findById(3L)).thenReturn(Optional.of(targetExisting));
        when(connectorRepository.findById(2L)).thenReturn(Optional.of(connectorB));
        when(pinRepository.findByDestinationPinId(3L)).thenReturn(List.of());

        assertDoesNotThrow(() -> datacardPinService.batchSavePinsForConnector(10L, List.of(submittedSource)));

        assertEquals(targetExisting, sourceExisting.getDestinationPin());
        assertEquals(connectorB, sourceExisting.getDestinationConnector());
        assertEquals(sourceExisting, targetExisting.getDestinationPin());
        assertEquals(connectorA, targetExisting.getDestinationConnector());
    }

    @Test
    void multipleUpdatesToPinDestinationGloballySyncsAllAffectedPins() {
        // Setup connectors (without direct ID setting, use in mock returns)
        DcConnector connectorA = new DcConnector();
        connectorA.setConnectorCode("A");

        DcConnector connectorB = new DcConnector();
        connectorB.setConnectorCode("B");

        DcConnector connectorC = new DcConnector();
        connectorC.setConnectorCode("C");

        // Setup pins
        DcPin pinA50 = createPin(50L, "50");
        pinA50.setConnector(connectorA);

        DcPin pinB03 = createPin(3L, "03");
        pinB03.setConnector(connectorB);

        DcPin pinC04 = createPin(4L, "04");
        pinC04.setConnector(connectorC);

        // FIRST SAVE: A-50 -> B-03
        DcPin submitA50First = createPin(50L, "50");
        submitA50First.setDestinationConnectorId(2L);
        submitA50First.setDestinationPinId(3L);

        when(pinRepository.findByConnectorIdOrderByPinNumber(1L)).thenReturn(List.of(pinA50));
        when(pinRepository.findById(50L)).thenReturn(Optional.of(pinA50));
        when(pinRepository.findById(3L)).thenReturn(Optional.of(pinB03));
        when(connectorRepository.findById(2L)).thenReturn(Optional.of(connectorB));
        when(pinRepository.findByDestinationPinId(3L)).thenReturn(List.of());

        datacardPinService.batchSavePinsForConnector(1L, List.of(submitA50First));

        // Verify first state: A-50 -> B-03 and B-03 -> A-50
        assertEquals(pinB03, pinA50.getDestinationPin());
        assertEquals(connectorB, pinA50.getDestinationConnector());
        assertEquals(pinA50, pinB03.getDestinationPin());
        assertEquals(connectorA, pinB03.getDestinationConnector());

        // SECOND SAVE: A-50 -> C-04 (change destination from B to C)
        DcPin submitA50Second = createPin(50L, "50");
        submitA50Second.setDestinationConnectorId(3L);
        submitA50Second.setDestinationPinId(4L);

        // Setup fresh pin states for second call
        // After first save, we need mocks to return updated states
        when(pinRepository.findById(50L)).thenReturn(Optional.of(pinA50));
        when(pinRepository.findById(4L)).thenReturn(Optional.of(pinC04));
        when(connectorRepository.findById(3L)).thenReturn(Optional.of(connectorC));
        when(pinRepository.findByDestinationPinId(4L)).thenReturn(List.of());
        datacardPinService.batchSavePinsForConnector(1L, List.of(submitA50Second));

        // Verify second state: 
        // A-50 -> C-04 (new destination)
        assertEquals(pinC04, pinA50.getDestinationPin());
        assertEquals(connectorC, pinA50.getDestinationConnector());
        
        // C-04 -> A-50 (reciprocal set)
        assertEquals(pinA50, pinC04.getDestinationPin());
        assertEquals(connectorA, pinC04.getDestinationConnector());
        
        // B-03 should be cleared because it is no longer the destination.
        assertNull(pinB03.getDestinationPin());
        assertNull(pinB03.getDestinationConnector());
        assertEquals(pinC04, pinA50.getDestinationPin(), "A-50 should point to C-04 after second update");
    }

    private DcPin createPin(Long id, String pinNumber) {
        DcPin pin = new DcPin();
        pin.setId(id);
        pin.setPinNumber(pinNumber);
        return pin;
    }
}
