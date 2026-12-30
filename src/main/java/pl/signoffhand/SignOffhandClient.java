package pl.signoffhand;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

public class SignOffhandClient implements ClientModInitializer {
    // blokuje wielokrotna zamiane przy przytrzymaniu klawisza
    private boolean held = false;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractSignEditScreen)) return;
            held = false;

            ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) -> {
                if (!event.hasControlDown() || !client.options.keySwapOffhand.matches(event)) {
                    return true;
                }
                if (!held && client.player != null && !client.player.isSpectator()) {
                    client.player.connection.send(new ServerboundPlayerActionPacket(
                            ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                            BlockPos.ZERO, Direction.DOWN));
                }
                held = true;
                return false;
            });

            ScreenKeyboardEvents.allowKeyRelease(screen).register((s, event) -> {
                if (client.options.keySwapOffhand.matches(event)) held = false;
                return true;
            });
        });
    }
}
