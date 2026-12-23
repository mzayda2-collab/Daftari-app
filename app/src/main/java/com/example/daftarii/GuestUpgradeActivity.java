package com.example.daftarii;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.daftarii.auth.GuestUpgradeViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * الزائر بيعمل حساب وبياناته بتضل (القصة #6). بتفتح من شريط الزائر، ومن تسجيل خروج الزائر،
 * ومن رسالة انتهاء التجربة. كل المنطق بـ GuestUpgradeViewModel.
 */
public class GuestUpgradeActivity extends AppCompatActivity {

    private GuestUpgradeViewModel viewModel;
    private TextInputLayout tilName, tilEmail, tilPassword;
    private TextInputEditText etName, etEmail, etPassword;
    private View btnSubmit, progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_upgrade);

        viewModel = new ViewModelProvider(this).get(GuestUpgradeViewModel.class);
        if (!viewModel.isGuest()) {
            // مش زائر (أو طلع): ما إله شغل هون
            goTo(LoginActivity.class);
            return;
        }

        tilName = findViewById(R.id.tilUpgradeName);
        tilEmail = findViewById(R.id.tilUpgradeEmail);
        tilPassword = findViewById(R.id.tilUpgradePassword);
        etName = findViewById(R.id.etUpgradeName);
        etEmail = findViewById(R.id.etUpgradeEmail);
        etPassword = findViewById(R.id.etUpgradePassword);
        btnSubmit = findViewById(R.id.btnUpgradeSubmit);
        progress = findViewById(R.id.progressUpgrade);

        findViewById(R.id.btnUpgradeBack).setOnClickListener(v -> goBack());
        btnSubmit.setOnClickListener(v -> viewModel.upgrade(
                text(etName), text(etEmail),
                etPassword.getText() != null ? etPassword.getText().toString() : ""));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        observe();
    }

    private void observe() {
        viewModel.getLoading().observe(this, loading -> {
            boolean on = Boolean.TRUE.equals(loading);
            progress.setVisibility(on ? View.VISIBLE : View.GONE);
            btnSubmit.setEnabled(!on);
        });
        viewModel.getShopNameError().observe(this, res -> tilName.setError(res == null ? null : getString(res)));
        viewModel.getEmailError().observe(this, res -> tilEmail.setError(res == null ? null : getString(res)));
        viewModel.getPasswordError().observe(this, res -> tilPassword.setError(res == null ? null : getString(res)));
        viewModel.getMessage().observe(this, event -> {
            Integer res = event.getIfNotHandled();
            if (res != null) Toast.makeText(this, res, Toast.LENGTH_LONG).show();
        });
        viewModel.getUpgraded().observe(this, event -> {
            if (event.getIfNotHandled() != null) goTo(VerifyEmailActivity.class);
        });
    }

    /** لو فتحت لحالها (بعد "تغيير البريد"): شاشة الدخول بتعرف توجّه الزائر للرئيسية. */
    private void goBack() {
        if (isTaskRoot()) goTo(LoginActivity.class);
        else finish();
    }

    private static String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void goTo(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
