
package com.EMS.ems.repository;

import com.EMS.ems.entity.CompanyCalendarDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompanyCalendarDayRepository
        extends JpaRepository<CompanyCalendarDay, Long> {

    Optional<CompanyCalendarDay> findByCalendarDate(LocalDate date);

    List<CompanyCalendarDay> findByCalendarDateBetweenOrderByCalendarDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    long countByCalendarDateBetweenAndWorkingDayTrue(
            LocalDate startDate,
            LocalDate endDate
    );
}
