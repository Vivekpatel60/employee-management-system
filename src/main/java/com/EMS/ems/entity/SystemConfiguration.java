
package com.EMS.ems.entity;

import jakarta.persistence.*;

/** Stores system-wide setup state; row ID 1 represents initial superuser setup. */
@Entity
@Table(name = "system_configuration")
public class SystemConfiguration {

    @Id
    private Long id;

    @Column(nullable = false)
    private boolean setupCompleted;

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
}
