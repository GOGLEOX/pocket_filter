package com.pocketfilter.network;

import com.pocketfilter.data.PickupFilterPlayerData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class TogglePausedPacket {
    public TogglePausedPacket() {
    }

    public TogglePausedPacket(FriendlyByteBuf buffer) {
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            boolean paused = !PickupFilterPlayerData.isPaused(player);
            PickupFilterPlayerData.setPaused(player, paused);
            PickupFilterNetwork.syncTo(player);
            player.displayClientMessage(Component.translatable(paused ? "message.pocketfilter.off" : "message.pocketfilter.on")
                    .withStyle(ChatFormatting.YELLOW), true);
        });
        context.setPacketHandled(true);
    }
}
