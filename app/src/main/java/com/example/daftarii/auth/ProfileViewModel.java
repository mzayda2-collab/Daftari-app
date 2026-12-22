package com.example.daftarii.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;

/** منطق شاشة "حسابي": بيانات الحساب، والبصمة، وتسجيل الخروج. */
public class ProfileViewModel extends AndroidViewModel {

    private final AuthRepository repo = new AuthRepository();
    private final PinStore store;

    public ProfileViewModel(@NonNull Application app) {
        super(app);
        store = new PinStore(app);
    }

    public boolean isSignedIn() { return repo.isSignedIn(); }
    public boolean isGuest() { return repo.isGuest(); }

    @Nullable
    public String shopName() { return repo.currentDisplayName(); }

    @Nullable
    public String email() { return repo.currentEmail(); }

    /** الجوال فيه بصمة مسجّلة. */
    public boolean isBiometricAvailable() {
        return BiometricHelper.canUse(getApplication());
    }

    public boolean isBiometricEnabled() {
        String uid = repo.currentUid();
        return uid != null && isBiometricAvailable() && store.isBiometricEnabled(uid);
    }

    public void setBiometricEnabled(boolean enabled) {
        String uid = repo.currentUid();
        if (uid != null) store.setBiometricEnabled(uid, enabled);
    }

    /** بيمسح الـ PIN والبصمة و"تذكرني" عن الجهاز، وبيطلع. البيانات بتضل بالحساب. */
    public void logout() {
        store.clear();
        new SessionPrefs(getApplication()).setRememberMe(false);
        repo.signOut();
    }
}
