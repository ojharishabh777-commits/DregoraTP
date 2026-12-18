package com.litchiu.dregoratp.commands;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.manager.TeleportManager;
import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class CommandTPAccept extends AbstractResponseCommand {
    public CommandTPAccept() { super("tpaccept"); }

    @Override
    protected void respond(MinecraftServer server, EntityPlayerMP receiver, TeleportRequest req) {
        // Remove first so a request can never be accepted twice.
        DregoraTP.requests().remove(req);

        EntityPlayerMP sender = server.getPlayerList().getPlayerByUUID(req.getSender());
        if (sender == null) {
            MessageUtils.error(receiver, "That player is no longer online.");
            return;
        }

        MessageUtils.success(receiver, "You accepted the request from " + sender.getName() + ".");
        MessageUtils.success(sender, receiver.getName() + " accepted your teleport request.");
        TeleportManager.execute(server, req);
    }
}
