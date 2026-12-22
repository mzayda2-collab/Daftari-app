package com.example.daftarii.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.daftarii.R;
import com.example.daftarii.logic.AuthError;
import com.example.daftarii.logic.GuestTrial;
import com.example.daftarii.logic.Validators;
import com.example.daftarii.util.Event;

/** منطق شاشة تسجيل الدخول. الشاشة بتسمع للـ LiveData وبتعرض بس. */
public class LoginViewModel extends AndroidViewModel {

    /** وين بيروح المستخدم بعد الدخول. */
    public enum Destination { HOME, LOCK, VERIFY_EMAIL, GUEST_EXPIRED }

    private final AuthRepository repo;
    private final SessionPrefs prefs;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> emailError = new MutableLiveData<>();
    private final MutableLiveData<Integer> passwordError = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Destination>> navigation = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application app) {
        super(app);
        repo = new AuthRepository();
        prefs = new SessionPrefs(app);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Integer> getEmailError() { return emailError; }
    public LiveData<Integer> getPasswordError() { return passwordError; }
    public LiveData<Event<Integer>> getMessage() { return message; }
    public LiveData<Event<Destination>> getNavigation() { return navigation; }

    public boolean isRememberMe() {
        return prefs.isRememberMe();
    }

    /**
     * بتنادى لما الشاشة تفتح:
     * - زائر: على الرئيسية، أو إذا خلصت الـ 7 أيام بنطلب منه يعمل حساب (وبياناته بتضل).
     * - "تذكرني" معلّمة والحساب مفعّل: على شاشة القفل، بدون ما يكتب الإيميل وكلمة السر.
     * - حساب لسا مش مفعّل: على شاشة التفعيل.
     * - مسجّل دخول بس ما علّم "تذكرني": بنطلّعه، وبيسجّل دخول من جديد.
     */
    public void checkSession() {
        if (!repo.isSignedIn()) return;
        if (repo.isGuest()) {
            boolean expired = GuestTrial.isExpired(repo.accountCreatedAt(), System.currentTimeMillis());
            navigation.setValue(new Event<>(expired ? Destination.GUEST_EXPIRED : Destination.HOME));
        } else if (!repo.isEmailVerified()) {
            navigation.setValue(new Event<>(Destination.VERIFY_EMAIL));
        } else if (prefs.isRememberMe()) {
            navigation.setValue(new Event<>(Destination.LOCK));
        } else {
            repo.signOut();
        }
    }

    public void login(String email, String password, boolean rememberMe) {
        Integer eErr = AuthMessages.emailError(Validators.email(email));
        Integer pErr = password == null || password.isEmpty()
                ? Integer.valueOf(R.string.error_password_empty) : null;
        emailError.setValue(eErr);
        passwordError.setValue(pErr);
        if (eErr != null || pErr != null) return;

        loading.setValue(true);
        repo.login(email, password, new AuthRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean verified) {
                loading.setValue(false);
                prefs.setRememberMe(rememberMe);
                if (Boolean.TRUE.equals(verified)) repo.saveUserProfile(null, false);
                navigation.setValue(new Event<>(Boolean.TRUE.equals(verified)
                        ? Destination.LOCK
                        : Destination.VERIFY_EMAIL));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                loading.setValue(false);
                message.setValue(new Event<>(AuthMessages.of(error)));
            }
        });
    }

    /** الدخول كزائر (7 أيام تجربة). */
    public void loginAsGuest() {
        loading.setValue(true);
        repo.signInAsGuest(new AuthRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void ignored) {
                loading.setValue(false);
                navigation.setValue(new Event<>(Destination.HOME));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                loading.setValue(false);
                message.setValue(new Event<>(AuthMessages.of(error)));
            }
        });
    }
}
