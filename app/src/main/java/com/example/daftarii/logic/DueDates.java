package com.example.daftarii.logic;

import java.util.Calendar;
import java.util.TimeZone;

/** موعد السداد: يوم بالتقويم، محفوظ كميلي ثانية. */
public final class DueDates {

    private DueDates() {}

    /**
     * اليوم الساعة 12 الظهر، عشان ما يتغيّر مع التوقيت الصيفي.
     *
     * @param month من 0 لـ 11، زي DatePickerDialog
     */
    public static long atNoon(int year, int month, int day, TimeZone timeZone) {
        Calendar cal = Calendar.getInstance(timeZone);
        cal.clear();
        cal.set(year, month, day, 12, 0, 0);
        return cal.getTimeInMillis();
    }
}
