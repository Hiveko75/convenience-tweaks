package io.github.hiveko.conveniencetweaks.ghast;

/**
 * The pilot's key state on a Happy Ghast; one instance per pilot. Time is counted in sampled input ticks, so it
 * does not depend on the frame rate.
 * <p>
 * Sneak has two jobs: held, it descends; pressed twice within {@link #DISMOUNT_TICKS}, it dismounts. With the
 * game's Sneak option set to Toggle the game reports the key as down after the first press and as up after the
 * second, so there every change of that state counts as one press: one press starts the descent, the next stops
 * it, and two presses in quick succession dismount.
 */
public final class GhastKeys {
    private static final int DISMOUNT_TICKS = 5;
    /** How long the dismount request is repeated to the game; if the mount is still there after that, it is dropped. */
    private static final int LEAVE_TICKS = 20;
    private Object mount;
    private boolean previousSneak, previousForward, boosting, descending;
    private int sneakAge, forwardAge, leaving;

    public boolean active(Object vehicle) {
        return mount != null && vehicle == mount;
    }

    public void reset() {
        mount = null;
        previousSneak = previousForward = boosting = descending = false;
        sneakAge = forwardAge = Integer.MAX_VALUE;
        leaving = 0;
    }

    /**
     * Takes this tick's keys. Returns true while the pilot is asking to dismount: from the second quick press
     * until the mount is gone, at most {@link #LEAVE_TICKS} ticks. One tick alone could be missed by a server
     * that reads two input packets between two of its own ticks.
     */
    public boolean sample(Object vehicle, boolean sneak, boolean toggleSneak, boolean forward, boolean sprint,
            int sprintWindow) {
        if (!active(vehicle)) {
            reset();
            mount = vehicle;
            // a sneak that was toggled on before mounting is not a press
            previousSneak = toggleSneak && sneak;
        }
        if (sneakAge < Integer.MAX_VALUE) sneakAge++;
        if (forwardAge < Integer.MAX_VALUE) forwardAge++;
        if (leaving > 0) leaving--;
        checkDismount(sneak, toggleSneak);
        updateBoost(forward, sprint, sprintWindow);
        descending = sneak && leaving == 0;
        previousSneak = sneak;
        previousForward = forward;
        return leaving > 0;
    }

    private void checkDismount(boolean sneak, boolean toggleSneak) {
        boolean pressed = toggleSneak ? sneak != previousSneak : sneak && !previousSneak;
        if (pressed) {
            boolean second = sneakAge <= DISMOUNT_TICKS;
            sneakAge = second ? Integer.MAX_VALUE : 0;
            if (second) leaving = LEAVE_TICKS;
        }
    }

    private void updateBoost(boolean forward, boolean sprint, int sprintWindow) {
        if (forward && !previousForward) {
            boosting = sprintWindow > 0 && forwardAge <= sprintWindow;
            forwardAge = boosting ? Integer.MAX_VALUE : 0;
        }
        boosting = forward && (sprint || boosting);
    }

    public boolean descending() { return descending; }

    /** The game halves reverse input; the forward boost applies only to the part that follows the pitch. */
    public double longitudinalScale(float impulse, double boost) {
        if (impulse < 0) return 2.0;
        return impulse > 0 && boosting ? boost : 1.0;
    }

    /**
     * The vertical input: the game's pitch part scaled like the forward part, plus a full unit up for Jump (the
     * game gives half) and a full unit down for Sneak.
     */
    public double vertical(double vanillaY, double unit, boolean jumping, double scale) {
        double pitch = vanillaY - (jumping ? unit * 0.5 : 0.0);
        return pitch * scale + ((jumping ? 1 : 0) - (descending ? 1 : 0)) * unit;
    }
}
