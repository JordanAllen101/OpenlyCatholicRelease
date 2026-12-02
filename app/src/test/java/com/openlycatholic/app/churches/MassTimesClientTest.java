package com.openlycatholic.app.churches;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MassTimesClientTest {

    @Test
    public void matchesOnlyTheScheduledDay() {
        assertTrue(MassTimesClient.occursOnDay("Wednesday", "Wednesday"));
        assertFalse(MassTimesClient.occursOnDay("Wednesday", "Thursday"));
    }

    @Test
    public void matchesEachDayInMultipleWeeklySchedulesIndependently() {
        String scheduledDays = "Tuesday, Thursday";
        assertTrue(MassTimesClient.occursOnDay(scheduledDays, "Tuesday"));
        assertTrue(MassTimesClient.occursOnDay(scheduledDays, "Thursday"));
        assertFalse(MassTimesClient.occursOnDay(scheduledDays, "Wednesday"));
    }

    @Test
    public void expandsWeekdayAndWeekendSchedules() {
        assertTrue(MassTimesClient.occursOnDay("Week Days", "Monday"));
        assertTrue(MassTimesClient.occursOnDay("Week Days", "Friday"));
        assertFalse(MassTimesClient.occursOnDay("Week Days", "Saturday"));
        assertTrue(MassTimesClient.occursOnDay("Weekend", "Sunday"));
        assertFalse(MassTimesClient.occursOnDay("Weekend", "Wednesday"));
    }

    @Test
    public void expandsDayRangesWithoutShowingServiceOutsideRange() {
        assertTrue(MassTimesClient.occursOnDay("Monday-Friday", "Wednesday"));
        assertFalse(MassTimesClient.occursOnDay("Monday-Friday", "Saturday"));
    }

    @Test
    public void defaultsServiceFilterToAllServices() {
        MassTimesClient.ServiceFilter filter =
                MassTimesClient.ServiceFilter.fromPreference(0);
        assertTrue(filter.includes("Mass"));
        assertTrue(filter.includes("Confession"));
        assertTrue(filter.includes("Adoration"));
    }

    @Test
    public void defaultsNewPreferencesToAllServices() {
        MassTimesClient.ServiceFilter filter = MassTimesClient.ServiceFilter.fromPreference(
                MassTimesClient.ServiceFilter.ALL_SERVICES.preferenceValue
        );
        assertTrue(filter.includes("Mass"));
        assertTrue(filter.includes("Confession"));
        assertTrue(filter.includes("Adoration"));
    }

    @Test
    public void filtersSchedulesBySelectedService() {
        assertTrue(MassTimesClient.ServiceFilter.MASS_ONLY.includes("Mass"));
        assertFalse(MassTimesClient.ServiceFilter.MASS_ONLY.includes("Confession"));
        assertTrue(MassTimesClient.ServiceFilter.CONFESSION_ONLY.includes("Confession"));
        assertFalse(MassTimesClient.ServiceFilter.CONFESSION_ONLY.includes("Mass"));
        assertTrue(MassTimesClient.ServiceFilter.ALL_SERVICES.includes("Adoration"));
    }
}
