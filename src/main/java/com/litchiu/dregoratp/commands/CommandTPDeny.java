package com.litchiu.dregoratp.commands;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class CommandTPDeny extends AbstractResponseCommand {
    public CommandTPDeny() { super("tpdeny"); }

    @Override
    protected void respond(MinecraftServer server, EntityPlayerMP receiver, TeleportRequest req) {
        DregoraTP.requests().remove(req);

        EntityPlayerMP sender = server.getPlayerList().getPlayerByUUID(req.getSender());
        String senderName = sender != null ? sender.getName() : "that player";
        MessageUtils.info(receiver, "You denied the request from " + senderName + ".");
        if (sender != null) {
            MessageUtils.error(sender, receiver.getName() + " denied your teleport request.");
        }
    }
}
