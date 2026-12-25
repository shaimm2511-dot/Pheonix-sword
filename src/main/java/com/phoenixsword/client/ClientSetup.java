package com.phoenixsword.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

public class ClientSetup {
    public static KeyBinding INFERNO_KEY;

    public static void init() {
        INFERNO_KEY = new KeyBinding(
                "key.phoenixsword.inferno",
                GLFW.GLFW_KEY_R,
                "key.categories.phoenixsword"
        );
        ClientRegistry.registerKeyBinding(INFERNO_KEY);
        MinecraftForge.EVENT_BUS.register(new ClientKeyHandler());
    }
}
