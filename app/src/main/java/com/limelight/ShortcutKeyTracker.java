package com.limelight;

import java.util.HashSet;
import java.util.Set;

/** Tracks the physical key pairs intercepted by the accessibility service. */
public final class ShortcutKeyTracker {
    public interface Release { void keyUp(int deviceId, int keyCode); }
    private final Set<Long> held = new HashSet<>();
    private long id(int deviceId, int keyCode) { return ((long) deviceId << 32) | (keyCode & 0xffffffffL); }
    public boolean down(int deviceId, int keyCode) { return held.add(id(deviceId, keyCode)); }
    public boolean up(int deviceId, int keyCode) { return held.remove(id(deviceId, keyCode)); }
    public boolean contains(int deviceId, int keyCode) { return held.contains(id(deviceId, keyCode)); }
    public void releaseAll(Release release) {
        Set<Long> pending = new HashSet<>(held);
        held.clear();
        for (long id : pending) release.keyUp((int)(id >> 32), (int)id);
    }
}
