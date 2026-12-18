package com.litchiu.dregoratp.util;

import com.litchiu.dregoratp.request.RequestType;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;

public final class MessageUtils {
    private MessageUtils() {}

    private static ITextComponent prefix() {
        ITextComponent p = new TextComponentString("[DregoraTP] ");
        p.getStyle().setColor(TextFormatting.GOLD);
        return p;
    }

    public static void send(ICommandSender to, TextFormatting color, String msg) {
        ITextComponent body = new TextComponentString(msg);
        body.getStyle().setColor(color);
        to.sendMessage(prefix().appendSibling(body));
    }

    public static void info(ICommandSender to, String msg)    { send(to, TextFormatting.YELLOW, msg); }
    public static void success(ICommandSender to, String msg) { send(to, TextFormatting.GREEN, msg); }
    public static void error(ICommandSender to, String msg)   { send(to, TextFormatting.RED, msg); }
    public static void note(ICommandSender to, String msg)    { send(to, TextFormatting.GRAY, msg); }

    /** "X wants to teleport to you" plus clickable [ACCEPT] [DENY] and a typed-command fallback. */
    public static void requestReceived(EntityPlayerMP to, String fromName, RequestType type, int seconds) {
        info(to, type == RequestType.TPA
                ? fromName + " wants to teleport to you."
                : fromName + " wants you to teleport to them.");

        ITextComponent buttons = new TextComponentString("");
        buttons.appendSibling(button("[ACCEPT]", TextFormatting.GREEN, "/tpaccept " + fromName, "Click to accept"));
        buttons.appendSibling(new TextComponentString(" "));
        buttons.appendSibling(button("[DENY]", TextFormatting.RED, "/tpdeny " + fromName, "Click to deny"));
        to.sendMessage(buttons);

        note(to, "Request expires in " + seconds + " seconds. (/tpaccept " + fromName
                + " or /tpdeny " + fromName + ")");
    }

    private static ITextComponent button(String label, TextFormatting color, String command, String hover) {
        ITextComponent c = new TextComponentString(label);
        c.getStyle().setColor(color).setBold(true)
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponentString(hover)));
        return c;
    }
}
