package io.github.hiveko.conveniencetweaks;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.IntSupplier;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/**
 * The hotbar scroll without wrapping ({@code no_hotbar_wrap}), with Axiom's builder tool slot when Axiom is installed
 * ({@code hotbar_axiom_slot}).
 * <p>
 * Axiom puts its builder tool slot right of slot 9 and reaches it through the wrap: from slot 9 to the right, or from
 * slot 1 to the left. With the switch on, the scroll goes from slot 9 to the right into Axiom's slot and stops there;
 * to the left it goes back to slot 9, and from slot 1 to the left it stops at slot 1. Axiom's own handling still runs
 * for everything else (a tool that uses the wheel itself, Axiom's flight speed on the wheel), because the original
 * call, which goes through Axiom, is made in those cases. Axiom is reached through reflection; if its methods are
 * not found, the scroll just stops at slots 1 and 9.
 */
public final class HotbarScroll {
    private static boolean looked = false;
    // The active check is assigned last. Until then the entire integration is unavailable.
    private static MethodHandle toolSlotActive = null;
    private static MethodHandle toolSlotSelected = null;
    private static MethodHandle toolForIndex = null;
    private static MethodHandle toolScroll = null;
    private static MethodHandle flightSpeed = null;

    private HotbarScroll() {}

    /**
     * The slot to select after one wheel step.
     *
     * @param current  the selected slot
     * @param dir      the wheel step's sign as the game uses it (the next slot is {@code current - dir} in vanilla)
     * @param count    the number of hotbar slots
     * @param original the game's own step, through Axiom when it is installed
     */
    public static int next(int current, int dir, int count, IntSupplier original) {
        int clamped = Math.max(0, Math.min(count - 1, current - dir));
        if (!Tweaks.hotbarAxiomSlot() || !axiom()) return clamped;
        boolean active;
        try {
            active = (boolean) toolSlotActive.invokeExact();
            if (keepSelection(active, current, dir)) return current;
        } catch (Throwable failure) {
            return fallback(failure, clamped);
        }

        // Game and mod code can change the selection. Never catch or replay this step.
        int result = original.getAsInt();
        if (active) return result;
        if (current == count - 1 && dir < 0) return afterLastSlot(current, result);
        return result >= 0 && result < count ? result : clamped;
    }

    private static boolean keepSelection(boolean active, int current, int dir) throws Throwable {
        if (!active) {
            // Do not open the builder slot from the left.
            return current == 0 && dir > 0 && !(boolean) flightSpeed.invokeExact();
        }
        if (dir >= 0 || (boolean) flightSpeed.invokeExact()) return false;
        // A rightward step belongs to the active tool, without wrapping to slot 1.
        Object tool = toolForIndex.invoke((int) toolSlotSelected.invokeExact());
        if (tool != null) toolScroll.invoke(tool, dir);
        return true;
    }

    private static int afterLastSlot(int current, int result) {
        try {
            return (boolean) toolSlotActive.invokeExact() ? result : current;
        } catch (Throwable failure) {
            return fallback(failure, current);
        }
    }

    private static int fallback(Throwable failure, int slot) {
        // MethodHandle declares Throwable. Recover from broken optional APIs, never fatal JVM errors.
        if (failure instanceof Error error && !(error instanceof LinkageError) && !(error instanceof AssertionError)) {
            throw error;
        }
        LoggerFactory.getLogger("Convenience Tweaks").warn("Axiom could not scroll its builder tool slot", failure);
        return slot;
    }

    private static boolean axiom() {
        if (!looked) {
            looked = true;
            if (FabricLoader.getInstance().isModLoaded("axiom")) {
                try {
                    MethodHandles.Lookup l = MethodHandles.publicLookup();
                    Class<?> manager = Class.forName("com.moulberry.axiom.buildertools.BuilderToolManager");
                    Class<?> tool = Class.forName("com.moulberry.axiom.buildertools.BuilderTool");
                    Class<?> flight = Class.forName("com.moulberry.axiom.FlightSpeedAdjustment");
                    toolSlotSelected = l.findStatic(manager, "getToolSlotSelected", MethodType.methodType(int.class));
                    toolForIndex = l.findStatic(manager, "getToolForIndex", MethodType.methodType(tool, int.class));
                    toolScroll = l.findVirtual(tool, "scroll", MethodType.methodType(boolean.class, int.class));
                    flightSpeed = l.findStatic(flight, "isEnabled", MethodType.methodType(boolean.class));
                    toolSlotActive = l.findStatic(manager, "isToolSlotActive", MethodType.methodType(boolean.class));
                } catch (ReflectiveOperationException | LinkageError | SecurityException t) {
                    toolSlotActive = null;
                    LoggerFactory.getLogger("Convenience Tweaks").warn("Axiom found, but not its builder tool slot; the hotbar stops at slot 9", t);
                }
            }
        }
        return toolSlotActive != null;
    }
}
