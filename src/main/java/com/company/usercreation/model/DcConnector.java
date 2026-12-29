package com.company.usercreation.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(
        name = "dc_connector",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_dc_connector_unit_code",
                columnNames = {"unit_id", "connector_code"}
        )
)
public class DcConnector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_id", nullable = false)
    @JsonBackReference("unit-connectors")
    private DcUnit unit;

    @Column(name = "connector_code", nullable = false, length = 100)
    private String connectorCode;

    @Column(length = 100)
    private String type;

    @Column(length = 50)
    private String polarity;

    @Column(name = "no_of_pins", length = 20)
    private String noOfPins;

    @Column(name = "used_pins")
    private Integer usedPins;

    public Long getId() {
        return id;
    }

    public DcUnit getUnit() {
        return unit;
    }

    public void setUnit(DcUnit unit) {
        this.unit = unit;
    }

    public String getConnectorCode() {
        return connectorCode;
    }

    public void setConnectorCode(String connectorCode) {
        this.connectorCode = connectorCode;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPolarity() {
        return polarity;
    }

    public void setPolarity(String polarity) {
        this.polarity = polarity;
    }

    public String getNoOfPins() {
        return noOfPins;
    }

    public void setNoOfPins(String noOfPins) {
        this.noOfPins = noOfPins;
    }

    public Integer getUsedPins() {
        return usedPins;
    }

    public void setUsedPins(Integer usedPins) {
        this.usedPins = usedPins;
    }
}
