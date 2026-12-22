package com.example.daftarii.logic;

/**
 * التطبيق مقفول ولا مفتوح؟ بيبلّش مقفول، وبينفتح بالـ PIN أو البصمة،
 * وبيرجع يقفل لما المستخدم يطلع من التطبيق ويرجعله.
 *
 * محفوظ بالذاكرة بس (مش على الجهاز): إذا أندرويد سكّر التطبيق، بيرجع مقفول.
 * بدون Android، فبينفحص بـ JUnit.
 */
public final class AppLock {

    /** لما ننتقل من شاشة لشاشة ممكن تمر لحظة بدون ولا شاشة. هاي مش خروج من التطبيق. */
    static final long GRACE_MS = 700;

    private boolean unlocked = false;
    private int visibleScreens = 0;
    private long leftAt = 0;

    public boolean isLocked() {
        return !unlocked;
    }

    public void unlock() {
        unlocked = true;
    }

    public void lock() {
        unlocked = false;
    }

    /** شاشة ظهرت. إذا كنا برّا التطبيق أكتر من لحظة، بنقفل. */
    public void onScreenStarted(long now) {
        if (visibleScreens == 0 && leftAt > 0 && now - leftAt > GRACE_MS) lock();
        visibleScreens++;
        leftAt = 0;
    }

    /** شاشة اختفت. لفّة الشاشة (rotation) مش خروج. */
    public void onScreenStopped(long now, boolean rotating) {
        if (visibleScreens > 0) visibleScreens--;
        leftAt = visibleScreens == 0 && !rotating ? now : 0;
    }
}
