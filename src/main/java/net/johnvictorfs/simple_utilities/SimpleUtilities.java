package net.johnvictorfs.simple_utilities;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.johnvictorfs.simple_utilities.config.SimpleUtilitiesConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.johnvictorfs.simple_utilities.hud.GameInfoHud;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class SimpleUtilities implements ClientModInitializer {
    private ConfigHolder<SimpleUtilitiesConfig> configHolder;

    @Override
    public void onInitializeClient() {
        this.configHolder = AutoConfig.register(SimpleUtilitiesConfig.class, Toml4jConfigSerializer::new);

        this.registerKeybindings();
        GameInfoHud hud = new GameInfoHud(Minecraft.getInstance());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("simple_utilities", "info"),
                (graphics, deltaTracker) -> hud.draw(graphics));
    }

    void registerKeybindings() {
        KeyMapping toggleHudKey = new KeyMapping(
                "key.simple_utilities.toggle_hud",
                InputConstants.KEY_K,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("simple_utilities", "hud"))
        );

        KeyMapping toggleHudKeybinding = KeyMappingHelper.registerKeyMapping(toggleHudKey);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            if (toggleHudKeybinding.consumeClick()) {
                SimpleUtilitiesConfig config = this.configHolder.getConfig();

                String chatMessage = "key.simple_utilities.toggle_hud.chat_message.on";
                if (config.statusElements.toggleSimpleUtilitiesHUD) {
                    chatMessage = "key.simple_utilities.toggle_hud.chat_message.off";
                }

                client.player.sendOverlayMessage(Component.translatable(chatMessage));
                config.statusElements.toggleSimpleUtilitiesHUD = !config.statusElements.toggleSimpleUtilitiesHUD;
                AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).save();
            }
        });
    }
}
