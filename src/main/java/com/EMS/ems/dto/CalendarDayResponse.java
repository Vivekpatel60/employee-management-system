
package com.EMS.ems.dto;

import com.EMS.ems.entity.CompanyCalendarDay;
import java.time.LocalDate;

public record CalendarDayResponse(
        LocalDate date,
        boolean workingDay,
        String description
) {
    public static CalendarDayResponse from(CompanyCalendarDay day) {
        return new CalendarDayResponse(
                day.getCalendarDate(),
                day.isWorkingDay(),
                day.getDescription()
        );
    }
}
