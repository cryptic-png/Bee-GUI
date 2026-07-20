package com.armaninyow.beegui.client;

import com.armaninyow.beegui.mixin.client.AbstractContainerScreenAccessor;
import com.armaninyow.beegui.network.BeeGuiPacket;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;

public final class BeeItemData {
    private BeeItemData() {}
    public static BeeGuiPacket.Payload fromHoveredScreen(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> container)) return null;
        var slot = ((AbstractContainerScreenAccessor) container).beegui$getHoveredSlot();
        if (slot == null) return null;
        ItemStack stack = slot.getItem();
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof BeehiveBlock)) return null;
        Bees stored = stack.getOrDefault(DataComponents.BEES, Bees.EMPTY);
        var infos = new ArrayList<BeeGuiPacket.BeeInfo>();
        for (var occupant : stored.bees()) {
            CompoundTag tag = occupant.entityData().copyTagWithoutId();
            boolean nectar = tag.getBooleanOr("HasNectar", false);
            boolean baby = tag.getIntOr("Age", 0) < 0;
            float health = tag.getFloatOr("Health", 10f);
            String name = baby ? "Baby Bee" : "Bee";
            infos.add(new BeeGuiPacket.BeeInfo(name, nectar, baby, health <= 0 ? 10 : health, 10));
        }
        int honey = 0;
        var state = stack.get(DataComponents.BLOCK_STATE);
        if (state != null) honey = state.get(BeehiveBlock.HONEY_LEVEL);
        return new BeeGuiPacket.Payload(item.getBlock() == Blocks.BEEHIVE, honey, infos, BlockPos.ZERO);
    }
}
