package com.example.daftarii.customers;

import android.content.Context;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.logic.CustomerStatus;

import java.util.TimeZone;

/** نص ولون حالة الزبون. نفسها بالقائمة وبحساب الزبون. */
public final class StatusBadge {

    private StatusBadge() {}

    public static void show(TextView view, Customer customer) {
        CustomerStatus status = CustomerStatus.evaluate(customer.getBalance(), customer.getDueDate(),
                System.currentTimeMillis(), TimeZone.getDefault());
        Context context = view.getContext();
        int days = status.getDays();
        switch (status.getType()) {
            case OVERDUE:
                paint(view, overdueText(context, days), R.color.debt_bg, R.color.debt_fg);
                break;
            case DUE_SOON:
                paint(view, dueSoonText(context, days), R.color.due_bg, R.color.due_fg);
                break;
            case SETTLED:
                paint(view, context.getString(R.string.status_settled), R.color.payment_bg, R.color.payment_fg);
                break;
            case REGULAR:
            default:
                paint(view, context.getString(R.string.status_on_time), R.color.lavender_soft, R.color.violet);
                break;
        }
    }

    private static String overdueText(Context context, int days) {
        if (days == 1) return context.getString(R.string.status_overdue_one);
        if (days == 2) return context.getString(R.string.status_overdue_two);
        // بالعربي: 3 لـ 10 "أيام"، وبعدها "يوم"
        return context.getString(days <= 10
                ? R.string.status_overdue_few : R.string.status_overdue_many, days);
    }

    private static String dueSoonText(Context context, int days) {
        if (days == 0) return context.getString(R.string.status_due_today);
        if (days == 1) return context.getString(R.string.status_due_tomorrow);
        if (days == 2) return context.getString(R.string.status_due_two);
        return context.getString(R.string.status_due_few, days);
    }

    private static void paint(TextView view, String text, @ColorRes int background, @ColorRes int foreground) {
        Context context = view.getContext();
        view.setText(text);
        view.setTextColor(ContextCompat.getColor(context, foreground));
        ViewCompat.setBackgroundTintList(view, ContextCompat.getColorStateList(context, background));
    }
}
