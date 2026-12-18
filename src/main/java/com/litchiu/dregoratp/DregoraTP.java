package com.litchiu.dregoratp;

import com.litchiu.dregoratp.commands.CommandDregoraTP;
import com.litchiu.dregoratp.commands.CommandTPA;
import com.litchiu.dregoratp.commands.CommandTPAHere;
import com.litchiu.dregoratp.commands.CommandTPAccept;
import com.litchiu.dregoratp.commands.CommandTPCancel;
import com.litchiu.dregoratp.commands.CommandTPDeny;
import com.litchiu.dregoratp.config.ModConfig;
import com.litchiu.dregoratp.events.PlayerConnectionHandler;
import com.litchiu.dregoratp.events.ServerTickHandler;
import com.litchiu.dregoratp.manager.RequestManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/** acceptableRemoteVersions="*" lets clients without this mod join a server that has it. */
@Mod(modid = DregoraTP.MODID, name = DregoraTP.NAME, version = DregoraTP.VERSION,
        acceptableRemoteVersions = "*", acceptedMinecraftVersions = "[1.12.2]")
public class DregoraTP {
    public static final String MODID = "dregoratp";
    public static final String NAME = "DregoraTP";
    /** Keep in sync with mod_version in gradle.properties. */
    public static final String VERSION = "0.1.0";

    public static final Logger LOGGER = LogManager.getLogger(NAME);
    private static final RequestManager REQUESTS = new RequestManager();

    public static RequestManager requests() { return REQUESTS; }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.init(new File(event.getModConfigurationDirectory(), "dregoratp"));
        MinecraftForge.EVENT_BUS.register(new ServerTickHandler());
        MinecraftForge.EVENT_BUS.register(new PlayerConnectionHandler());
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        REQUESTS.clear();
        event.registerServerCommand(new CommandTPA());
        event.registerServerCommand(new CommandTPAHere());
        event.registerServerCommand(new CommandTPAccept());
        event.registerServerCommand(new CommandTPDeny());
        event.registerServerCommand(new CommandTPCancel());
        event.registerServerCommand(new CommandDregoraTP());
        LOGGER.info("DregoraTP {} commands registered.", VERSION);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        REQUESTS.clear();
    }
}
