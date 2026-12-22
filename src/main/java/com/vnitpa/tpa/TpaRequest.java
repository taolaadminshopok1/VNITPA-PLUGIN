package com.vnitpa.tpa;

import java.util.UUID;

public record TpaRequest(
        UUID sender,
        UUID target,
        TpaType type,
        long createdAtMs,
        long expiresAtMs
) {
    public boolean isExpired(long nowMs) {
        return nowMs >= expiresAtMs;
    }

    public UUID mover() {
        return type == TpaType.TPA ? sender : target;
    }

    public UUID anchor() {
        return type == TpaType.TPA ? target : sender;
    }
}
