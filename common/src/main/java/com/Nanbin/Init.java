package com.Nanbin;

import com.Nanbin.NanbinContent;
import com.Nanbin.Registry.NanbinRegistry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class Init {
    public static final String MOD_ID = "nanbin";
    public static final Logger LOGGER = LoggerFactory.getLogger("Neo Nanbin");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        NanbinRegistry.registerSound(TICKET);
        NanbinRegistry.registerSound(TICKET_ERROR);
        NanbinContent.register();
        com.Nanbin.Registry.RegBlock.StationContent.register();
        com.Nanbin.Registry.RegBlock.TallFence.FenceContent.register();
        com.Nanbin.Registry.RegBlock.TicketContent.register();
        com.Nanbin.Registry.RegBlock.Escalator.FacilityContent.register();
        com.Nanbin.Registry.RegBlock.CabDoor.DoorContent.register();
        com.Nanbin.Registry.RegBlock.NameContent.register();
        com.Nanbin.Registry.RegBlock.SignContent.register();
        com.Nanbin.Registry.RegBlock.BusContent.register();
    }

    public static final SoundEvent TICKET = SoundEvent.createVariableRangeEvent(id("crt_ticket"));
    public static final SoundEvent TICKET_ERROR = SoundEvent.createVariableRangeEvent(id("crt_ticket_error"));
}
