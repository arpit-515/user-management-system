package com.company.usercreation.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dc_project", uniqueConstraints = @UniqueConstraint(name = "uk_dc_project_name", columnNames = "name"))
public class DcProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @OneToMany(mappedBy = "project")
    @JsonManagedReference("project-subsystems")
    private List<DcSubsystem> subsystems = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<DcSubsystem> getSubsystems() {
        return subsystems;
    }
}
