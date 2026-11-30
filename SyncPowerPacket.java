package com.example.arcaneascension.network;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.power.PowerType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPowerPacket {
    private final CompoundTag tag;

    public SyncPowerPacket(PlayerPowerCapability cap) {
        this.tag = cap.serializeNBT();
    }

    public SyncPowerPacket(FriendlyByteBuf buf) {
        this.tag = buf.readNbt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(tag);
    }

    public static SyncPowerPacket decode(FriendlyByteBuf buf) {
        return new SyncPowerPacket(buf);
    }

    public static void handle(SyncPowerPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && msg.tag != null) {
                PlayerPowerCapability.get(mc.player).ifPresent(cap -> cap.deserializeNBT(msg.tag));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
