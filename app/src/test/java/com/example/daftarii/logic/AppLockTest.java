package com.example.daftarii.logic;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AppLockTest {

    private static final long NOW = 100_000;

    private static AppLock unlockedOnOneScreen() {
        AppLock lock = new AppLock();
        lock.onScreenStarted(NOW);
        lock.unlock();
        return lock;
    }

    @Test
    public void startsLocked() {
        assertTrue(new AppLock().isLocked());
    }

    @Test
    public void unlock_opensTheApp() {
        assertFalse(unlockedOnOneScreen().isLocked());
    }

    @Test
    public void movingBetweenScreens_staysUnlocked() {
        AppLock lock = unlockedOnOneScreen();
        lock.onScreenStarted(NOW + 10);        // الجديدة بتظهر قبل ما القديمة تختفي
        lock.onScreenStopped(NOW + 20, false);
        lock.onScreenStarted(NOW + 60_000);
        assertFalse(lock.isLocked());
    }

    @Test
    public void shortGapBetweenScreens_staysUnlocked() {
        AppLock lock = unlockedOnOneScreen();
        lock.onScreenStopped(NOW, false);
        lock.onScreenStarted(NOW + AppLock.GRACE_MS);
        assertFalse(lock.isLocked());
    }

    @Test
    public void leavingTheApp_locksIt() {
        AppLock lock = unlockedOnOneScreen();
        lock.onScreenStopped(NOW, false);
        lock.onScreenStarted(NOW + AppLock.GRACE_MS + 1);
        assertTrue(lock.isLocked());
    }

    @Test
    public void rotation_staysUnlocked() {
        AppLock lock = unlockedOnOneScreen();
        lock.onScreenStopped(NOW, true);
        lock.onScreenStarted(NOW + 5_000);
        assertFalse(lock.isLocked());
    }

    @Test
    public void lock_closesTheApp() {
        AppLock lock = unlockedOnOneScreen();
        lock.lock();
        assertTrue(lock.isLocked());
    }
}
