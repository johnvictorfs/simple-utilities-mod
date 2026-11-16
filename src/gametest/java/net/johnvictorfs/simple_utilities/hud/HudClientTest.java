package net.johnvictorfs.simple_utilities.hud;

import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.input.KeyEvent;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.johnvictorfs.simple_utilities.config.ModMenuIntegration;
import net.johnvictorfs.simple_utilities.config.SimpleUtilitiesConfig;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import java.nio.file.Path;
import java.io.IOException;
import javax.imageio.ImageIO;

public class HudClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var server = world.getServer();
            var connection = world.getConnection();
            connection.waitForChunksRender();
            server.runCommand("gamemode creative @a");
            server.runCommand("fill -30 63 -30 30 63 30 minecraft:stone");
            context.runOnClient(client -> {
                var config = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements;
                config.toggleSimpleUtilitiesHUD = true;
                config.toggleNetherCoordinateConversion = true;
                config.togglePlayerSpeedStatus = true;
                config.toggleLightLevelStatus = true;
                config.togglePlayerName = true;
                config.toggleServerName = true;
                config.toggleServerAddress = true;
                client.player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
                client.player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                client.player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
                client.player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
                client.player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TORCH, 32));
                ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
                sword.setDamageValue(1500);
                client.player.setItemSlot(EquipmentSlot.MAINHAND, sword);
            });
            server.runCommand("tp @a -8.5 64 -16.5");
            server.runCommand("time set noon");
            context.waitTicks(10);
            Path visible = context.takeScreenshot("hud-all-features-overworld");
            assertColor(visible, 0xE0E0E0, true);
            assertColor(visible, 0xDB4F4F, true);
            context.runOnClient(client -> {
                var config = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements;
                var lines = new GameInfoHud(client).getGameInfo(config);
                if (lines.size() != 10 || !lines.getFirst().startsWith("-9, 64, -17")) {
                    throw new AssertionError("Unexpected full HUD data: " + lines);
                }
            });

            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitFor(client -> !AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements.toggleSimpleUtilitiesHUD);
            context.runOnClient(client -> {
                var holder = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class);
                holder.load();
                if (holder.getConfig().statusElements.toggleSimpleUtilitiesHUD) throw new AssertionError("HUD toggle was not saved");
            });
            assertColor(context.takeScreenshot("hud-toggle-off"), 0xE0E0E0, false);
            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitFor(client -> AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements.toggleSimpleUtilitiesHUD);

            context.getInput().pressKey(options -> options.keyToggleGui);
            assertColor(context.takeScreenshot("hud-f1-hidden"), 0xE0E0E0, false);
            context.getInput().pressKey(options -> options.keyToggleGui);
            context.getInput().pressKey(options -> options.keyDebugOverlay);
            assertColor(context.takeScreenshot("hud-f3-hidden"), 0xDB4F4F, false);
            context.getInput().pressKey(options -> options.keyDebugOverlay);

            context.getInput().holdKey(options -> options.keyUp);
            context.getInput().holdKey(options -> options.keySprint);
            context.waitTicks(10);
            context.takeScreenshot("hud-sprinting");
            context.getInput().releaseKey(options -> options.keySprint);
            context.getInput().releaseKey(options -> options.keyUp);

            context.getInput().pressKey(options -> options.keyChat);
            context.waitForScreen(ChatScreen.class);
            assertColor(context.takeScreenshot("hud-chat-equipment-hidden"), 0xDB4F4F, false);
            context.setScreen(() -> null);

            context.setScreen(() -> new ModMenuIntegration().getModConfigScreenFactory().create(null));
            context.takeScreenshot("hud-settings");
            context.runOnClient(client -> {
                var screen = (ClothConfigScreen) client.gui.screen();
                var entry = screen.getCategorizedEntries().values().stream().flatMap(java.util.Collection::stream)
                        .filter(e -> e instanceof BooleanListEntry).findFirst().orElseThrow();
                var button = (AbstractButton) entry.children().getFirst();
                button.onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
            });
            context.waitTick();
            context.clickScreenButton("text.cloth-config.save_and_done");
            context.runOnClient(client -> {
                var holder = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class);
                holder.load();
                if (holder.getConfig().statusElements.toggleSimpleUtilitiesHUD) throw new AssertionError("Settings screen did not save HUD=false");
                holder.getConfig().statusElements.toggleSimpleUtilitiesHUD = true;
                holder.save();
            });
            context.waitTicks(2);

            server.runCommand("execute in minecraft:the_nether run tp @a -8 70 -16");
            context.waitFor(client -> client.level != null && client.level.dimension().equals(Level.NETHER));
            connection.waitForChunksRender();
            context.takeScreenshot("hud-nether-conversion");
            assertConversion(context, "Overworld:");
            server.runCommand("execute in minecraft:the_end run tp @a 0 80 0");
            context.waitFor(client -> client.level != null && client.level.dimension().equals(Level.END));
            connection.waitForChunksRender();
            context.takeScreenshot("hud-end-no-conversion");
            assertConversion(context, null);
        }
        context.takeScreenshot("hud-disconnected");
        var properties = new java.util.Properties();
        properties.setProperty("server-ip", "127.0.0.1");
        properties.setProperty("online-mode", "false");
        try (var server = context.worldBuilder().createServer(properties);
             var connection = server.connect()) {
            connection.waitForChunksRender();
            context.runOnClient(client -> {
                if (client.getCurrentServer() == null) throw new AssertionError("Missing multiplayer server");
                var config = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements;
                var lines = new GameInfoHud(client).getGameInfo(config);
                if (!lines.contains(client.getCurrentServer().name) || !lines.contains(client.getCurrentServer().ip)) {
                    throw new AssertionError("Missing server name/address: " + lines);
                }
            });
            context.takeScreenshot("hud-multiplayer");
        }
    }

    private static void assertConversion(ClientGameTestContext context, String prefix) {
        context.runOnClient(client -> {
            var config = AutoConfig.getConfigHolder(SimpleUtilitiesConfig.class).getConfig().statusElements;
            var lines = new GameInfoHud(client).getGameInfo(config);
            boolean conversion = lines.stream().anyMatch(line -> line.startsWith("Nether:") || line.startsWith("Overworld:"));
            if (prefix == null ? conversion : lines.stream().noneMatch(line -> line.startsWith(prefix))) {
                throw new AssertionError("Wrong dimension conversion: " + lines);
            }
        });
    }

    private static void assertColor(Path screenshot, int color, boolean present) {
        try {
            var image = ImageIO.read(screenshot.toFile());
            int pixels = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth() / 2; x++) {
                    if ((image.getRGB(x, y) & 0xFFFFFF) == color) pixels++;
                }
            }
            if (present ? pixels < 30 : pixels != 0) {
                throw new AssertionError("Unexpected HUD pixels in " + screenshot + ": " + pixels);
            }
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }
}
