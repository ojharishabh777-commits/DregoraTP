package com.litchiu.dregoratp.request;

import java.util.UUID;

/** Immutable teleport request. Players are identified by UUID only. */
public final class TeleportRequest {
    private final UUID sender;
    private final UUID receiver;
    private final RequestType type;
    private final long createdTick;
    private final long expiresAtTick;

    public TeleportRequest(UUID sender, UUID receiver, RequestType type, long createdTick, long expiresAtTick) {
        this.sender = sender;
        this.receiver = receiver;
        this.type = type;
        this.createdTick = createdTick;
        this.expiresAtTick = expiresAtTick;
    }

    public UUID getSender() { return sender; }
    public UUID getReceiver() { return receiver; }
    public RequestType getType() { return type; }
    public long getCreatedTick() { return createdTick; }

    public boolean isExpired(long nowTick) { return nowTick >= expiresAtTick; }

    public int secondsRemaining(long nowTick) {
        return (int) Math.max(0L, (expiresAtTick - nowTick + 19L) / 20L);
    }

    /** The player who actually gets moved when the request is accepted. */
    public UUID getMovingPlayer() { return type == RequestType.TPA ? sender : receiver; }

    /** The player the mover ends up next to. */
    public UUID getDestinationPlayer() { return type == RequestType.TPA ? receiver : sender; }
}
