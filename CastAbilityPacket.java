package com.example.arcaneascension.network;

import com.example.arcaneascension.ability.AbilityExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CastAbilityPacket {
    public CastAbilityPacket() {}
    public CastAbilityPacket(FriendlyByteBuf buf) {}
    public void encode(FriendlyByteBuf buf) {}
    public static CastAbilityPacket decode(FriendlyByteBuf buf) { return new CastAbilityPacket(buf); }

    public static void handle(CastAbilityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender != null) {
                AbilityExecutor.executeSelected(sender);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
