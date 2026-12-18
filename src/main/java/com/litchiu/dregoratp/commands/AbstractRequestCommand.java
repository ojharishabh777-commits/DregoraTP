package com.litchiu.dregoratp.commands;

import com.litchiu.dregoratp.DregoraTP;
import com.litchiu.dregoratp.config.ModConfig;
import com.litchiu.dregoratp.manager.RequestManager;
import com.litchiu.dregoratp.request.RequestType;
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

/** Shared logic for /tpa and /tpahere. */
public abstract class AbstractRequestCommand extends CommandBase {
    private final String name;
    private final RequestType type;

    protected AbstractRequestCommand(String name, RequestType type) {
        this.name = name;
        this.type = type;
    }

    @Override public String getName() { return name; }
    @Override public String getUsage(ICommandSender sender) { return "/" + name + " <player>"; }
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
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (args.length != 1) throw new WrongUsageException(getUsage(sender));

        if (!ModConfig.enabled) {
            MessageUtils.error(player, "Teleport requests are currently disabled.");
            return;
        }

        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(args[0]);
        if (target == null) {
            MessageUtils.error(player, "Player '" + args[0] + "' is not online.");
            return;
        }

        RequestManager rm = DregoraTP.requests();
        RequestManager.CreateResult result = rm.create(player.getUniqueID(), target.getUniqueID(),
                type, ModConfig.requestExpiration, ModConfig.maxPendingRequests);

        switch (result.getStatus()) {
            case CREATED:
                MessageUtils.success(player, "Request sent to " + target.getName() + ".");
                MessageUtils.note(player, "Expires in " + ModConfig.requestExpiration
                        + " seconds. Use /tpcancel to cancel.");
                MessageUtils.requestReceived(target, player.getName(), type, ModConfig.requestExpiration);
                break;
            case SELF:
                MessageUtils.error(player, "You cannot send a teleport request to yourself.");
                break;
            case DUPLICATE:
                MessageUtils.error(player, "You already have a pending request to " + target.getName() + ".");
                break;
            case TOO_MANY_OUTGOING:
                MessageUtils.error(player, "You have too many pending requests. Wait for them to expire or use /tpcancel.");
                break;
            case TOO_MANY_INCOMING:
                MessageUtils.error(player, target.getName() + " has too many pending requests. Try again later.");
                break;
        }
    }
}
