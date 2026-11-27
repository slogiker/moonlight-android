import com.limelight.ShortcutKeyTracker;
public class ShortcutKeyTrackerTest {
 public static void main(String[] args) {
  ShortcutKeyTracker t = new ShortcutKeyTracker();
  if (!t.down(1, 20) || t.down(1, 20) || t.up(2, 20) || !t.up(1, 20) || t.up(1, 20)) throw new AssertionError("matched pairs");
  t.down(1, 10); t.down(2, 10);
  final int[] count = {0}; t.releaseAll((device, key) -> count[0]++);
  if (count[0] != 2 || t.up(1, 10)) throw new AssertionError("release all");
  System.out.println("ShortcutKeyTrackerTest passed");
 }
}
