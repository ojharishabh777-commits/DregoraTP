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
import java.util.UUID;

/** Shared lookup for /tpaccept and /tpdeny: [player] picks a request, no argument means the latest. */
public abstract class AbstractResponseCommand extends CommandBase {
    private final String name;

    protected AbstractResponseCommand(String name) { this.name = name; }

    /** Called with a valid, non-expired request that is still registered. */
    protected abstract void respond(MinecraftServer server, EntityPlayerMP receiver, TeleportRequest request);

    @Override public String getName() { return name; }
    @Override public String getUsage(ICommandSender sender) { return "/" + name + " [player]"; }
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
        UUID myId = me.getUniqueID();
        TeleportRequest req;

        if (args.length == 0) {
            req = rm.getLatestIncoming(myId);
            if (req == null) {
                MessageUtils.error(me, "You have no pending teleport requests.");
                return;
            }
        } else {
            EntityPlayerMP other = server.getPlayerList().getPlayerByUsername(args[0]);
            req = other == null ? null : rm.getIncoming(myId, other.getUniqueID());
            if (req == null) {
                MessageUtils.error(me, "You have no pending request from '" + args[0] + "'.");
                return;
            }
            if (req.isExpired(rm.getCurrentTick())) {
                rm.remove(req);
                MessageUtils.error(me, "That request has expired.");
                return;
            }
        }

        respond(server, me, req);
    }
}
