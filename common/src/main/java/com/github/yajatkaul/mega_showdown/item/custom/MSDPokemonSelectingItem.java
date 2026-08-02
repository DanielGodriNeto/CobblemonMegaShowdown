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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Cobblemon 1.5.2 compiles {@link PokemonSelectingItem} without JVM default methods, so every
 * member of the interface is abstract from Java's point of view. The methods we do not customise
 * are forwarded to the Kotlin-generated {@code DefaultImpls} so upstream behaviour is preserved.
 */
public abstract class MSDPokemonSelectingItem extends ToolTipItem implements PokemonSelectingItem {
    public MSDPokemonSelectingItem(Properties settings) {
        super(settings);
    }

    @Nullable
    @Override
    public BagItem getBagItem() {
        return null;
    }

    /**
     * 1.5.2's {@code canUseOnPokemon} dropped the {@link ItemStack} parameter. Keep the two-arg
     * form as the extension point so subclasses stay unchanged, and bridge from the interface
     * method with the item's default instance (the same trick PokemonSelectingBlock uses).
     */
    public abstract boolean canUseOnPokemon(@NotNull ItemStack stack, @NotNull Pokemon pokemon);

    @Override
    public boolean canUseOnPokemon(@NotNull Pokemon pokemon) {
        return canUseOnPokemon(this.getDefaultInstance(), pokemon);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer serverPlayer) {
            return this.use(serverPlayer, user.getItemInHand(hand));
        }
        return InteractionResultHolder.success(user.getItemInHand(hand));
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
