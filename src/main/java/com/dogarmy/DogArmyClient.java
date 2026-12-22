package com.dogarmy;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value = DogArmyMod.MODID, dist = Dist.CLIENT)
public class DogArmyClient {
    private static final String CAT = "key.categories.dogarmy";
    private static final KeyMapping SIT = new KeyMapping("key.dogarmy.sit", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CAT);
    private static final KeyMapping STAND = new KeyMapping("key.dogarmy.stand", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CAT);
    private static final KeyMapping ATTACK = new KeyMapping("key.dogarmy.attack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CAT);
    private static final KeyMapping RECALL = new KeyMapping("key.dogarmy.recall", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CAT);

    public DogArmyClient(IEventBus modBus) {
        modBus.addListener(this::registerKeys);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(SIT);
        event.register(STAND);
        event.register(ATTACK);
        event.register(RECALL);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        poll(SIT, DogCommand.SIT);
        poll(STAND, DogCommand.STAND);
        poll(ATTACK, DogCommand.ATTACK);
        poll(RECALL, DogCommand.RECALL);
    }

    private static void poll(KeyMapping key, DogCommand cmd) {
        while (key.consumeClick()) {
            PacketDistributor.sendToServer(new DogCommandPayload(cmd.ordinal()));
        }
    }
}
