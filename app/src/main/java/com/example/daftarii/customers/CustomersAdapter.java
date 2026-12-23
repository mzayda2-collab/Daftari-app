package com.example.daftarii.customers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.logic.CustomerStatus;
import com.example.daftarii.logic.Money;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/** صف الزبون: أول حرف، والاسم، والرقم، والرصيد، والحالة. */
public class CustomersAdapter extends RecyclerView.Adapter<CustomersAdapter.Holder> {

    private final List<Customer> items = new ArrayList<>();

    public void submit(List<Customer> customers) {
        items.clear();
        items.addAll(customers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Customer c = items.get(position);
        String name = c.getName() == null ? "" : c.getName();
        holder.initial.setText(name.isEmpty() ? "" : name.substring(0, name.offsetByCodePoints(0, 1)));
        holder.name.setText(name);
        if (c.getPhone() == null || c.getPhone().isEmpty()) {
            holder.phone.setText(R.string.no_phone);
        } else {
            holder.phone.setText(c.getPhone());
        }
        holder.balance.setText(holder.itemView.getContext()
                .getString(R.string.amount_shekel, Money.format(c.getBalance())));
        showStatus(holder.status, CustomerStatus.evaluate(c.getBalance(), c.getDueDate(),
                System.currentTimeMillis(), TimeZone.getDefault()));
    }

    private static void showStatus(TextView view, CustomerStatus status) {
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

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView initial, name, phone, balance, status;

        Holder(@NonNull View v) {
            super(v);
            initial = v.findViewById(R.id.tvCustomerInitial);
            name = v.findViewById(R.id.tvCustomerName);
            phone = v.findViewById(R.id.tvCustomerPhone);
            balance = v.findViewById(R.id.tvCustomerBalance);
            status = v.findViewById(R.id.tvCustomerStatus);
        }
    }
}
