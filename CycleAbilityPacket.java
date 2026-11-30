package com.example.arcaneascension.network;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CycleAbilityPacket {
    private final int delta;

    public CycleAbilityPacket(int delta) { this.delta = delta; }
    public CycleAbilityPacket(FriendlyByteBuf buf) { this.delta = buf.readInt(); }
    public void encode(FriendlyByteBuf buf) { buf.writeInt(delta); }
    public static CycleAbilityPacket decode(FriendlyByteBuf buf) { return new CycleAbilityPacket(buf); }

    public static void handle(CycleAbilityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender != null) {
                PlayerPowerCapability.get(sender).ifPresent(cap -> {
                    cap.cycleAbility(msg.delta);
                    cap.syncToClient(sender);
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
