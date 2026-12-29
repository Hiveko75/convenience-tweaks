package io.github.hiveko.conveniencetweaks;

/** State set while choosing the contextual bar and read when rendering its background. */
public interface LocatorVisibility {
    boolean convenienceTweaks$drawWaypoints();

    /** One instance per HUD. Selection is restarted before each contextual bar decision. */
    final class Selection {
        private boolean wanted;

        public void reset() {
            wanted = false;
        }

        public boolean hasWaypoints(boolean original) {
            return original || Tweaks.locatorOnXpBar();
        }

        public boolean prioritizeJump(boolean original) {
            if (Tweaks.locatorOnXpBar()) wanted = true;
            return original;
        }

        public boolean prioritizeExperience(boolean original) {
            if (!Tweaks.locatorOnXpBar()) return original;
            wanted = true;
            return true;
        }

        public boolean draw() {
            return wanted && Tweaks.locatorOnXpBar();
        }
    }
}
