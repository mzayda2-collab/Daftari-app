package com.example.daftarii;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daftarii.auth.AuthRepository;
import com.example.daftarii.auth.SessionPrefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * الرئيسية. بـ Sprint 1 فيها شريط الزائر وزر تسجيل الخروج.
 * قائمة الزباين بتنضاف هون مع القصص #8 و #9.
 */
public class MainActivity extends AppCompatActivity {

    private final AuthRepository repo = new AuthRepository();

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
