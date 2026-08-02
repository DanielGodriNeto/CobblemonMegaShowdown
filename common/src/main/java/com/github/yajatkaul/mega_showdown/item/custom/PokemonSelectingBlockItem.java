package com.github.yajatkaul.mega_showdown.item.custom;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.item.PokemonSelectingItem;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.item.battle.BagItem;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Block-item counterpart of {@link MSDPokemonSelectingItem}; see that class for why every
 * interface member has to be restated against Cobblemon 1.5.2.
 */
public abstract class PokemonSelectingBlockItem extends ToolTipBlockItem implements PokemonSelectingItem {
    public PokemonSelectingBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    public BagItem getBagItem() {
        return null;
    }

    /** See {@link MSDPokemonSelectingItem#canUseOnPokemon(ItemStack, Pokemon)}. */
    public abstract boolean canUseOnPokemon(@NotNull ItemStack stack, @NotNull Pokemon pokemon);

    @Override
    public boolean canUseOnPokemon(@NotNull Pokemon pokemon) {
        return canUseOnPokemon(this.getDefaultInstance(), pokemon);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(
            Level world,
            Player user,
            InteractionHand hand
    ) {
        ItemStack stack = user.getItemInHand(hand);

        if (!world.isClientSide && user instanceof ServerPlayer serverPlayer) {
            return this.use(serverPlayer, stack);
        }

        return InteractionResultHolder.success(stack);
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> use(@NotNull ServerPlayer player, @NotNull ItemStack stack) {
        return PokemonSelectingItem.DefaultImpls.use(this, player, stack);
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> interactGeneral(@NotNull ServerPlayer player, @NotNull ItemStack itemStack) {
        return PokemonSelectingItem.DefaultImpls.interactGeneral(this, player, itemStack);
    }

    @Override
    public void applyToBattlePokemon(@NotNull ServerPlayer player, @NotNull ItemStack itemStack, @NotNull BattlePokemon battlePokemon) {
        PokemonSelectingItem.DefaultImpls.applyToBattlePokemon(this, player, itemStack, battlePokemon);
    }

    @Override
    public boolean canUseOnBattlePokemon(@NotNull BattlePokemon battlePokemon) {
        return false;
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> interactWithSpecificBattle(@NotNull ServerPlayer player, @NotNull ItemStack itemStack, @NotNull BattlePokemon battlePokemon) {
        return InteractionResultHolder.fail(itemStack);
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> interactGeneralBattle(@NotNull ServerPlayer player, @NotNull ItemStack itemStack, @NotNull BattleActor battleActor) {
        return InteractionResultHolder.fail(itemStack);
    }
}
