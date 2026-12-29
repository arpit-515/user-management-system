package com.company.usercreation.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(
        name = "dc_pin",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_connector_pin",
                columnNames = {"connector_id", "pin_number"}
        )
)
public class DcPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "connector_id", nullable = false)
    @JsonBackReference("connector-pins")
    private DcConnector connector;

    @Column(name = "pin_number", nullable = false, length = 10)
    private String pinNumber;

    @Column(name = "signal_val", length = 100)
    private String signalVal;

    @Column(name = "amplitude", length = 100)
    private String amplitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_connector_id")
    private DcConnector destinationConnector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_pin_id")
    private DcPin destinationPin;

    @Transient
    private Long destinationConnectorId;

    @Transient
    private Long destinationPinId;

    @Column(name = "functional_description", length = 255)
    private String functionalDescription;

    @Column(name = "route", length = 50)
    private String route;

    @Column(name = "wire", length = 50)
    private String wire;

    @Column(name = "gauge", length = 50)
    private String gauge;

    @Column(name = "patch1", length = 50)
    private String patch1;

    @Column(name = "patch2", length = 50)
    private String patch2;

    @Column(name = "patch3", length = 50)
    private String patch3;

    @Column(name = "not_connected")
    private Boolean notConnected;

    // Constructors
    public DcPin() {
    }

    public DcPin(DcConnector connector, String pinNumber) {
        this.connector = connector;
        this.pinNumber = pinNumber;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DcConnector getConnector() {
        return connector;
    }

    public void setConnector(DcConnector connector) {
        this.connector = connector;
    }

    public String getPinNumber() {
        return pinNumber;
    }

    public void setPinNumber(String pinNumber) {
        this.pinNumber = pinNumber;
    }

    public String getSignalVal() {
        return signalVal;
    }

    public void setSignalVal(String signalVal) {
        this.signalVal = signalVal;
    }

    public String getAmplitude() {
        return amplitude;
    }

    public void setAmplitude(String amplitude) {
        this.amplitude = amplitude;
    }

    public DcConnector getDestinationConnector() {
        return destinationConnector;
    }

    public void setDestinationConnector(DcConnector destinationConnector) {
        this.destinationConnector = destinationConnector;
    }

    public DcPin getDestinationPin() {
        return destinationPin;
    }

    public void setDestinationPin(DcPin destinationPin) {
        this.destinationPin = destinationPin;
    }

    public String getFunctionalDescription() {
        return functionalDescription;
    }

    public void setFunctionalDescription(String functionalDescription) {
        this.functionalDescription = functionalDescription;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getWire() {
        return wire;
    }

    public void setWire(String wire) {
        this.wire = wire;
    }

    public String getGauge() {
        return gauge;
    }

    public void setGauge(String gauge) {
        this.gauge = gauge;
    }

    public String getPatch1() {
        return patch1;
    }

    public void setPatch1(String patch1) {
        this.patch1 = patch1;
    }

    public String getPatch2() {
        return patch2;
    }

    public void setPatch2(String patch2) {
        this.patch2 = patch2;
    }

    public String getPatch3() {
        return patch3;
    }

    public void setPatch3(String patch3) {
        this.patch3 = patch3;
    }

    public Boolean getNotConnected() {
        return notConnected;
    }

    public void setNotConnected(Boolean notConnected) {
        this.notConnected = notConnected;
    }

    // Helper methods for form binding with destination IDs
    public Long getDestinationConnectorId() {
        if (destinationConnectorId != null) {
            return destinationConnectorId;
        }
        return destinationConnector != null ? destinationConnector.getId() : null;
    }

    public void setDestinationConnectorId(Long destinationConnectorId) {
        this.destinationConnectorId = destinationConnectorId;
    }

    public Long getDestinationPinId() {
        if (destinationPinId != null) {
            return destinationPinId;
        }
        return destinationPin != null ? destinationPin.getId() : null;
    }

    public void setDestinationPinId(Long destinationPinId) {
        this.destinationPinId = destinationPinId;
    }
}
