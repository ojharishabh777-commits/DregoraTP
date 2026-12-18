package com.litchiu.dregoratp.events;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.manager.RequestManager;
import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;

/** Single central tick: advances request time and purges expired requests once per second. */
public class ServerTickHandler {

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        RequestManager rm = DregoraTP.requests();
        rm.advanceTick();
        if (rm.getCurrentTick() % 20L != 0L) return;

        List<TeleportRequest> expired = rm.removeExpired();
        if (expired.isEmpty()) return;

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        for (TeleportRequest r : expired) {
            EntityPlayerMP sender = server.getPlayerList().getPlayerByUUID(r.getSender());
            EntityPlayerMP receiver = server.getPlayerList().getPlayerByUUID(r.getReceiver());
            if (sender != null && receiver != null) {
                MessageUtils.info(sender, "Your teleport request to " + receiver.getName() + " expired.");
                MessageUtils.info(receiver, "The teleport request from " + sender.getName() + " expired.");
            }
        }
    }
}
