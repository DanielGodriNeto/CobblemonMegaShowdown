package com.github.yajatkaul.mega_showdown.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ItemUtils {
    private ItemUtils() {
    }

    /**
     * 1.20.1 backport of {@code ItemStack.consume(int, LivingEntity)} (added in 1.20.5):
     * shrinks the stack unless the entity is a creative-mode player.
     */
    public static void consume(ItemStack stack, int amount, @Nullable LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.getAbilities().instabuild) {
            stack.shrink(amount);
        }
    }
}
