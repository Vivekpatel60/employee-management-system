//System Configuration na DB mate
package com.EMS.ems.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_configuration")
public class SystemConfiguration {

    @Id
    private Long id;

    @Column(nullable = false)
    private boolean setupCompleted;

    // Nullable for one release so existing singleton rows migrate safely;
    // null is interpreted as disabled by isPayrollReadEnabled().
    @Column(name = "payroll_read_enabled")
    private Boolean payrollReadEnabled = false;
    @Column(name = "payroll_read_updated_by", length = 100)
    private String payrollReadUpdatedBy;
    @Column(name = "payroll_read_updated_at")
    private LocalDateTime payrollReadUpdatedAt;

    public SystemConfiguration() {
    }

    public SystemConfiguration(Long id, boolean setupCompleted) {
        this.id = id;
        this.setupCompleted = setupCompleted;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isSetupCompleted() {
        return setupCompleted;
    }

    public void setSetupCompleted(boolean setupCompleted) {
        this.setupCompleted = setupCompleted;
    }

    public boolean isPayrollReadEnabled() {
        return Boolean.TRUE.equals(payrollReadEnabled);
    }

    public void setPayrollReadEnabled(boolean payrollReadEnabled) {
        this.payrollReadEnabled = payrollReadEnabled;
    }

    public String getPayrollReadUpdatedBy() { return payrollReadUpdatedBy; }
    public LocalDateTime getPayrollReadUpdatedAt() { return payrollReadUpdatedAt; }
    public void recordPayrollReadPermission(boolean enabled, String actor) {
        this.payrollReadEnabled = enabled;
        this.payrollReadUpdatedBy = actor;
        this.payrollReadUpdatedAt = LocalDateTime.now();
    }
}
