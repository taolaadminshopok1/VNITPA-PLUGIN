package com.vnitpa.tpa;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TpaStoreTest {
    @Test
    void enforcesSelfToggleDuplicateAndCooldown() {
        TpaStore store = new TpaStore();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        long t0 = 1_000L;

        assertEquals(TpaStore.SendStatus.SELF, store.canSend(a, a, t0, false));
        assertEquals(TpaStore.SendStatus.OK, store.canSend(a, b, t0, false));

        store.createRequest(a, b, TpaType.TPA, t0, 60_000L, 10_000L, false);
        assertEquals(TpaStore.SendStatus.COOLDOWN, store.canSend(a, UUID.randomUUID(), t0 + 1_000L, false));
        assertEquals(TpaStore.SendStatus.OK, store.canSend(a, UUID.randomUUID(), t0 + 1_000L, true));
        assertEquals(TpaStore.SendStatus.ALREADY_PENDING, store.canSend(a, b, t0 + 15_000L, false));

        assertFalse(store.toggleIncoming(b));
        assertEquals(TpaStore.SendStatus.TARGET_TOGGLED, store.canSend(UUID.randomUUID(), b, t0 + 15_000L, false));
        assertTrue(store.toggleIncoming(b));
    }

    @Test
    void expiresAndCancelsRequestsCleanly() {
        TpaStore store = new TpaStore();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        long t0 = 10_000L;

        TpaRequest req = store.createRequest(a, b, TpaType.TPAHERE, t0, 5_000L, 0L, false);
        assertEquals(b, req.mover());
        assertEquals(a, req.anchor());
        assertEquals(1, store.countPending());

        assertTrue(store.pruneExpired(t0 + 4_999L).isEmpty());
        List<TpaRequest> expired = store.pruneExpired(t0 + 5_000L);
        assertEquals(1, expired.size());
        assertEquals(0, store.countPending());

        store.createRequest(a, b, TpaType.TPA, t0 + 6_000L, 60_000L, 0L, false);
        assertNotNull(store.cancelLatestOutgoing(a, t0 + 7_000L));
        assertNull(store.popIncoming(b, a, t0 + 7_000L));
    }

    @Test
    void tracksPreviewCooldown() {
        TpaStore store = new TpaStore();
        UUID a = UUID.randomUUID();
        store.setPreviewCooldown(a, 1_000L, 5_000L);
        assertEquals(3_000L, store.remainingPreviewCooldownMs(a, 3_000L));
        assertEquals(0L, store.remainingPreviewCooldownMs(a, 6_000L));
    }
}
