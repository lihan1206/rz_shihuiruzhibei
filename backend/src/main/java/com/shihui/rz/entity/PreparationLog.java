package com.shihui.rz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "preparation_logs")
public class PreparationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id")
    private PreparationTask task;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal actualConcentration;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal actualVolume;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal waterAdded;

    @Column(nullable = false)
    private Integer mixingTime;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operator_id")
    private UserAccount operator;

    @Column(length = 300)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PreparationTask getTask() {
        return task;
    }

    public void setTask(PreparationTask task) {
        this.task = task;
    }

    public BigDecimal getActualConcentration() {
        return actualConcentration;
    }

    public void setActualConcentration(BigDecimal actualConcentration) {
        this.actualConcentration = actualConcentration;
    }

    public BigDecimal getActualVolume() {
        return actualVolume;
    }

    public void setActualVolume(BigDecimal actualVolume) {
        this.actualVolume = actualVolume;
    }

    public BigDecimal getWaterAdded() {
        return waterAdded;
    }

    public void setWaterAdded(BigDecimal waterAdded) {
        this.waterAdded = waterAdded;
    }

    public Integer getMixingTime() {
        return mixingTime;
    }

    public void setMixingTime(Integer mixingTime) {
        this.mixingTime = mixingTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public UserAccount getOperator() {
        return operator;
    }

    public void setOperator(UserAccount operator) {
        this.operator = operator;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

