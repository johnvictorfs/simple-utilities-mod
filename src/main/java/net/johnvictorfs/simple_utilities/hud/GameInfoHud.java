package net.johnvictorfs.simple_utilities.hud;

import me.shedaniel.autoconfig.AutoConfig;
import net.johnvictorfs.simple_utilities.config.SimpleUtilitiesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GameInfoHud {
    private static final EquipmentSlot[] EQUIPMENT = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.OFFHAND, EquipmentSlot.MAINHAND
    };
    private final Minecraft client;

    public GameInfoHud(Minecraft client) {
        this.client = client;
    }

    public void draw(GuiGraphicsExtractor graphics) {
        var config = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements;
        if (!config.toggleSimpleUtilitiesHUD || client.player == null || client.level == null
                || client.getDebugOverlay().showDebugScreen()) return;

        int color = HudValues.opaque(config.textColor);
        int top = 4;
        for (String line : getGameInfo(config)) {
            graphics.text(client.font, line, 4, top, color);
            top += client.font.lineHeight + 2;
        }
        if (config.toggleEquipmentStatus && !(client.gui.screen() instanceof ChatScreen)) {
            drawEquipment(graphics, color);
        }
        if (config.toggleSprintStatus && client.player.isSprinting()) {
            graphics.text(client.font, Component.translatable("text.hud.simple_utilities.sprinting"),
                    4, graphics.guiHeight() - client.font.lineHeight - 4, color);
        }
    }

    private void drawEquipment(GuiGraphicsExtractor graphics, int color) {
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : EQUIPMENT) {
            ItemStack item = client.player.getItemBySlot(slot);
            if (!item.isEmpty()) items.add(item);
        }
        int top = graphics.guiHeight() - 20 - items.size() * 18;
        for (ItemStack item : items) {
            graphics.item(item, 2, top);
            if (item.isDamageableItem()) {
                int remaining = item.getMaxDamage() - item.getDamageValue();
                graphics.text(client.font, remaining + "/" + item.getMaxDamage(), 22, top + 4,
                        HudValues.durabilityColor(remaining, item.getMaxDamage(), color));
            } else {
                int total = client.player.getInventory().countItem(item.getItem());
                if (total > 1) {
                    graphics.text(client.font, item.getCount() + " (" + total + ")", 22, top + 4, color);
                }
            }
            top += 18;
        }
    }

    List<String> getGameInfo(SimpleUtilitiesConfig.StatusElements config) {
        var player = client.player;
        List<String> lines = new ArrayList<>();
        if (config.toggleCoordinatesStatus || config.toggleDirectionStatus) {
            Direction facing = player.getDirection();
            String direction = Component.translatable("text.direction.simple_utilities." + facing.getSerializedName())
                    .getString() + " " + HudValues.directionOffset(facing.getStepX(), facing.getStepZ());
            String coordinates = HudValues.coordinates(player.getX(), player.getY(), player.getZ());
            lines.add(config.toggleCoordinatesStatus
                    ? coordinates + (config.toggleDirectionStatus ? " (" + direction + ")" : "") : direction);
        }
        if (config.toggleNetherCoordinateConversion) {
            if (client.level.dimension().equals(Level.OVERWORLD)) {
                lines.add("Nether: " + HudValues.convertedCoordinates(player.getX(), player.getZ(), 1.0 / 8));
            } else if (client.level.dimension().equals(Level.NETHER)) {
                lines.add("Overworld: " + HudValues.convertedCoordinates(player.getX(), player.getZ(), 8));
            }
        }
        if (config.toggleFpsStatus) lines.add(client.getFps() + " fps");
        if (config.togglePlayerSpeedStatus) {
            lines.add(String.format(Locale.ROOT, "%.2f m/s", HudValues.speed(player.getX() - player.xo, player.getZ() - player.zo)));
        }
        if (config.toggleLightLevelStatus) {
            lines.add("Light Level: " + client.level.getMaxLocalRawBrightness(player.blockPosition()));
        }
        if (config.toggleBiomeStatus) {
            client.level.getBiome(player.blockPosition()).unwrapKey().ifPresent(biome -> {
                var id = biome.identifier();
                String name = Component.translatable("biome." + id.getNamespace() + "." + id.getPath()).getString();
                lines.add(Component.translatable("text.hud.simple_utilities.biome", name).getString());
            });
        }
        if (config.toggleGameTimeStatus) lines.add(HudValues.parseTime(client.level.getOverworldClockTime()));
        if (config.togglePlayerName) lines.add(player.getName().getString());
        var server = client.getCurrentServer();
        if (config.toggleServerName) lines.add(server == null ? "Singleplayer" : server.name);
        if (config.toggleServerAddress) lines.add(server == null ? "N/A" : server.ip);
        return lines;
    }
}
