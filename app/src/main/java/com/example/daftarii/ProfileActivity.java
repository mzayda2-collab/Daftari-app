package com.example.daftarii;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.daftarii.auth.ProfileViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

/** "حسابي": البصمة، وتغيير الـ PIN، وتسجيل الخروج. الزائر بيشوف تسجيل الخروج بس. */
public class ProfileActivity extends AppCompatActivity {

    private ProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        if (!viewModel.isSignedIn()) {
            goToLogin();
            return;
        }

        findViewById(R.id.btnProfileBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        showAccount();
        setupSecurity();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!viewModel.isSignedIn()) return;
        // ممكن المستخدم سجّل بصمة بإعدادات الجوال ورجع
        refreshBiometric();
        LockGuard.check(this);
    }

    private void showAccount() {
        TextView name = findViewById(R.id.tvProfileName);
        TextView email = findViewById(R.id.tvProfileEmail);
        if (viewModel.isGuest()) {
            name.setText(R.string.guest_banner_title);
            email.setText(R.string.profile_guest_hint);
            return;
        }
        String shop = viewModel.shopName();
        if (shop == null || shop.trim().isEmpty()) {
            name.setText(R.string.app_name);
        } else {
            name.setText(shop);
        }
        email.setText(viewModel.email());
    }

    private void setupSecurity() {
        if (viewModel.isGuest()) {
            findViewById(R.id.groupSecurity).setVisibility(View.GONE);
            return;
        }
        MaterialSwitch biometric = findViewById(R.id.switchBiometric);
        findViewById(R.id.rowBiometric).setOnClickListener(v -> {
            if (!biometric.isEnabled()) return;
            biometric.toggle();
            viewModel.setBiometricEnabled(biometric.isChecked());
        });
        findViewById(R.id.rowChangePin).setOnClickListener(v ->
                startActivity(new Intent(this, CreatePinActivity.class)
                        .putExtra(CreatePinActivity.EXTRA_CHANGE_PIN, true)));
    }

    private void refreshBiometric() {
        if (viewModel.isGuest()) return;
        boolean available = viewModel.isBiometricAvailable();
        MaterialSwitch biometric = findViewById(R.id.switchBiometric);
        biometric.setEnabled(available);
        biometric.setChecked(viewModel.isBiometricEnabled());
        TextView hint = findViewById(R.id.tvBiometricHint);
        hint.setText(available ? R.string.profile_biometric_hint : R.string.profile_biometric_unavailable);
    }

    private void confirmLogout() {
        if (viewModel.isGuest()) {
            // الزائر: تحذير إنه بياناته رح تضيع، مع خيار يعمل حساب بدل ما يطلع
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.profile_logout_guest_title)
                    .setMessage(R.string.guest_logout_message)
                    .setPositiveButton(R.string.guest_banner_action, (d, w) ->
                            startActivity(new Intent(this, GuestUpgradeActivity.class)))
                    .setNegativeButton(R.string.profile_logout_anyway, (d, w) -> logout())
                    .setNeutralButton(R.string.action_cancel, null)
                    .show();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.profile_logout_title)
                    .setMessage(R.string.logout_message)
                    .setPositiveButton(R.string.profile_logout_confirm, (d, w) -> logout())
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }
    }

    private void logout() {
        viewModel.logout();
        DaftariApp.LOCK.lock();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
