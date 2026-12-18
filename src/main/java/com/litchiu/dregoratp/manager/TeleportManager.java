package com.litchiu.dregoratp.manager;

import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;

/**
 * Executes an accepted request. M3 version: immediate, same-dimension teleport.
 * Countdown (M6) and safe-location checks (M7) plug in here, before the move.
 */
public final class TeleportManager {
    private TeleportManager() {}

    /** Returns true if the teleport happened. Tells both players why if it did not. */
    public static boolean execute(MinecraftServer server, TeleportRequest req) {
        PlayerList list = server.getPlayerList();
        EntityPlayerMP mover = list.getPlayerByUUID(req.getMovingPlayer());
        EntityPlayerMP dest = list.getPlayerByUUID(req.getDestinationPlayer());

        if (mover == null || dest == null) {
            String msg = "Teleport cancelled: the other player is no longer online.";
            if (mover != null) MessageUtils.error(mover, msg);
            if (dest != null) MessageUtils.error(dest, msg);
            return false;
        }

        if (mover.dimension != dest.dimension) {
            String msg = "Teleport cancelled: cross-dimension teleporting is not allowed.";
            MessageUtils.error(mover, msg);
            MessageUtils.error(dest, msg);
            return false;
        }

        mover.dismountRidingEntity();
        mover.fallDistance = 0.0F;
        mover.connection.setPlayerLocation(dest.posX, dest.posY, dest.posZ, mover.rotationYaw, mover.rotationPitch);

        MessageUtils.success(mover, "Teleported to " + (mover == dest ? "yourself" : dest.getName()) + ".");
        MessageUtils.success(dest, mover.getName() + " teleported to you.");
        return true;
    }
}
