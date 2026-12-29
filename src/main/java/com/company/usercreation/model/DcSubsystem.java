package com.company.usercreation.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "dc_subsystem",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_dc_subsystem_project_name",
                columnNames = {"project_id", "name"}
        )
)
public class DcSubsystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonBackReference("project-subsystems")
    private DcProject project;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "sub_id_code", length = 100)
    private String subIdCode;

    @OneToMany(mappedBy = "subsystem")
    @JsonManagedReference("subsystem-units")
    private List<DcUnit> units = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public DcProject getProject() {
        return project;
    }

    public void setProject(DcProject project) {
        this.project = project;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubIdCode() {
        return subIdCode;
    }

    public void setSubIdCode(String subIdCode) {
        this.subIdCode = subIdCode;
    }

    public List<DcUnit> getUnits() {
        return units;
    }
}
