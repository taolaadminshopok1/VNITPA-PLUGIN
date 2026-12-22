package com.vnitpa.tpa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pure testable state store for TPA requests, expiry, cooldowns, and incoming toggles.
 */
public final class TpaStore {
    public enum SendStatus {
        OK,
        SELF,
        TARGET_TOGGLED,
        COOLDOWN,
        ALREADY_PENDING
    }

    private final Map<UUID, List<TpaRequest>> incomingByTarget = new HashMap<>();
    private final Map<UUID, Long> cooldownUntilMs = new HashMap<>();
    private final Map<UUID, Long> previewCooldownUntilMs = new HashMap<>();
    private final Set<UUID> toggledOff = new HashSet<>();

    public SendStatus canSend(UUID sender, UUID target, long nowMs, boolean bypassCooldown) {
        if (sender.equals(target)) {
            return SendStatus.SELF;
        }
        if (toggledOff.contains(target)) {
            return SendStatus.TARGET_TOGGLED;
        }
        if (!bypassCooldown && remainingCooldownMs(sender, nowMs) > 0L) {
            return SendStatus.COOLDOWN;
        }
        List<TpaRequest> incoming = incomingByTarget.get(target);
        if (incoming != null) {
            for (TpaRequest req : incoming) {
                if (req.sender().equals(sender) && !req.isExpired(nowMs)) {
                    return SendStatus.ALREADY_PENDING;
                }
            }
        }
        return SendStatus.OK;
    }

    public TpaRequest createRequest(
            UUID sender,
            UUID target,
            TpaType type,
            long nowMs,
            long expireMs,
            long cooldownMs,
            boolean bypassCooldown
    ) {
        pruneExpired(nowMs);
        TpaRequest req = new TpaRequest(sender, target, type, nowMs, nowMs + expireMs);
        incomingByTarget.computeIfAbsent(target, ignored -> new ArrayList<>()).add(req);
        if (!bypassCooldown && cooldownMs > 0L) {
            cooldownUntilMs.put(sender, nowMs + cooldownMs);
        }
        return req;
    }

    public TpaRequest popIncoming(UUID target, UUID preferredSender, long nowMs) {
        List<TpaRequest> list = incomingByTarget.get(target);
        if (list == null || list.isEmpty()) {
            return null;
        }
        list.removeIf(r -> r.isExpired(nowMs));
        if (list.isEmpty()) {
            incomingByTarget.remove(target);
            return null;
        }
        if (preferredSender != null) {
            for (int i = list.size() - 1; i >= 0; i--) {
                TpaRequest req = list.get(i);
                if (req.sender().equals(preferredSender)) {
                    list.remove(i);
                    if (list.isEmpty()) {
                        incomingByTarget.remove(target);
                    }
                    return req;
                }
            }
            return null;
        }
        TpaRequest latest = list.remove(list.size() - 1);
        if (list.isEmpty()) {
            incomingByTarget.remove(target);
        }
        return latest;
    }

    public TpaRequest cancelLatestOutgoing(UUID sender, long nowMs) {
        TpaRequest best = null;
        UUID bestTarget = null;
        for (Map.Entry<UUID, List<TpaRequest>> entry : incomingByTarget.entrySet()) {
            List<TpaRequest> list = entry.getValue();
            list.removeIf(r -> r.isExpired(nowMs));
            for (TpaRequest req : list) {
                if (req.sender().equals(sender) && (best == null || req.createdAtMs() >= best.createdAtMs())) {
                    best = req;
                    bestTarget = entry.getKey();
                }
            }
        }
        if (best == null || bestTarget == null) {
            return null;
        }
        List<TpaRequest> list = incomingByTarget.get(bestTarget);
        if (list != null) {
            list.remove(best);
            if (list.isEmpty()) {
                incomingByTarget.remove(bestTarget);
            }
        }
        return best;
    }

    public List<TpaRequest> pruneExpired(long nowMs) {
        List<TpaRequest> expired = null;
        Iterator<Map.Entry<UUID, List<TpaRequest>>> mapIt = incomingByTarget.entrySet().iterator();
        while (mapIt.hasNext()) {
            List<TpaRequest> list = mapIt.next().getValue();
            Iterator<TpaRequest> listIt = list.iterator();
            while (listIt.hasNext()) {
                TpaRequest req = listIt.next();
                if (req.isExpired(nowMs)) {
                    if (expired == null) {
                        expired = new ArrayList<>();
                    }
                    expired.add(req);
                    listIt.remove();
                }
            }
            if (list.isEmpty()) {
                mapIt.remove();
            }
        }
        return expired == null ? Collections.emptyList() : expired;
    }

    public List<TpaRequest> removeAllFor(UUID player) {
        List<TpaRequest> removed = new ArrayList<>();
        List<TpaRequest> incoming = incomingByTarget.remove(player);
        if (incoming != null) {
            removed.addAll(incoming);
        }
        Iterator<Map.Entry<UUID, List<TpaRequest>>> mapIt = incomingByTarget.entrySet().iterator();
        while (mapIt.hasNext()) {
            List<TpaRequest> list = mapIt.next().getValue();
            Iterator<TpaRequest> it = list.iterator();
            while (it.hasNext()) {
                TpaRequest req = it.next();
                if (req.sender().equals(player)) {
                    removed.add(req);
                    it.remove();
                }
            }
            if (list.isEmpty()) {
                mapIt.remove();
            }
        }
        return removed;
    }

    public long remainingCooldownMs(UUID sender, long nowMs) {
        Long until = cooldownUntilMs.get(sender);
        if (until == null) {
            return 0L;
        }
        long left = until - nowMs;
        if (left <= 0L) {
            cooldownUntilMs.remove(sender);
            return 0L;
        }
        return left;
    }

    public long remainingPreviewCooldownMs(UUID player, long nowMs) {
        Long until = previewCooldownUntilMs.get(player);
        if (until == null) {
            return 0L;
        }
        long left = until - nowMs;
        if (left <= 0L) {
            previewCooldownUntilMs.remove(player);
            return 0L;
        }
        return left;
    }

    public void setPreviewCooldown(UUID player, long nowMs, long cooldownMs) {
        if (cooldownMs > 0L) {
            previewCooldownUntilMs.put(player, nowMs + cooldownMs);
        }
    }

    public boolean toggleIncoming(UUID player) {
        if (toggledOff.remove(player)) {
            return true;
        }
        toggledOff.add(player);
        return false;
    }

    public boolean isAccepting(UUID player) {
        return !toggledOff.contains(player);
    }

    public int countPending() {
        int total = 0;
        for (List<TpaRequest> list : incomingByTarget.values()) {
            total += list.size();
        }
        return total;
    }

    public void clearPlayerTransient(UUID player) {
        removeAllFor(player);
    }
}
