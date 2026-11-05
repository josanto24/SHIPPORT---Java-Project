package com.shipportmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * Phase 1 Domain Model: Schedule
 * Represents a vessel arrival/departure voyage schedule.
 * Demonstrates encapsulation, constructors, and String validation.
 */
@Entity
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String scheduleId;
    @Column(name = "ship_identifier")
    private String shipId;
    @Column(name = "port_identifier")
    private String portId;
    @ManyToOne
    @JoinColumn(name = "ship_id")
    private Ship ship;
    @ManyToOne
    @JoinColumn(name = "port_id")
    private Port port;
    @ManyToOne
    @JoinColumn(name = "berth_id")
    private Berth berth;
    @ManyToOne
    @JoinColumn(name = "owner_user_id")
    private User ownerUser;
    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;
    private String status;

    public Schedule() {
    }

    public Schedule(String scheduleId, String shipId, String portId, LocalDateTime arrivalTime,
                    LocalDateTime departureTime, String status) {
        this.scheduleId = (scheduleId != null) ? scheduleId.trim() : null;
        this.shipId = (shipId != null) ? shipId.trim() : null;
        this.portId = (portId != null) ? portId.trim() : null;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.status = (status != null) ? status.trim() : "Scheduled";
    }

    // Encapsulation: Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(String scheduleId) {
        this.scheduleId = (scheduleId != null) ? scheduleId.trim() : null;
    }

    public String getShipId() {
        return shipId;
    }

    public void setShipId(String shipId) {
        this.shipId = (shipId != null) ? shipId.trim() : null;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public Port getPort() {
        return port;
    }

    public void setPort(Port port) {
        this.port = port;
    }

    public Berth getBerth() {
        return berth;
    }

    public void setBerth(Berth berth) {
        this.berth = berth;
    }

    public User getOwnerUser() {
        return ownerUser;
    }

    public void setOwnerUser(User ownerUser) {
        this.ownerUser = ownerUser;
    }

    public String getPortId() {
        return portId;
    }

    public void setPortId(String portId) {
        this.portId = (portId != null) ? portId.trim() : null;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null) ? status.trim() : null;
    }

    /**
     * Checks that schedule ID, ship ID, and port ID are not null, empty, or spaces only.
     * Demonstrates Core Java String validation.
     *
     * @return true when basic schedule details are valid
     */
    public boolean isValidSchedule() {
        return scheduleId != null && !scheduleId.trim().isEmpty()
                && shipId != null && !shipId.trim().isEmpty()
                && portId != null && !portId.trim().isEmpty()
                && arrivalTime != null
                && departureTime != null;
    }

    @Override
    public String toString() {
        return "Schedule[id=" + scheduleId + ", ship=" + shipId + ", port=" + portId + ", arrival=" + arrivalTime + ", status=" + status + "]";
    }
}
