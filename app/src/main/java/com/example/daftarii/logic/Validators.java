package com.example.daftarii.logic;

import java.util.regex.Pattern;

/**
 * التحقق من المدخلات. كل دالة بترجّع Result، والواجهة بتحوّله لرسالة من strings.xml.
 * ما في نصوص للمستخدم هون، عشان الـ Definition of Done.
 */
public final class Validators {

    public enum Result {
        OK,
        EMPTY,
        TOO_LONG,
        INVALID_FORMAT,
        TOO_SHORT,
        MISMATCH
    }

    public static final int NAME_MAX = 50;
    public static final int PASSWORD_MIN = 6;

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validators() {}

    /** أي إيميل صحيح، مش Gmail بس. */
    public static Result email(String email) {
        if (email == null || email.trim().isEmpty()) return Result.EMPTY;
        return EMAIL.matcher(email.trim()).matches() ? Result.OK : Result.INVALID_FORMAT;
    }

    /** 6 أحرف أو أكتر. ما بنعمل trim لكلمة السر: المسافة جزء منها. */
    public static Result password(String password) {
        if (password == null || password.isEmpty()) return Result.EMPTY;
        return password.length() >= PASSWORD_MIN ? Result.OK : Result.TOO_SHORT;
    }

    /** تأكيد كلمة السر: لازم يكون نفسها حرف بحرف. */
    public static Result passwordConfirmation(String password, String confirmation) {
        if (confirmation == null || confirmation.isEmpty()) return Result.EMPTY;
        return confirmation.equals(password) ? Result.OK : Result.MISMATCH;
    }

    /** اسم المحل بشاشة إنشاء حساب: إجباري ولحد 50 حرف. */
    public static Result shopName(String name) {
        if (name == null || name.trim().isEmpty()) return Result.EMPTY;
        return name.trim().length() <= NAME_MAX ? Result.OK : Result.TOO_LONG;
    }
}
