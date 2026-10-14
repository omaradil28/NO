package org.cpts422.orbitbook.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Launch {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    private LocalDate launchDate;

    private double maxMassKg;

    // SCHEDULED, DELAYED or SCRUBBED
    private String status;

    private int delayDays;

    public Launch() {

    }

    public Launch(String name, LocalDate launchDate, double maxMassKg) {
        this.name = name;
        this.launchDate = launchDate;
        this.maxMassKg = maxMassKg;
        this.status = "SCHEDULED";
        this.delayDays = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getLaunchDate() {
        return launchDate;
    }

    public void setLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
    }

    public double getMaxMassKg() {
        return maxMassKg;
    }

    public void setMaxMassKg(double maxMassKg) {
        this.maxMassKg = maxMassKg;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(int delayDays) {
        this.delayDays = delayDays;
    }
}
