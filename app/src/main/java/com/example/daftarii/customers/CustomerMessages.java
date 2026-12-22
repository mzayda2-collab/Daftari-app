package com.example.daftarii.customers;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.daftarii.R;
import com.example.daftarii.logic.Validators;

/** بيحوّل نتائج Validators لرسائل حقول الزبون. null يعني الحقل صحيح. */
final class CustomerMessages {

    private CustomerMessages() {}

    @Nullable @StringRes
    static Integer nameError(Validators.Result r) {
        switch (r) {
            case OK:    return null;
            case EMPTY: return R.string.customer_name_required;
            default:    return R.string.customer_name_too_long;
        }
    }

    @Nullable @StringRes
    static Integer phoneError(Validators.Result r) {
        return r == Validators.Result.OK ? null : Integer.valueOf(R.string.customer_phone_invalid);
    }

    /** أول دين اختياري: الخانة الفاضية صحيحة. */
    @Nullable @StringRes
    static Integer firstDebtError(Validators.Result r) {
        switch (r) {
            case OK:
            case EMPTY:        return null;
            case NOT_POSITIVE: return R.string.error_amount_not_positive;
            case TOO_LARGE:    return R.string.error_amount_too_large;
            default:           return R.string.error_amount_invalid;
        }
    }
}
