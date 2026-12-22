package com.dogarmy;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(DogArmyMod.MODID)
public class DogArmyMod {
    public static final String MODID = "dogarmy";

    public DogArmyMod(IEventBus modBus) {
        modBus.addListener(this::registerPayloads);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(DogCommandPayload.TYPE, DogCommandPayload.CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> {
                    DogCommand cmd = DogCommand.byId(payload.command());
                    if (cmd != null && ctx.player() instanceof ServerPlayer sp) {
                        DogArmyLogic.execute(sp, cmd);
                    }
                }));
    }
}
