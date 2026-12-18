package com.litchiu.dregoratp.manager;

import com.litchiu.dregoratp.request.RequestType;
import com.litchiu.dregoratp.request.TeleportRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Registry of pending teleport requests. Knows nothing about Minecraft or about
 * how a teleport is executed. Server-thread only (not synchronized).
 *
 * Two indexes point at the same request objects:
 *   incoming: receiver -> (sender -> request)
 *   outgoing: sender   -> (receiver -> request)
 * At most one request exists per (sender, receiver) pair.
 */
public final class RequestManager {

    public enum Status { CREATED, SELF, DUPLICATE, TOO_MANY_OUTGOING, TOO_MANY_INCOMING }

    public static final class CreateResult {
        private final Status status;
        private final TeleportRequest request;

        CreateResult(Status status, TeleportRequest request) {
            this.status = status;
            this.request = request;
        }

        public Status getStatus() { return status; }
        /** Non-null only when status == CREATED. */
        public TeleportRequest getRequest() { return request; }
    }

    private final Map<UUID, LinkedHashMap<UUID, TeleportRequest>> incoming = new HashMap<>();
    private final Map<UUID, LinkedHashMap<UUID, TeleportRequest>> outgoing = new HashMap<>();
    private long currentTick;

    // ---- time (driven by the server tick handler) ----

    public long getCurrentTick() { return currentTick; }

    public void advanceTick() { currentTick++; }

    // ---- creation ----

    public CreateResult create(UUID sender, UUID receiver, RequestType type, int expirationSeconds, int maxPending) {
        if (sender.equals(receiver)) {
            return new CreateResult(Status.SELF, null);
        }

        TeleportRequest existing = getIncoming(receiver, sender);
        if (existing != null) {
            if (!existing.isExpired(currentTick)) {
                return new CreateResult(Status.DUPLICATE, null);
            }
            remove(existing); // stale leftover, replace it
        }

        if (countActive(outgoing.get(sender)) >= maxPending) {
            return new CreateResult(Status.TOO_MANY_OUTGOING, null);
        }
        if (countActive(incoming.get(receiver)) >= maxPending) {
            return new CreateResult(Status.TOO_MANY_INCOMING, null);
        }

        TeleportRequest req = new TeleportRequest(sender, receiver, type,
                currentTick, currentTick + expirationSeconds * 20L);
        index(incoming, receiver, sender, req);
        index(outgoing, sender, receiver, req);
        return new CreateResult(Status.CREATED, req);
    }

    // ---- lookup ----

    /** Raw lookup; may return an expired request (callers check isExpired). */
    public TeleportRequest getIncoming(UUID receiver, UUID sender) {
        LinkedHashMap<UUID, TeleportRequest> m = incoming.get(receiver);
        return m == null ? null : m.get(sender);
    }

    /** Most recently created, non-expired incoming request, or null. */
    public TeleportRequest getLatestIncoming(UUID receiver) {
        LinkedHashMap<UUID, TeleportRequest> m = incoming.get(receiver);
        TeleportRequest latest = null;
        if (m != null) {
            for (TeleportRequest r : m.values()) {
                if (!r.isExpired(currentTick)) latest = r;
            }
        }
        return latest;
    }

    /** Active incoming requests, oldest first. */
    public List<TeleportRequest> getIncomingList(UUID receiver) {
        return active(incoming.get(receiver));
    }

    /** Active outgoing requests, oldest first. */
    public List<TeleportRequest> getOutgoingList(UUID sender) {
        return active(outgoing.get(sender));
    }

    public List<TeleportRequest> getAllActive() {
        List<TeleportRequest> all = new ArrayList<>();
        for (LinkedHashMap<UUID, TeleportRequest> m : incoming.values()) {
            all.addAll(active(m));
        }
        return all;
    }

    // ---- removal ----

    public boolean remove(TeleportRequest r) {
        boolean a = removeFrom(incoming, r.getReceiver(), r.getSender(), r);
        boolean b = removeFrom(outgoing, r.getSender(), r.getReceiver(), r);
        return a || b;
    }

    /** Removes every request this player sent or received (disconnect, admin clear). */
    public List<TeleportRequest> removeAllInvolving(UUID player) {
        List<TeleportRequest> found = new ArrayList<>();
        LinkedHashMap<UUID, TeleportRequest> in = incoming.get(player);
        if (in != null) found.addAll(in.values());
        LinkedHashMap<UUID, TeleportRequest> out = outgoing.get(player);
        if (out != null) found.addAll(out.values());
        for (TeleportRequest r : found) remove(r);
        return found;
    }

    /** Periodic cleanup. Returns what was removed so callers can notify players. */
    public List<TeleportRequest> removeExpired() {
        List<TeleportRequest> expired = new ArrayList<>();
        for (LinkedHashMap<UUID, TeleportRequest> m : incoming.values()) {
            for (TeleportRequest r : m.values()) {
                if (r.isExpired(currentTick)) expired.add(r);
            }
        }
        for (TeleportRequest r : expired) remove(r);
        return expired;
    }

    public void clear() {
        incoming.clear();
        outgoing.clear();
    }

    // ---- helpers ----

    private int countActive(LinkedHashMap<UUID, TeleportRequest> m) {
        int n = 0;
        if (m != null) {
            for (TeleportRequest r : m.values()) {
                if (!r.isExpired(currentTick)) n++;
            }
        }
        return n;
    }

    private List<TeleportRequest> active(LinkedHashMap<UUID, TeleportRequest> m) {
        List<TeleportRequest> list = new ArrayList<>();
        if (m != null) {
            for (TeleportRequest r : m.values()) {
                if (!r.isExpired(currentTick)) list.add(r);
            }
        }
        return list;
    }

    private static void index(Map<UUID, LinkedHashMap<UUID, TeleportRequest>> idx,
                              UUID outer, UUID inner, TeleportRequest r) {
        LinkedHashMap<UUID, TeleportRequest> m = idx.get(outer);
        if (m == null) {
            m = new LinkedHashMap<>();
            idx.put(outer, m);
        }
        m.put(inner, r);
    }

    private static boolean removeFrom(Map<UUID, LinkedHashMap<UUID, TeleportRequest>> idx,
                                      UUID outer, UUID inner, TeleportRequest r) {
        LinkedHashMap<UUID, TeleportRequest> m = idx.get(outer);
        if (m == null || m.get(inner) != r) return false;
        m.remove(inner);
        if (m.isEmpty()) idx.remove(outer);
        return true;
    }
}
