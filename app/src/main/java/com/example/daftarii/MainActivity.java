package com.example.daftarii;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.example.daftarii.auth.SessionPrefs;
import com.example.daftarii.customers.CustomersAdapter;
import com.example.daftarii.customers.CustomersViewModel;
import com.example.daftarii.customers.NewCustomerViewModel;
import com.example.daftarii.util.Event;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * الرئيسية: شريط الزائر، وقائمة الزباين، وزر "زبون جديد"، وتسجيل الخروج.
 * البحث والحالة ومجموع الديون بينضافوا مع القصة #9.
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
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (!repo.isSignedIn()) {
            goToLogin();
            return;
        }

        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        setupCustomers();
    }

    private void setupCustomers() {
        ViewModelProvider provider = new ViewModelProvider(this);
        customers = provider.get(CustomersViewModel.class);

        CustomersAdapter adapter = new CustomersAdapter();
        RecyclerView list = findViewById(R.id.rvCustomers);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        View empty = findViewById(R.id.tvCustomersEmpty);
        customers.getCustomers().observe(this, items -> {
            adapter.submit(items);
            empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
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
    }

    private void confirmLogout() {
        if (repo.isGuest()) {
            // الزائر: تحذير إنه بياناته رح تضيع، مع خيار يعمل حساب بدل ما يطلع
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.profile_logout_guest_title)
                    .setMessage(R.string.guest_logout_message)
                    .setPositiveButton(R.string.guest_banner_action, (d, w) ->
                            startActivity(new Intent(this, RegisterActivity.class)))
                    .setNegativeButton(R.string.profile_logout_anyway, (d, w) -> logout())
                    .setNeutralButton(android.R.string.cancel, null)
                    .show();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.profile_logout_title)
                    .setMessage(R.string.logout_message)
                    .setPositiveButton(R.string.profile_logout_confirm, (d, w) -> logout())
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }
    }

    private void logout() {
        // قبل signOut: وإلا الـ listener بيرجّع خطأ صلاحيات
        customers.stop();
        new SessionPrefs(this).setRememberMe(false);
        repo.signOut();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
