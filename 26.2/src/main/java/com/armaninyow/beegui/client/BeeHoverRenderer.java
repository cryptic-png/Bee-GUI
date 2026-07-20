package com.armaninyow.beegui.client;

import com.armaninyow.beegui.BeeGUI;
import com.armaninyow.beegui.network.BeeGuiPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.bee.Bee;
import java.util.ArrayList;
import java.util.List;

public final class BeeHoverRenderer {
    public static final int WIDTH = 92, HEIGHT = 58;
    private static final Identifier CONTAINER = Identifier.fromNamespaceAndPath(BeeGUI.MOD_ID, "textures/gui/container.png");
    private static final Identifier HONEY_BG = Identifier.fromNamespaceAndPath(BeeGUI.MOD_ID, "textures/gui/honey_bar_background.png");
    private static final Identifier HONEY_FG = Identifier.fromNamespaceAndPath(BeeGUI.MOD_ID, "textures/gui/honey_bar_progress.png");
    private static final int[] HONEY_WIDTH = {0, 10, 19, 28, 37, 46};
    private static BeeGuiPacket.Payload cached;
    private static final List<Bee> entities = new ArrayList<>();
    private BeeHoverRenderer() {}

    public static void render(GuiGraphicsExtractor g, BeeGuiPacket.Payload data, float nx, float ny, int sw, int sh) {
        int left = Math.round(nx * (sw - WIDTH));
        int top = Math.round(ny * (sh - HEIGHT));
        renderAt(g, data, left, top);
    }

    public static void renderAt(GuiGraphicsExtractor g, BeeGuiPacket.Payload data, int left, int top) {
        var font = Minecraft.getInstance().font;
        updateEntities(data);
        g.blit(RenderPipelines.GUI_TEXTURED, CONTAINER, left, top, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        String title = data.isHive() ? "Beehive" : "Bee Nest";
        g.text(font, title, left + (WIDTH - font.width(title)) / 2, top + 6, 0xFF3F3F3F, false);
        for (int i = 0; i < Math.min(3, data.bees().size()); i++) {
            BeeGuiPacket.BeeInfo bee = data.bees().get(i);
            int x = left + 8 + i * 26;
            if (i < entities.size()) InventoryScreen.extractEntityInInventoryFollowsMouse(
                g, x, top + 17, x + 24, top + 41, 20, 0.1f, -1000, -1000, entities.get(i));
            int hp = Math.max(0, Math.min(18, Math.round(18 * bee.health() / Math.max(1, bee.maxHealth()))));
            if (hp < 18) {
                g.fill(x + 3, top + 38, x + 21, top + 40, 0xFF351010);
                g.fill(x + 3, top + 38, x + 3 + hp, top + 40, 0xFF20B020);
            }
        }
        int bx = left + 23, by = top + 46;
        g.blit(RenderPipelines.GUI_TEXTURED, HONEY_BG, bx, by, 0, 0, 46, 5, 46, 5);
        int progress = HONEY_WIDTH[Math.max(0, Math.min(5, data.honeyLevel()))];
        if (progress > 0) g.blit(RenderPipelines.GUI_TEXTURED, HONEY_FG, bx, by, 0, 0, progress, 5, 46, 5);
    }

    private static void updateEntities(BeeGuiPacket.Payload data) {
        if (data == cached) return;
        cached = data;
        entities.clear();
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        int id = -1;
        for (var info : data.bees()) {
            Bee bee = EntityTypes.BEE.create(level, EntitySpawnReason.LOAD);
            if (bee == null) continue;
            bee.setId(id--);
            if (info.isBaby()) bee.setAge(-24000);
            if (info.hasNectar()) bee.setHasNectar(true);
            entities.add(bee);
        }
    }

    public static BeeGuiPacket.Payload preview() {
        return new BeeGuiPacket.Payload(true, 3, java.util.List.of(
            new BeeGuiPacket.BeeInfo("Bee", true, false, 10, 10),
            new BeeGuiPacket.BeeInfo("Baby Bee", false, true, 7, 10)), net.minecraft.core.BlockPos.ZERO);
    }
}
