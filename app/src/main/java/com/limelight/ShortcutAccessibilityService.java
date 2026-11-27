package com.limelight;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/** Optional, explicitly enabled fallback for keyboard shortcuts intercepted by Android. */
public class ShortcutAccessibilityService extends AccessibilityService {
    private static ShortcutAccessibilityService instance;
    private static Game activeGame;
    private final ShortcutKeyTracker keys = new ShortcutKeyTracker();

    static void setActiveGame(Game game) {
        if (activeGame != game && instance != null) instance.releaseKeys();
        activeGame = game;
        if (instance != null) instance.updateFiltering();
    }

    static void clearGame(Game game) {
        if (activeGame == game) setActiveGame(null);
    }

    private void updateFiltering() {
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        if (activeGame != null) info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        else info.flags &= ~AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        setServiceInfo(info);
    }

    @Override protected void onServiceConnected() {
        instance = this;
        updateFiltering();
    }

    private void releaseKeys() {
        Game game = activeGame;
        keys.releaseAll((device, key) -> {
            if (game != null) {
                game.releaseAccessibilityKey(device, key);
            }
        });
    }

    @Override public boolean onUnbind(Intent intent) {
        releaseKeys();
        instance = null;
        return super.onUnbind(intent);
    }

    @Override protected boolean onKeyEvent(KeyEvent event) {
        Game game = activeGame;
        InputDevice device = event.getDevice();
        if (game == null || device == null || device.isVirtual() ||
                device.getKeyboardType() != InputDevice.KEYBOARD_TYPE_ALPHABETIC ||
                !event.isFromSource(InputDevice.SOURCE_KEYBOARD) ||
                (event.getFlags() & KeyEvent.FLAG_VIRTUAL_HARD_KEY) != 0) return false;
        int deviceId = event.getDeviceId(), key = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (keys.contains(deviceId, key)) return true;
            if (!game.canForwardAccessibilityKey(event)) return false;
            if (!game.handleKeyDown(event)) return false;
            keys.down(deviceId, key);
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_UP && keys.up(deviceId, key)) {
            game.handleKeyUp(event);
            return true;
        }
        return false;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { releaseKeys(); }
}
