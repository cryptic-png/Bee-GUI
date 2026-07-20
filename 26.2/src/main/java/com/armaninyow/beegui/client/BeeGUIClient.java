package com.armaninyow.beegui.client;

import com.armaninyow.beegui.BeeGUI;
import com.armaninyow.beegui.network.BeeGuiPacket;
import com.armaninyow.beegui.network.BeeGuiRefreshPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;

public class BeeGUIClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(BeeGUI.MOD_ID, "hover_overlay");
    private static BlockPos target;
    private static BeeGuiPacket.Payload data;
    private static int refreshTicks;

    @Override
    public void onInitializeClient() {
        BeeGuiConfig.load();
        ClientPlayNetworking.registerGlobalReceiver(BeeGuiPacket.Payload.ID, (payload, context) ->
            context.client().execute(() -> {
                if (target != null && target.equals(payload.pos())) data = payload;
            }));
        ClientTickEvents.END_CLIENT_TICK.register(BeeGUIClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
        HudElementRegistry.addLast(HUD_ID, (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.screen() == null && data != null && target != null && target.equals(data.pos()))
                BeeHoverRenderer.render(graphics, data, BeeGuiConfig.x(), BeeGuiConfig.y(), mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenEvents.afterExtract(screen).register((shown, graphics, mouseX, mouseY, delta) -> {
                    BeeGuiPacket.Payload itemData = BeeItemData.fromHoveredScreen(shown);
                    if (itemData != null)
                        BeeHoverRenderer.render(graphics, itemData, BeeGuiConfig.x(), BeeGuiConfig.y(), width, height);
                });
            }
        });
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || !(mc.hitResult instanceof BlockHitResult hit)
            || !(mc.level.getBlockState(hit.getBlockPos()).getBlock() instanceof net.minecraft.world.level.block.BeehiveBlock)) {
            clear();
            return;
        }
        BlockPos next = hit.getBlockPos();
        if (!next.equals(target)) {
            target = next;
            data = null;
            refreshTicks = 0;
        }
        if (refreshTicks-- <= 0 && ClientPlayNetworking.canSend(BeeGuiRefreshPacket.ID)) {
            ClientPlayNetworking.send(new BeeGuiRefreshPacket(target));
            refreshTicks = 10;
        }
    }

    private static void clear() { target = null; data = null; refreshTicks = 0; }
}
