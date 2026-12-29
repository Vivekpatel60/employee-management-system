package com.EMS.ems.service;

import com.EMS.ems.dto.CalendarDayRequest;
import com.EMS.ems.dto.CalendarDayResponse;
import com.EMS.ems.dto.MonthlyCalendarRequest;
import com.EMS.ems.entity.CompanyCalendarDay;
import com.EMS.ems.repository.CompanyCalendarDayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Owns company working-day calendar configuration and reads. */
@Service
public class CompanyCalendarService {
    private final CompanyCalendarDayRepository calendarRepository;

    public CompanyCalendarService(CompanyCalendarDayRepository calendarRepository) {
        this.calendarRepository = calendarRepository;
    }

    @Transactional
    public List<CalendarDayResponse> configureMonthlyCalendar(
            int year, int month, MonthlyCalendarRequest request) {
        YearMonth yearMonth = YearMonth.of(year, month);
        if (request.days().size() != yearMonth.lengthOfMonth()) {
            throw new IllegalArgumentException("You must configure every date in the selected month.");
        }

        Set<LocalDate> submittedDates = new HashSet<>();
        for (CalendarDayRequest dayRequest : request.days()) {
            LocalDate date = dayRequest.date();
            if (date == null || !YearMonth.from(date).equals(yearMonth)) {
                throw new IllegalArgumentException("Every calendar date must belong to the selected month.");
            }
            if (!submittedDates.add(date)) {
                throw new IllegalArgumentException("Duplicate calendar date: " + date);
            }
        }
        if (submittedDates.size() != yearMonth.lengthOfMonth()) {
            throw new IllegalArgumentException("Every date in the month must be configured exactly once.");
        }

        List<CompanyCalendarDay> savedDays = new ArrayList<>();
        for (CalendarDayRequest dayRequest : request.days()) {
            CompanyCalendarDay day = calendarRepository.findByCalendarDate(dayRequest.date())
                    .orElseGet(CompanyCalendarDay::new);
            day.setCalendarDate(dayRequest.date());
            day.setWorkingDay(dayRequest.workingDay());
            day.setDescription(dayRequest.description());
            savedDays.add(day);
        }
        return calendarRepository.saveAll(savedDays).stream()
                .map(CalendarDayResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CalendarDayResponse> getMonthlyCalendar(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return calendarRepository.findByCalendarDateBetweenOrderByCalendarDateAsc(
                        yearMonth.atDay(1), yearMonth.atEndOfMonth())
                .stream().map(CalendarDayResponse::from).toList();
    }
}
