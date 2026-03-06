package webber.vsb.agent.schedule;

import java.util.Calendar;
import java.util.Date;

public class CronSchedule {
    private final CronField minutes;
    private final CronField hours;
    private final CronField daysOfMonth;
    private final CronField months;
    private final CronField daysOfWeek;

    public CronSchedule(CronField minutes, CronField hours, CronField daysOfMonth, CronField months, CronField daysOfWeek) {
        this.minutes = minutes;
        this.hours = hours;
        this.daysOfMonth = daysOfMonth;
        this.months = months;
        this.daysOfWeek = daysOfWeek;
    }

    public static CronSchedule parse(String expr) {
        if (expr == null) {
            return null;
        }
        String[] parts = expr.trim().split("\\s+");
        if (parts.length != 5) {
            return null;
        }
        CronField minutes = CronField.parse(parts[0], 0, 59);
        CronField hours = CronField.parse(parts[1], 0, 23);
        CronField daysOfMonth = CronField.parse(parts[2], 1, 31);
        CronField months = CronField.parse(parts[3], 1, 12);
        CronField daysOfWeek = CronField.parse(parts[4], 0, 6);
        return new CronSchedule(minutes, hours, daysOfMonth, months, daysOfWeek);
    }

    public Date nextAfter(Date from) {
        if (from == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(from);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        for (int i = 0; i < 525600; i++) {
            if (matches(cal)) {
                return cal.getTime();
            }
            cal.add(Calendar.MINUTE, 1);
        }
        return null;
    }

    private boolean matches(Calendar cal) {
        int minute = cal.get(Calendar.MINUTE);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;
        return minutes.matches(minute)
                && hours.matches(hour)
                && daysOfMonth.matches(dayOfMonth)
                && months.matches(month)
                && daysOfWeek.matches(dayOfWeek);
    }
}
