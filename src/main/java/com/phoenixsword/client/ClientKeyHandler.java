package com.phoenixsword.client;

import com.phoenixsword.network.PhoenixInfernoPacket;
import com.phoenixsword.network.PhoenixNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientKeyHandler {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ClientSetup.INFERNO_KEY == null || Minecraft.getInstance().player == null) return;

        while (ClientSetup.INFERNO_KEY.consumeClick()) {
            PhoenixNetwork.CHANNEL.sendToServer(new PhoenixInfernoPacket());
        }
    }
}
