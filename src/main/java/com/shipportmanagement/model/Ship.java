package com.shipportmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Phase 1 Domain Model: Ship
 * Represents a maritime vessel in the Ship & Port Management System.
 * Demonstrates encapsulation, constructors, and String validation.
 */
@Entity
public class Ship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String shipId;
    private String shipName;
    private String registrationNumber;
    private String shipType;
    private String country;
    private int capacity;
    private String status;

    public Ship() {
    }

    public Ship(String shipId, String shipName, String shipType, String country, String status) {
        this.shipId = (shipId != null) ? shipId.trim() : null;
        this.registrationNumber = this.shipId;
        this.shipName = (shipName != null) ? shipName.trim() : null;
        this.shipType = (shipType != null) ? shipType.trim() : null;
        this.country = (country != null) ? country.trim() : null;
        this.status = (status != null) ? status.trim() : "Scheduled";
        this.capacity = 0;
    }

    public Ship(String shipId, String shipName, String shipType, String country, int capacity, String status) {
        this.shipId = (shipId != null) ? shipId.trim() : null;
        this.registrationNumber = this.shipId;
        this.shipName = (shipName != null) ? shipName.trim() : null;
        this.shipType = (shipType != null) ? shipType.trim() : null;
        this.country = (country != null) ? country.trim() : null;
        this.capacity = capacity;
        this.status = (status != null) ? status.trim() : "Scheduled";
    }

    // Encapsulation: Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShipId() {
        return shipId;
    }

    public void setShipId(String shipId) {
        this.shipId = (shipId != null) ? shipId.trim() : null;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = (registrationNumber != null) ? registrationNumber.trim() : null;
    }

    public String getShipName() {
        return shipName;
    }

    public void setShipName(String shipName) {
        this.shipName = (shipName != null) ? shipName.trim() : null;
    }

    public String getShipType() {
        return shipType;
    }

    public void setShipType(String shipType) {
        this.shipType = (shipType != null) ? shipType.trim() : null;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = (country != null) ? country.trim() : null;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null) ? status.trim() : null;
    }

    /**
     * Checks that the ship ID and ship name are not null, empty, or spaces only.
     * Demonstrates Core Java String validation.
     *
     * @return true when basic ship details are valid
     */
    public boolean isValidShip() {
        return shipId != null && !shipId.trim().isEmpty()
                && shipName != null && !shipName.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Ship[id=" + shipId + ", name=" + shipName + ", type=" + shipType + ", status=" + status + "]";
    }
}
