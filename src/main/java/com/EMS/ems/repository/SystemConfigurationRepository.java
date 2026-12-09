
package com.EMS.ems.repository;

import com.EMS.ems.entity.SystemConfiguration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

/** Database operations for the single system setup configuration row. */
public interface SystemConfigurationRepository
        extends JpaRepository<SystemConfiguration, Long> {

    /** Locks the setup row so concurrent requests cannot create two first superusers. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SystemConfiguration s WHERE s.id = :id")
    Optional<SystemConfiguration> findByIdForUpdate(
            @Param("id") Long id
    );
}
