package com.phoenixsword.network;

import com.phoenixsword.PhoenixSwordMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class PhoenixNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static SimpleChannel CHANNEL;

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(PhoenixSwordMod.MOD_ID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );
        CHANNEL.registerMessage(
                0,
                PhoenixInfernoPacket.class,
                PhoenixInfernoPacket::encode,
                PhoenixInfernoPacket::decode,
                PhoenixInfernoPacket::handle
        );
    }
}
