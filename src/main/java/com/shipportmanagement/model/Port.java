package com.shipportmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/**
 * Phase 1 Domain Model: Port
 * Represents a harbor or port terminal in the Ship & Port Management System.
 * Demonstrates encapsulation, constructors, and String validation.
 */
@Entity
public class Port {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String portId;
    private String portName;
    private String location;
    private String portCode;
    private String description;
    private int numberOfBerths;

    @OneToMany(mappedBy = "port")
    private List<Berth> berths = new ArrayList<>();

    public Port() {
    }

    public Port(String portId, String portName, String location, int numberOfBerths) {
        this.portId = (portId != null) ? portId.trim() : null;
        this.portName = (portName != null) ? portName.trim() : null;
        this.location = (location != null) ? location.trim() : null;
        this.portCode = (portId != null) ? portId.trim() : "";
        this.numberOfBerths = numberOfBerths;
    }

    public Port(String portId, String portName, String location, String portCode, int numberOfBerths) {
        this.portId = (portId != null) ? portId.trim() : null;
        this.portName = (portName != null) ? portName.trim() : null;
        this.location = (location != null) ? location.trim() : null;
        this.portCode = (portCode != null) ? portCode.trim() : null;
        this.numberOfBerths = numberOfBerths;
    }

    // Encapsulation: Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPortId() {
        return portId;
    }

    public void setPortId(String portId) {
        this.portId = (portId != null) ? portId.trim() : null;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = (portName != null) ? portName.trim() : null;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = (location != null) ? location.trim() : null;
    }

    public String getPortCode() {
        return portCode;
    }

    public void setPortCode(String portCode) {
        this.portCode = (portCode != null) ? portCode.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description != null) ? description.trim() : null;
    }

    public int getNumberOfBerths() {
        return numberOfBerths;
    }

    public void setNumberOfBerths(int numberOfBerths) {
        this.numberOfBerths = numberOfBerths;
    }

    public List<Berth> getBerths() {
        return berths;
    }

    /**
     * Checks that the port ID and port name are not null, empty, or spaces only.
     * Demonstrates Core Java String validation.
     *
     * @return true when basic port details are valid
     */
    public boolean isValidPort() {
        return portId != null && !portId.trim().isEmpty()
                && portName != null && !portName.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Port[id=" + portId + ", name=" + portName + ", location=" + location + ", berths=" + numberOfBerths + "]";
    }
}
