package com.example.daftarii.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.TimeZone;

/** معايير القصة #10: الرقم المكرر عند التعديل، والحالة بعد تغيير موعد السداد. */
public class EditCustomerTest {

    private static final TimeZone TZ = TimeZone.getTimeZone("Asia/Hebron");
    private static final long NOW = DueDates.atNoon(2026, Calendar.DECEMBER, 24, TZ);

    private static CustomerStatus.Type statusWithDue(int month, int day) {
        return CustomerStatus.evaluate(5000, DueDates.atNoon(2026, month, day, TZ), NOW, TZ).getType();
    }

    @Test
    public void phone_notUsed() {
        assertFalse(CustomerList.usedByAnother(Collections.<String>emptyList(), "a"));
    }

    @Test
    public void phone_ownNumber_isNotDuplicate() {
        assertFalse(CustomerList.usedByAnother(Collections.singletonList("a"), "a"));
    }

    @Test
    public void phone_ofAnotherCustomer_isDuplicate() {
        assertTrue(CustomerList.usedByAnother(Collections.singletonList("b"), "a"));
        assertTrue(CustomerList.usedByAnother(Arrays.asList("a", "b"), "a"));
    }

    @Test
    public void phone_newCustomer_anyOwnerIsDuplicate() {
        assertTrue(CustomerList.usedByAnother(Collections.singletonList("b"), null));
    }

    @Test
    public void status_followsTheNewDueDate() {
        assertEquals(CustomerStatus.Type.OVERDUE, statusWithDue(Calendar.DECEMBER, 20));
        assertEquals(CustomerStatus.Type.DUE_SOON, statusWithDue(Calendar.DECEMBER, 26));
        assertEquals(CustomerStatus.Type.REGULAR, statusWithDue(Calendar.DECEMBER, 31));
    }

    @Test
    public void dueDate_isNoonOfTheChosenDay() {
        Calendar cal = Calendar.getInstance(TZ);
        cal.setTimeInMillis(NOW);
        assertEquals(24, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
    }
}
