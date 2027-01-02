package com.pocketfilter.client;

import com.pocketfilter.network.PickupFilterNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;

/** Whether the server has this player's filter switched off. Known from login, not only with the filter screen open. */
final class ClientPauseState {
    // Null until the server says so. Servers on 1.0.0 never do, because they can't switch the filter off.
    @Nullable
    private static Boolean paused;

    private ClientPauseState() {
    }

    static void update(@Nullable Boolean value) {
        paused = value;
    }

    static boolean isSupported() {
        return paused != null;
    }

    static boolean isPaused() {
        return Boolean.TRUE.equals(paused);
    }

    static void requestToggle() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        if (!isSupported()) {
            minecraft.player.displayClientMessage(Component.translatable("message.pocketfilter.server_outdated")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        PickupFilterNetwork.sendTogglePaused();
    }
}
