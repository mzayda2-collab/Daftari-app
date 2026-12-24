package com.example.daftarii;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.daftarii.auth.AuthRepository;
import com.example.daftarii.customers.CustomerDetailViewModel;
import com.example.daftarii.customers.StatusBadge;
import com.example.daftarii.logic.Money;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/** حساب الزبون: الرصيد والحالة، وتعديل الاسم والرقم وموعد السداد. */
public class CustomerDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private CustomerDetailViewModel viewModel;
    private String customerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.customerRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        customerId = getIntent().getStringExtra(EXTRA_CUSTOMER_ID);
        if (customerId == null || !new AuthRepository().isSignedIn()) {
            customerId = null;
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(CustomerDetailViewModel.class);
        findViewById(R.id.btnCustomerBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnEditCustomer).setOnClickListener(v -> openEdit());
        findViewById(R.id.rowDueDate).setOnClickListener(v -> pickDueDate());

        viewModel.getCustomer().observe(this, this::show);
        viewModel.getNotFound().observe(this, event -> {
            if (event.getIfNotHandled() != null) finish();
        });
        viewModel.getMessage().observe(this, event -> {
            Integer res = event.getIfNotHandled();
            if (res != null) Toast.makeText(this, res, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (customerId != null) viewModel.start(customerId);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (customerId != null) viewModel.stop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        LockGuard.check(this);
    }

    private void show(Customer c) {
        TextView name = findViewById(R.id.tvDetailName);
        TextView phone = findViewById(R.id.tvDetailPhone);
        TextView balance = findViewById(R.id.tvDetailBalance);
        TextView dueDate = findViewById(R.id.tvDetailDueDate);

        name.setText(c.getName());
        if (c.getPhone() == null || c.getPhone().isEmpty()) {
            phone.setText(R.string.no_phone);
        } else {
            phone.setText(c.getPhone());
        }
        balance.setText(getString(R.string.amount_shekel, Money.format(c.getBalance())));
        if (c.getDueDate() > 0) {
            dueDate.setText(DateFormat.getDateInstance(DateFormat.LONG).format(new Date(c.getDueDate())));
        } else {
            dueDate.setText(R.string.customer_due_none);
        }
        StatusBadge.show(findViewById(R.id.tvDetailStatus), c);
    }

    private void openEdit() {
        // لسا ما وصلت بيانات الزبون، أو النافذة مفتوحة
        if (viewModel.getCustomer().getValue() == null
                || getSupportFragmentManager().findFragmentByTag(EditCustomerBottomSheet.TAG) != null) return;
        new EditCustomerBottomSheet().showNow(getSupportFragmentManager(), EditCustomerBottomSheet.TAG);
    }

    private void pickDueDate() {
        Customer c = viewModel.getCustomer().getValue();
        if (c == null) return;
        Calendar cal = Calendar.getInstance();
        if (c.getDueDate() > 0) cal.setTimeInMillis(c.getDueDate());
        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) -> viewModel.setDueDate(year, month, day),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.setButton(DialogInterface.BUTTON_NEUTRAL, getString(R.string.customer_due_none),
                (d, which) -> viewModel.clearDueDate());
        dialog.show();
    }
}
