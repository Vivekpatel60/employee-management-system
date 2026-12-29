package com.EMS.ems.service;

import com.EMS.ems.entity.CompanyCalendarDay;
import com.EMS.ems.repository.CompanyCalendarDayRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Provides calendar-backed leave-day calculations and completeness checks. */
@Component
public class LeaveCalendarPolicy {
    private final CompanyCalendarDayRepository calendar;

    public LeaveCalendarPolicy(CompanyCalendarDayRepository calendar) {
        this.calendar = calendar;
    }

    public int countWorkingDays(LocalDate start, LocalDate end) {
        return (int) getConfiguredCalendar(start, end).stream()
                .filter(CompanyCalendarDay::isWorkingDay)
                .count();
    }

    public List<CompanyCalendarDay> getConfiguredCalendar(LocalDate start, LocalDate end) {
        List<CompanyCalendarDay> days =
                calendar.findByCalendarDateBetweenOrderByCalendarDateAsc(start, end);
        long expectedDays = ChronoUnit.DAYS.between(start, end) + 1;
        if (days.size() != expectedDays) {
            throw new IllegalArgumentException(
                    "The company calendar is incomplete for the selected leave dates. "
                            + "Please ask Admin to configure all dates first.");
        }
        return days;
    }
}
