package com.example.daftarii.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.daftarii.logic.AuthError;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * المكان الوحيد بالتطبيق اللي بيحكي مع Firebase Authentication (ومع ملف المستخدم users/{uid}).
 * الشاشات ما بتستخدم FirebaseAuth مباشرة، بتمرّ من هون عن طريق الـ ViewModel.
 */
public class AuthRepository {

    /** نتيجة عملية: يا نجحت يا رجّعت خطأ مفهوم. */
    public interface Callback<T> {
        void onSuccess(T result);
        void onError(@NonNull AuthError error);
    }

    private final FirebaseAuth auth;

    public AuthRepository() {
        this(FirebaseAuth.getInstance());
    }

    public AuthRepository(FirebaseAuth auth) {
        this.auth = auth;
    }

    // ---------------- حالة المستخدم الحالي ----------------

    @Nullable
    public FirebaseUser currentUser() {
        return auth.getCurrentUser();
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    public boolean isEmailVerified() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && !user.isAnonymous() && user.isEmailVerified();
    }

    /** الزائر = حساب Anonymous بـ Firebase، بدون إيميل. */
    public boolean isGuest() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isAnonymous();
    }

    /**
     * وقت إنشاء الحساب من سيرفر Firebase. للزائر هاد أول يوم بالتجربة،
     * فما بيتغيّر لو المستخدم غيّر ساعة الجوال. 0 إذا مش معروف.
     */
    public long accountCreatedAt() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getMetadata() == null) return 0;
        return user.getMetadata().getCreationTimestamp();
    }

    @Nullable
    public String currentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /** اسم المحل، أو null إذا مش محفوظ. */
    @Nullable
    public String currentDisplayName() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getDisplayName() : null;
    }

    @Nullable
    public String currentEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    // ---------------- الزائر ----------------

    /** الدخول كزائر. لازم Anonymous يكون مفعّل بـ Firebase Console ← Authentication. */
    public void signInAsGuest(Callback<Void> callback) {
        auth.signInAnonymously()
                .addOnSuccessListener(r -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    /**
     * الزائر بيصير حساب: بنربط إيميل وكلمة سر بنفس حسابه (linkWithCredential).
     * الـ uid ما بيتغيّر، فكل الزباين والديون بتضل مكانها.
     *
     * بينجح من لحظة الربط. النتيجة: true إذا انبعت رابط التفعيل، و false إذا لأ
     * (الحساب جاهز، وبيقدر يعيد الإرسال من شاشة التفعيل).
     */
    public void upgradeGuest(String shopName, String email, String password, Callback<Boolean> callback) {
        FirebaseUser guest = auth.getCurrentUser();
        if (guest == null || !guest.isAnonymous()) {
            callback.onError(AuthError.UNKNOWN);
            return;
        }
        guest.linkWithCredential(EmailAuthProvider.getCredential(email.trim(), password))
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser() != null ? result.getUser() : guest;
                    UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                            .setDisplayName(shopName.trim())
                            .build();
                    user.updateProfile(profile).addOnCompleteListener(ignored ->
                            user.sendEmailVerification().addOnCompleteListener(sent ->
                                    callback.onSuccess(sent.isSuccessful())));
                })
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    /** عكس التحويل: بيشيل الإيميل، وبيرجع زائر بنفس الـ uid ونفس البيانات. */
    public void backToGuest(Callback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(AuthError.UNKNOWN);
            return;
        }
        user.unlink(EmailAuthProvider.PROVIDER_ID)
                .addOnSuccessListener(r -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    // ---------------- إنشاء حساب وتفعيل الإيميل ----------------

    /**
     * إنشاء حساب: بيعمل الحساب، وبيحفظ اسم المحل، وبيبعت رابط التفعيل.
     * المستخدم بيضل مسجّل دخول (بس مش مفعّل) عشان شاشة التفعيل تقدر تفحص.
     */
    public void register(String shopName, String email, String password, Callback<Void> callback) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError(AuthError.UNKNOWN);
                        return;
                    }
                    UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                            .setDisplayName(shopName.trim())
                            .build();
                    // إذا حفظ الاسم فشل، مش مشكلة كبيرة: المهم رابط التفعيل
                    user.updateProfile(profile).addOnCompleteListener(ignored ->
                            user.sendEmailVerification()
                                    .addOnSuccessListener(v -> callback.onSuccess(null))
                                    .addOnFailureListener(e -> callback.onError(toAuthError(e))));
                })
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }
    public void login(String email, String password, Callback<Boolean> callback) {
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError(AuthError.UNKNOWN);
                        return;
                    }
                    callback.onSuccess(!user.isAnonymous() && user.isEmailVerified());
                })
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    /** إعادة إرسال رابط التفعيل. */
    public void resendVerificationEmail(Callback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(AuthError.UNKNOWN);
            return;
        }
        user.sendEmailVerification()
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    /** بيجيب حالة المستخدم من جديد من السيرفر، وبيرجّع true إذا صار الإيميل مفعّل. */
    public void reloadAndCheckVerified(Callback<Boolean> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(AuthError.UNKNOWN);
            return;
        }
        user.reload()
                .addOnSuccessListener(v -> {
                    FirebaseUser refreshed = auth.getCurrentUser();
                    callback.onSuccess(refreshed != null && refreshed.isEmailVerified());
                })
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    // ---------------- استعادة كلمة السر ----------------

    /**
     * بيبعت رابط استعادة كلمة السر. الرابط بيشتغل مرة وحدة وإله مدة صلاحية،
     * وصفحة Firebase بتحكي للمستخدم إذا الرابط انتهى أو انستعمل، فبيطلب واحد جديد من التطبيق.
     */
    public void sendPasswordReset(String email, Callback<Void> callback) {
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toAuthError(e)));
    }

    /**
     * لشاشة التفعيل ("تغيير البريد"): بيمسح الحساب اللي لسا ما تفعّل وبيطلّع المستخدم.
     * هيك الإيميل الغلط ما بيضل محجوز.
     */
    public void deleteUnverifiedAccount(Callback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.isAnonymous() || user.isEmailVerified()) {
            auth.signOut();
            callback.onSuccess(null);
            return;
        }
        user.delete().addOnCompleteListener(task -> {
            auth.signOut();
            callback.onSuccess(null);
        });
    }

    /**
     * ملف المستخدم بـ Firestore: users/{uid}. بنحفظه بعد إنشاء الحساب وبعد الدخول.
     * merge: ما بيمسح حقول تانية. ما بيوقف الدخول إذا فشل: لما يرجع الإنترنت Firestore بيكمّل لحاله.
     *
     * @param shopName اسم المحل إذا معروف (وقت التسجيل). null: بناخده من displayName.
     * @param isNew    حساب جديد: بنحفظ createdAt.
     */
    public void saveUserProfile(@Nullable String shopName, boolean isNew) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        long now = System.currentTimeMillis();
        Map<String, Object> doc = new HashMap<>();
        doc.put("uid", user.getUid());
        doc.put("isAnonymous", user.isAnonymous());
        doc.put("emailVerified", user.isEmailVerified());
        doc.put("lastLoginAt", now);
        if (isNew) doc.put("createdAt", now);
        if (user.getEmail() != null) doc.put("email", user.getEmail());
        String name = shopName != null ? shopName.trim() : user.getDisplayName();
        if (name != null && !name.trim().isEmpty()) {
            doc.put("shopName", name.trim());
            doc.put("displayName", name.trim());
        }
        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .set(doc, SetOptions.merge());
    }

    public void signOut() {
        auth.signOut();
    }

    // ---------------- تحويل الأخطاء ----------------

    @NonNull
    static AuthError toAuthError(@Nullable Exception e) {
        if (e instanceof FirebaseNetworkException) return AuthError.NETWORK;
        if (e instanceof FirebaseTooManyRequestsException) return AuthError.TOO_MANY_REQUESTS;
        if (e instanceof FirebaseAuthException) {
            return AuthError.fromFirebaseCode(((FirebaseAuthException) e).getErrorCode());
        }
        return AuthError.UNKNOWN;
    }
}
