package com.example.daftarii;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daftarii.auth.AuthRepository;
import com.example.daftarii.customers.CustomersAdapter;
import com.example.daftarii.customers.CustomersViewModel;
import com.example.daftarii.customers.NewCustomerViewModel;
import com.example.daftarii.logic.Money;
import com.example.daftarii.util.Event;
import com.google.android.material.textfield.TextInputEditText;

/**
 * الرئيسية: شريط الزائر، ومجموع الديون، والبحث، وقائمة الزباين، وزر "زبون جديد"، و"حسابي".
 */
public class MainActivity extends AppCompatActivity {

    private final AuthRepository repo = new AuthRepository();
    private CustomersViewModel customers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime: لما الكيبورد تفتح للبحث، القائمة بتصغر وما بتتغطى
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (!repo.isSignedIn()) {
            goToLogin();
            return;
        }

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        setupCustomers();
    }

    private void setupCustomers() {
        ViewModelProvider provider = new ViewModelProvider(this);
        customers = provider.get(CustomersViewModel.class);

        CustomersAdapter adapter = new CustomersAdapter(customer ->
                startActivity(new Intent(this, CustomerDetailActivity.class)
                        .putExtra(CustomerDetailActivity.EXTRA_CUSTOMER_ID, customer.getId())));
        RecyclerView list = findViewById(R.id.rvCustomers);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        customers.getCustomers().observe(this, adapter::submit);

        TextView empty = findViewById(R.id.tvCustomersEmpty);
        customers.getEmptyText().observe(this, res -> {
            if (res != null) empty.setText(res);
            empty.setVisibility(res != null ? View.VISIBLE : View.GONE);
        });

        TextView total = findViewById(R.id.tvTotalOwed);
        customers.getTotalOwed().observe(this, agorot ->
                total.setText(getString(R.string.amount_shekel, Money.format(agorot))));

        TextInputEditText search = findViewById(R.id.etSearch);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                customers.search(s.toString());
            }
        });

        customers.getMessage().observe(this, this::showMessage);
        provider.get(NewCustomerViewModel.class).getMessage().observe(this, this::showMessage);

        findViewById(R.id.btnNewCustomer).setOnClickListener(v -> openNewCustomer());
    }

    private void openNewCustomer() {
        // كبستين ورا بعض ما بيفتحوا نافذتين
        if (getSupportFragmentManager().findFragmentByTag(NewCustomerBottomSheet.TAG) != null) return;
        new NewCustomerBottomSheet().showNow(getSupportFragmentManager(), NewCustomerBottomSheet.TAG);
    }

    private void showMessage(Event<Integer> event) {
        Integer res = event.getIfNotHandled();
        if (res != null) Toast.makeText(this, res, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (customers != null) customers.start();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (customers != null) customers.stop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // كل مرة بترجع للرئيسية: بنحدّث أيام التجربة، وإذا خلصت بنوقف
        if (GuestBanner.setup(this)) return;
        if (repo.isSignedIn()) LockGuard.check(this);
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
