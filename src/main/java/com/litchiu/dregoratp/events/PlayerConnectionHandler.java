package com.litchiu.dregoratp.events;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.List;
import java.util.UUID;

/** Cancels all of a player's requests when they disconnect. */
public class PlayerConnectionHandler {

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;

        UUID id = event.player.getUniqueID();
        String name = event.player.getName();
        List<TeleportRequest> removed = DregoraTP.requests().removeAllInvolving(id);
        if (removed.isEmpty()) return;

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        for (TeleportRequest r : removed) {
            UUID otherId = r.getSender().equals(id) ? r.getReceiver() : r.getSender();
            EntityPlayerMP other = server.getPlayerList().getPlayerByUUID(otherId);
            if (other != null) {
                MessageUtils.info(other, name + " disconnected. The teleport request was cancelled.");
            }
        }
    }
}
