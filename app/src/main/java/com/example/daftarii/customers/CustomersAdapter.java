package com.example.daftarii.customers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.logic.Money;

import java.util.ArrayList;
import java.util.List;

/** صف الزبون: أول حرف، والاسم، والرقم، والرصيد، والحالة. الكبسة بتفتح حساب الزبون. */
public class CustomersAdapter extends RecyclerView.Adapter<CustomersAdapter.Holder> {

    public interface Listener {
        void onCustomerClick(Customer customer);
    }

    private final List<Customer> items = new ArrayList<>();
    private final Listener listener;

    public CustomersAdapter(Listener listener) {
        this.listener = listener;
    }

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
        StatusBadge.show(holder.status, c);
        holder.itemView.setOnClickListener(v -> listener.onCustomerClick(c));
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
