package com.mystic.etheriancodex;

import com.mystic.etheriancodex.commands.EtherianCommands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(EtherianCodex.MODID)
public class EtherianCodex {

    public static final String MODID = "etheriancodex";

    public EtherianCodex() {
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarting);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        EtherianCommands.register(event.getServer().getCommands().getDispatcher());
    }
}