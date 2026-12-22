package com.example.daftarii.logic;

import static com.example.daftarii.logic.Validators.Result.EMPTY;
import static com.example.daftarii.logic.Validators.Result.INVALID_FORMAT;
import static com.example.daftarii.logic.Validators.Result.NOT_POSITIVE;
import static com.example.daftarii.logic.Validators.Result.OK;
import static com.example.daftarii.logic.Validators.Result.TOO_LARGE;
import static com.example.daftarii.logic.Validators.Result.TOO_LONG;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** معايير القصة #8: اسم الزبون، ورقم الجوال، وأول دين. */
public class CustomerValidatorsTest {

    @Test
    public void customerName_required() {
        assertEquals(OK, Validators.customerName("أبو أحمد"));
        assertEquals(EMPTY, Validators.customerName("   "));
        assertEquals(EMPTY, Validators.customerName(null));
    }

    @Test
    public void customerName_maxLength() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Validators.NAME_MAX; i++) sb.append('ا');
        assertEquals(OK, Validators.customerName(sb.toString()));
        assertEquals(TOO_LONG, Validators.customerName(sb.append('ا').toString()));
    }

    // ---------- رقم الجوال ----------

    @Test
    public void phone_optional() {
        assertEquals(OK, Validators.phone(""));
        assertEquals(OK, Validators.phone(null));
    }

    @Test
    public void phone_validFormats() {
        assertEquals(OK, Validators.phone("0591234567"));
        assertEquals(OK, Validators.phone("059-123 4567"));
        assertEquals(OK, Validators.phone("+970591234567"));
        assertEquals(OK, Validators.phone("٠٥٩١٢٣٤٥٦٧"));
        assertEquals(OK, Validators.phone("082345678")); // أرضي
    }

    @Test
    public void phone_invalid() {
        assertEquals(INVALID_FORMAT, Validators.phone("12345"));
        assertEquals(INVALID_FORMAT, Validators.phone("05912345678901"));
        assertEquals(INVALID_FORMAT, Validators.phone("05abc34567"));
    }

    @Test
    public void normalizePhone_sameNumberDifferentForms() {
        String expected = "0591234567";
        assertEquals(expected, Validators.normalizePhone("0591234567"));
        assertEquals(expected, Validators.normalizePhone("+970 59 123 4567"));
        assertEquals(expected, Validators.normalizePhone("00970-59-123-4567"));
        assertEquals(expected, Validators.normalizePhone("+972591234567"));
        assertEquals(expected, Validators.normalizePhone("٠٥٩١٢٣٤٥٦٧"));
    }

    // ---------- المبلغ ----------

    @Test
    public void amount_valid() {
        assertEquals(OK, Validators.amount("45.50"));
        assertEquals(OK, Validators.amount("0.01"));
        assertEquals(OK, Validators.amount("٢٠"));
    }

    @Test
    public void amount_mustBePositive() {
        assertEquals(NOT_POSITIVE, Validators.amount("0"));
        assertEquals(NOT_POSITIVE, Validators.amount("0.00"));
    }

    @Test
    public void amount_invalid_doesNotCrash() {
        // بالكود القديم هدول كانوا بيعملوا كراش بـ parseDouble
        assertEquals(EMPTY, Validators.amount(""));
        assertEquals(EMPTY, Validators.amount(null));
        assertEquals(INVALID_FORMAT, Validators.amount("abc"));
        assertEquals(INVALID_FORMAT, Validators.amount("-5"));
        assertEquals(INVALID_FORMAT, Validators.amount("1.234"));
        assertEquals(INVALID_FORMAT, Validators.amount("."));
    }

    @Test
    public void amount_tooLarge() {
        assertEquals(TOO_LARGE, Validators.amount("1000000.01"));
        assertEquals(TOO_LARGE, Validators.amount("99999999999"));
        assertEquals(OK, Validators.amount("1000000"));
    }
}
