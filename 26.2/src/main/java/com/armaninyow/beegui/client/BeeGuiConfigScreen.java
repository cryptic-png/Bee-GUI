package com.armaninyow.beegui.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class BeeGuiConfigScreen extends Screen {
    private final Screen parent;
    private boolean dragging;
    private double offsetX, offsetY;
    public BeeGuiConfigScreen(Screen parent) { super(Component.literal("Bee GUI Hover Position")); this.parent = parent; }
    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width / 2 - 50, height - 30, 100, 20).build());
    }
    private int left() { return Math.round(BeeGuiConfig.x() * (width - BeeHoverRenderer.WIDTH)); }
    private int top() { return Math.round(BeeGuiConfig.y() * (height - BeeHoverRenderer.HEIGHT)); }
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (e.x() >= left() && e.x() < left() + BeeHoverRenderer.WIDTH && e.y() >= top() && e.y() < top() + BeeHoverRenderer.HEIGHT) {
            dragging = true; offsetX = e.x() - left(); offsetY = e.y() - top(); return true;
        }
        return super.mouseClicked(e, twice);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (!dragging) return super.mouseDragged(e, dx, dy);
        BeeGuiConfig.set((float)(e.x() - offsetX) / Math.max(1, width - BeeHoverRenderer.WIDTH), (float)(e.y() - offsetY) / Math.max(1, height - BeeHoverRenderer.HEIGHT));
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) { dragging = false; return super.mouseReleased(e); }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, (width - font.width(title)) / 2, 12, 0xFFFFFFFF, true);
        g.text(font, "Drag the preview to position the hover overlay", (width - font.width("Drag the preview to position the hover overlay")) / 2, 28, 0xFFCCCCCC, true);
        BeeHoverRenderer.renderAt(g, BeeHoverRenderer.preview(), left(), top());
        if (mouseX >= left() && mouseX < left() + BeeHoverRenderer.WIDTH && mouseY >= top() && mouseY < top() + BeeHoverRenderer.HEIGHT) g.requestCursor(CursorTypes.RESIZE_ALL);
    }
    @Override public void onClose() { BeeGuiConfig.save(); minecraft.setScreenAndShow(parent); }
}
