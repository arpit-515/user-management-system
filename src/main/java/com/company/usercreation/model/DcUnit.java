package com.company.usercreation.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "dc_unit",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_dc_unit_subsystem_desc",
                columnNames = {"subsystem_id", "description"}
        )
)
public class DcUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subsystem_id", nullable = false)
    @JsonBackReference("subsystem-units")
    private DcSubsystem subsystem;

    @Column(length = 255)
    private String description;

    @Column(name = "unit_id_code", length = 100)
    private String unitIdCode;

    @Column(name = "panel", length = 100)
    private String panel;

    @OneToMany(mappedBy = "unit")
    @JsonManagedReference("unit-connectors")
    private List<DcConnector> connectors = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public DcSubsystem getSubsystem() {
        return subsystem;
    }

    public void setSubsystem(DcSubsystem subsystem) {
        this.subsystem = subsystem;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUnitIdCode() {
        return unitIdCode;
    }

    public void setUnitIdCode(String unitIdCode) {
        this.unitIdCode = unitIdCode;
    }

    public String getPanel() {
        return panel;
    }

    public void setPanel(String panel) {
        this.panel = panel;
    }

    public List<DcConnector> getConnectors() {
        return connectors;
    }
}
