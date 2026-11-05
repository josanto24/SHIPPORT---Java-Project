package com.shipportmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Phase 1 Domain Model: Berth
 * Represents a designated mooring space in a port terminal.
 * Demonstrates encapsulation, constructors, and String validation.
 */
@Entity
public class Berth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String berthId;
    private String berthNo;
    private String berthName;
    private String status;
    private String assignedShipId;
    private int capacity;

    @ManyToOne
    @JoinColumn(name = "port_id")
    private Port port;

    public Berth() {
    }

    public Berth(String berthId, String berthName, String status, String assignedShipId) {
        this.berthId = (berthId != null) ? berthId.trim() : null;
        this.berthNo = this.berthId;
        this.berthName = (berthName != null) ? berthName.trim() : null;
        this.status = (status != null) ? status.trim() : "Available";
        this.assignedShipId = (assignedShipId != null) ? assignedShipId.trim() : null;
        this.capacity = 1;
    }

    public Berth(String berthId, String berthName, String status, String assignedShipId, int capacity) {
        this.berthId = (berthId != null) ? berthId.trim() : null;
        this.berthNo = this.berthId;
        this.berthName = (berthName != null) ? berthName.trim() : null;
        this.status = (status != null) ? status.trim() : "Available";
        this.assignedShipId = (assignedShipId != null) ? assignedShipId.trim() : null;
        this.capacity = capacity;
    }

    // Encapsulation: Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBerthId() {
        return berthId;
    }

    public void setBerthId(String berthId) {
        this.berthId = (berthId != null) ? berthId.trim() : null;
    }

    public String getBerthNo() {
        return berthNo;
    }

    public void setBerthNo(String berthNo) {
        this.berthNo = (berthNo != null) ? berthNo.trim() : null;
    }

    public String getBerthName() {
        return berthName;
    }

    public void setBerthName(String berthName) {
        this.berthName = (berthName != null) ? berthName.trim() : null;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null) ? status.trim() : null;
    }

    public String getAssignedShipId() {
        return assignedShipId;
    }

    public void setAssignedShipId(String assignedShipId) {
        this.assignedShipId = (assignedShipId != null) ? assignedShipId.trim() : null;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Port getPort() {
        return port;
    }

    public void setPort(Port port) {
        this.port = port;
    }

    /**
     * Checks that the berth ID and berth name are not null, empty, or spaces only.
     * Demonstrates Core Java String validation.
     *
     * @return true when basic berth details are valid
     */
    public boolean isValidBerth() {
        return berthId != null && !berthId.trim().isEmpty()
                && berthName != null && !berthName.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Berth[id=" + berthId + ", name=" + berthName + ", status=" + status + ", ship=" + assignedShipId + "]";
    }
}
