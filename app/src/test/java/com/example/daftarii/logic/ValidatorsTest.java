package com.example.daftarii.logic;

import static com.example.daftarii.logic.Validators.Result.EMPTY;
import static com.example.daftarii.logic.Validators.Result.INVALID_FORMAT;
import static com.example.daftarii.logic.Validators.Result.OK;
import static com.example.daftarii.logic.Validators.Result.TOO_LONG;
import static com.example.daftarii.logic.Validators.Result.TOO_SHORT;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** اختبارات التحقق من مدخلات شاشة إنشاء حساب (القصة #2). */
public class ValidatorsTest {

    // ---------- الإيميل ----------

    @Test
    public void email_anyValidDomain_notOnlyGmail() {
        assertEquals(OK, Validators.email("sondos@gmail.com"));
        assertEquals(OK, Validators.email("sskhail@smail.ucas.edu.ps"));
        assertEquals(OK, Validators.email("  shop@outlook.com "));
    }

    @Test
    public void email_invalid() {
        assertEquals(EMPTY, Validators.email(""));
        assertEquals(EMPTY, Validators.email(null));
        assertEquals(INVALID_FORMAT, Validators.email("sondos"));
        assertEquals(INVALID_FORMAT, Validators.email("sondos@"));
        assertEquals(INVALID_FORMAT, Validators.email("sondos@mail"));
    }

    // ---------- كلمة السر ----------

    @Test
    public void password_minSix() {
        assertEquals(OK, Validators.password("123456"));
        assertEquals(TOO_SHORT, Validators.password("12345"));
        assertEquals(EMPTY, Validators.password(""));
    }

    @Test
    public void password_spacesCount_noTrim() {
        // "  1234" فيها 6 أحرف مع المسافات
        assertEquals(OK, Validators.password("  1234"));
    }


    // ---------- تأكيد كلمة السر ----------

    @Test
    public void passwordConfirmation() {
        assertEquals(OK, Validators.passwordConfirmation("secret1", "secret1"));
        assertEquals(Validators.Result.MISMATCH, Validators.passwordConfirmation("secret1", "secret2"));
        assertEquals(Validators.Result.MISMATCH, Validators.passwordConfirmation("secret1", "secret1 "));
        assertEquals(EMPTY, Validators.passwordConfirmation("secret1", ""));
    }

    // ---------- اسم المحل ----------

    @Test
    public void shopName_required() {
        assertEquals(OK, Validators.shopName("سوبرماركت النور"));
        assertEquals(EMPTY, Validators.shopName("  "));
        assertEquals(EMPTY, Validators.shopName(null));
    }

    @Test
    public void shopName_maxFiftyChars() {
        String fifty = new String(new char[50]).replace('\0', 'a');
        assertEquals(OK, Validators.shopName(fifty));
        assertEquals(TOO_LONG, Validators.shopName(fifty + "a"));
    }
}
