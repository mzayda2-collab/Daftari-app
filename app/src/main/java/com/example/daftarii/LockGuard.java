package com.example.daftarii;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.daftarii.auth.AuthRepository;

/**
 * حارس القفل. كل شاشة فيها بيانات بتناديه بـ onResume:
 * إذا التطبيق مقفول، بيخفي المحتوى وبيفتح شاشة القفل فوقها،
 * وبعد الـ PIN بيرجع المستخدم لنفس الشاشة.
 * الزائر ما إله PIN، فما بينقفل عليه.
 */
final class LockGuard {

    private LockGuard() {}

    static void check(Activity activity) {
        boolean locked = new AuthRepository().isEmailVerified() && DaftariApp.LOCK.isLocked();
        activity.findViewById(android.R.id.content)
                .setVisibility(locked ? View.INVISIBLE : View.VISIBLE);
        if (locked) activity.startActivity(new Intent(activity, LockActivity.class));
    }
}
