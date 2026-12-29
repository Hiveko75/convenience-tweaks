package io.github.hiveko.conveniencetweaks;

import io.github.hiveko.conveniencetweaks.ghast.GhastKeys;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GhastTest {
    private final GhastKeys keys = new GhastKeys();
    private final Object mount = new Object();

    @Test
    void descentAndDoubleTapDismountHaveSeparateWindows() {
        assertFalse(keys.sample(mount, true, false, false, false, 0));
        assertTrue(keys.active(mount));
        assertTrue(keys.descending());
        assertEquals(-2, keys.vertical(0,2,false,1));
        assertEquals(0, keys.vertical(1,2,true,1));
        for (int i = 0; i < 4; i++) assertFalse(keys.sample(mount,false,false,false,false,0));
        assertTrue(keys.sample(mount,true,false,false,false,0));
        assertFalse(keys.descending());
        for (int i = 0; i < 19; i++) assertTrue(keys.sample(mount,true,false,false,false,0));
        assertFalse(keys.sample(mount,true,false,false,false,0));
        assertTrue(keys.descending());
        keys.reset();
        assertFalse(keys.active(mount));
        assertFalse(keys.descending());
    }

    @Test
    void toggleSneakAlreadyDownOnMountIsNotAPress() {
        assertFalse(keys.sample(mount,true,true,false,false,0));
        assertFalse(keys.sample(mount,false,true,false,false,0));
        assertTrue(keys.sample(mount,true,true,false,false,0));
        assertFalse(keys.sample(new Object(),true,true,false,false,0));
        assertFalse(keys.active(mount));
    }

    @Test
    void doubleForwardBoostStopsWhenReleased() {
        keys.sample(mount,false,false,true,false,3);
        assertEquals(1, keys.longitudinalScale(1,4));
        keys.sample(mount,false,false,false,false,3);
        keys.sample(mount,false,false,true,false,3);
        assertEquals(4, keys.longitudinalScale(1,4));
        assertEquals(2, keys.longitudinalScale(-1,4));
        assertEquals(0.75, keys.vertical(0.25,1,true,1));
        keys.sample(mount,false,false,false,false,3);
        assertEquals(1, keys.longitudinalScale(1,4));
        keys.sample(mount,false,false,true,true,0);
        assertEquals(4, keys.longitudinalScale(1,4));
        assertEquals(1, keys.longitudinalScale(0,4));
    }
}
