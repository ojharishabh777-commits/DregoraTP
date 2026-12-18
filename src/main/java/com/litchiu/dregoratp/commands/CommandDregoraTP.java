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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** /dregoratp help|info|version (everyone), requests|clear <player> (OP). reload and tp arrive in M9. */
public class CommandDregoraTP extends CommandBase {
    @Override public String getName() { return "dregoratp"; }
    @Override public String getUsage(ICommandSender sender) { return "/dregoratp <help|info|version|requests|clear>"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "help", "info", "version", "requests", "clear");
        }
        if (args.length == 2 && "clear".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.<String>emptyList();
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase();
        switch (sub) {
            case "help":
                MessageUtils.info(sender, "Commands: /tpa <player>, /tpahere <player>, /tpaccept [player], /tpdeny [player], /tpcancel [player]");
                if (sender.canUseCommand(2, getName())) {
                    MessageUtils.note(sender, "Admin: /dregoratp requests, /dregoratp clear <player>");
                }
                break;
            case "info":
                MessageUtils.info(sender, "DregoraTP " + DregoraTP.VERSION + " by Litchiu. Server-side teleport requests for Forge 1.12.2.");
                break;
            case "version":
                MessageUtils.info(sender, "DregoraTP " + DregoraTP.VERSION);
                break;
            case "requests":
                requireOp(sender);
                listRequests(server, sender);
                break;
            case "clear":
                requireOp(sender);
                if (args.length != 2) throw new WrongUsageException("/dregoratp clear <player>");
                clear(server, sender, args[1]);
                break;
            default:
                throw new WrongUsageException(getUsage(sender));
        }
    }

    private void requireOp(ICommandSender sender) throws CommandException {
        if (!sender.canUseCommand(2, getName())) {
            throw new net.minecraft.command.CommandException("commands.generic.permission");
        }
    }

    private void listRequests(MinecraftServer server, ICommandSender sender) {
        RequestManager rm = DregoraTP.requests();
        List<TeleportRequest> all = rm.getAllActive();
        if (all.isEmpty()) {
            MessageUtils.info(sender, "No active teleport requests.");
            return;
        }
        MessageUtils.info(sender, all.size() + " active request(s):");
        for (TeleportRequest r : all) {
            MessageUtils.note(sender, nameOf(server, r.getSender()) + " -> " + nameOf(server, r.getReceiver())
                    + " (" + r.getType() + ", " + r.secondsRemaining(rm.getCurrentTick()) + "s left)");
        }
    }

    private void clear(MinecraftServer server, ICommandSender sender, String name) {
        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(name);
        if (target == null) {
            MessageUtils.error(sender, "Player '" + name + "' is not online.");
            return;
        }
        int n = DregoraTP.requests().removeAllInvolving(target.getUniqueID()).size();
        MessageUtils.success(sender, "Cleared " + n + " request(s) involving " + target.getName() + ".");
    }

    private static String nameOf(MinecraftServer server, UUID id) {
        EntityPlayerMP p = server.getPlayerList().getPlayerByUUID(id);
        return p != null ? p.getName() : id.toString();
    }
}
