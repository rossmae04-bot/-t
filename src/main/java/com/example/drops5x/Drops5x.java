package com.example.drops5x;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@Mod("drops5x")
public class Drops5x {
    private static final int MULTIPLIER = 5;

    public Drops5x() {
        NeoForge.EVENT_BUS.addListener(this::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(this::onMobDrops);
    }

    private void onBlockDrops(BlockDropsEvent event) {
        multiply(event.getDrops());
    }

    private void onMobDrops(LivingDropsEvent event) {
        // Never copy player inventories or what a horse or donkey is carrying
        if (event.getEntity() instanceof Player || event.getEntity() instanceof AbstractHorse) return;
        multiply(event.getDrops());
    }

    private void multiply(Collection<ItemEntity> drops) {
        List<ItemEntity> extra = new ArrayList<>();
        for (ItemEntity drop : drops) {
            if (excluded(drop.getItem())) continue;
            for (int i = 1; i < MULTIPLIER; i++) {
                ItemEntity copy = new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(),
                        drop.getItem().copy());
                copy.setDefaultPickUpDelay();
                extra.add(copy);
            }
        }
        drops.addAll(extra);
    }

    private boolean excluded(ItemStack stack) {
        // Tools, weapons and armor. These checks ignore stack size, so stacking mods cannot bypass them
        if (stack.has(DataComponents.MAX_DAMAGE)) return true;

        // Other items that normally do not stack
        if (stack.has(DataComponents.POTION_CONTENTS) || stack.has(DataComponents.STORED_ENCHANTMENTS)
                || stack.has(DataComponents.JUKEBOX_PLAYABLE) || stack.is(ItemTags.BOATS)
                || stack.is(ItemTags.BEDS) || stack.getItem() instanceof BucketItem
                || stack.getItem() instanceof MinecartItem || stack.is(Items.SADDLE)
                || stack.is(Items.TOTEM_OF_UNDYING)) return true;

        // Chests, furnaces, hoppers and other blocks that hold or process things
        Item item = stack.getItem();
        if (item instanceof BlockItem block && block.getBlock() instanceof EntityBlock) return true;

        // Workstations
        return stack.is(ItemTags.ANVIL) || item == Items.CRAFTING_TABLE || item == Items.SMITHING_TABLE
                || item == Items.FLETCHING_TABLE || item == Items.CARTOGRAPHY_TABLE || item == Items.LOOM
                || item == Items.STONECUTTER || item == Items.GRINDSTONE || item == Items.COMPOSTER
                || item == Items.CAULDRON;
    }
}
