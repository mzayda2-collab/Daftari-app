package com.example.daftarii.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.daftarii.R;
import com.example.daftarii.logic.AuthError;
import com.example.daftarii.logic.Validators;
import com.example.daftarii.util.Event;

/**
 * تحويل الزائر لحساب (اسم المحل، الإيميل، كلمة السر). البيانات بتضل لأنه الـ uid نفسه.
 * بعد النجاح: رابط تفعيل، وبعدين شاشة "فعّل بريدك" متل التسجيل العادي.
 */
public class GuestUpgradeViewModel extends AndroidViewModel {

    private final AuthRepository repo;
    private final SessionPrefs prefs;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> shopNameError = new MutableLiveData<>();
    private final MutableLiveData<Integer> emailError = new MutableLiveData<>();
    private final MutableLiveData<Integer> passwordError = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    /** الحساب انعمل: على شاشة التفعيل. */
    private final MutableLiveData<Event<Boolean>> upgraded = new MutableLiveData<>();

    public GuestUpgradeViewModel(@NonNull Application app) {
        super(app);
        repo = new AuthRepository();
        prefs = new SessionPrefs(app);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Integer> getShopNameError() { return shopNameError; }
    public LiveData<Integer> getEmailError() { return emailError; }
    public LiveData<Integer> getPasswordError() { return passwordError; }
    public LiveData<Event<Integer>> getMessage() { return message; }
    public LiveData<Event<Boolean>> getUpgraded() { return upgraded; }

    /** الشاشة بتشتغل بس للزائر. */
    public boolean isGuest() {
        return repo.isGuest();
    }

    public void upgrade(String shopName, String email, String password) {
        Integer nErr = AuthMessages.shopNameError(Validators.shopName(shopName));
        Integer eErr = AuthMessages.emailError(Validators.email(email));
        Integer pErr = AuthMessages.passwordError(Validators.password(password));
        shopNameError.setValue(nErr);
        emailError.setValue(eErr);
        passwordError.setValue(pErr);
        if (nErr != null || eErr != null || pErr != null) return;

        if (Boolean.TRUE.equals(loading.getValue())) return;
        loading.setValue(true);
        // قبل الطلب مش بعده: لو التطبيق انقفل بالنص، بنضل نعرف إنه هاد الحساب عليه بيانات زائر
        prefs.setUpgradingGuest(repo.currentUid());
        repo.upgradeGuest(shopName, email, password, new AuthRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean linkSent) {
                loading.setValue(false);
                prefs.setRememberMe(true);
                repo.saveUserProfile(shopName, false);
                if (!Boolean.TRUE.equals(linkSent)) {
                    message.setValue(new Event<>(R.string.guest_upgrade_link_not_sent));
                }
                upgraded.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                loading.setValue(false);
                // لسا زائر: الربط ما صار
                if (repo.isGuest()) prefs.setUpgradingGuest(null);
                if (error == AuthError.INVALID_EMAIL || error == AuthError.EMAIL_IN_USE) {
                    emailError.setValue(AuthMessages.of(error));
                } else if (error == AuthError.WEAK_PASSWORD) {
                    passwordError.setValue(AuthMessages.of(error));
                } else {
                    message.setValue(new Event<>(AuthMessages.of(error)));
                }
            }
        });
    }
}
