package com.example.daftarii.auth;

import android.content.Context;
import android.content.SharedPreferences;

/** إعدادات بسيطة للجلسة محفوظة على الجهاز: "تذكرني"، و"زائر عمل حساب ولسا ما فعّله". */
public class SessionPrefs {

    private static final String FILE = "daftari_session";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_UPGRADING_GUEST = "upgrading_guest_uid";

    private final SharedPreferences prefs;

    public SessionPrefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean isRememberMe() {
        return prefs.getBoolean(KEY_REMEMBER_ME, false);
    }

    public void setRememberMe(boolean value) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply();
    }

    /**
     * هاد الحساب كان زائر ولسا ما فعّل إيميله؟ شاشة التفعيل بتسأل عشان "تغيير البريد"
     * يرجّعه زائر، بدل ما يحذف الحساب وتضيع بياناته. مربوط بالـ uid، فما بيأثّر على حساب تاني.
     */
    public boolean isUpgradingGuest(String uid) {
        return uid != null && uid.equals(prefs.getString(KEY_UPGRADING_GUEST, null));
    }

    /** null: خلص التحويل أو انلغى. */
    public void setUpgradingGuest(String uid) {
        prefs.edit().putString(KEY_UPGRADING_GUEST, uid).apply();
    }
}
