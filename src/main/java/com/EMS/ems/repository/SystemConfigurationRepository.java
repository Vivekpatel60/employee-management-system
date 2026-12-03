
package com.EMS.ems.repository;

import com.EMS.ems.entity.SystemConfiguration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface SystemConfigurationRepository
        extends JpaRepository<SystemConfiguration, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SystemConfiguration s WHERE s.id = :id")
    Optional<SystemConfiguration> findByIdForUpdate(
            @Param("id") Long id
    );
}
