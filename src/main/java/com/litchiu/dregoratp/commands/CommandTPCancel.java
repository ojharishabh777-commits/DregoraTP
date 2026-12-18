package com.litchiu.dregoratp.commands;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.manager.RequestManager;
import com.litchiu.dregoratp.request.TeleportRequest;
import com.litchiu.dregoratp.util.MessageUtils;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /tpcancel cancels all your outgoing requests; /tpcancel <player> cancels just that one. */
public class CommandTPCancel extends CommandBase {
    @Override public String getName() { return "tpcancel"; }
    @Override public String getUsage(ICommandSender sender) { return "/tpcancel [player]"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        return args.length == 1
                ? getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames())
                : Collections.<String>emptyList();
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP me = getCommandSenderAsPlayer(sender);
        if (args.length > 1) throw new WrongUsageException(getUsage(sender));

        RequestManager rm = DregoraTP.requests();
        List<TeleportRequest> targets = rm.getOutgoingList(me.getUniqueID());

        if (args.length == 1) {
            EntityPlayerMP other = server.getPlayerList().getPlayerByUsername(args[0]);
            TeleportRequest req = null;
            if (other != null) {
                for (TeleportRequest r : targets) {
                    if (r.getReceiver().equals(other.getUniqueID())) req = r;
                }
            }
            if (req == null) {
                MessageUtils.error(me, "You have no pending request to '" + args[0] + "'.");
                return;
            }
            targets = Collections.singletonList(req);
        }

        if (targets.isEmpty()) {
            MessageUtils.error(me, "You have no outgoing teleport requests.");
            return;
        }

        for (TeleportRequest r : targets) {
            rm.remove(r);
            EntityPlayerMP receiver = server.getPlayerList().getPlayerByUUID(r.getReceiver());
            if (receiver != null) {
                MessageUtils.info(receiver, me.getName() + " cancelled their teleport request.");
            }
        }
        MessageUtils.success(me, "Cancelled " + targets.size() + " teleport request" + (targets.size() == 1 ? "." : "s."));
    }
}
