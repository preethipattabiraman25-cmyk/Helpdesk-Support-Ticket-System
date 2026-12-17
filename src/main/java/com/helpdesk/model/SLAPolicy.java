
package com.helpdesk.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sla_policies")
public class SLAPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String priority;

    private Integer responseTime;

    private Integer resolutionTime;

    private Boolean isActive = true;

    public SLAPolicy() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getResponseTime() { return responseTime; }
    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getResolutionTime() { return resolutionTime; }
    public void setResolutionTime(Integer resolutionTime) {
        this.resolutionTime = resolutionTime;
    }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { isActive = active; }
}
