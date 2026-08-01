package com.github.yajatkaul.mega_showdown.item.custom.z;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.github.yajatkaul.mega_showdown.item.custom.RegistryComponentDefault;
import com.github.yajatkaul.mega_showdown.item.custom.ToolTipItem;
import com.github.yajatkaul.mega_showdown.utils.RegistryLocator;
import net.minecraft.world.item.Item;

public class SpecialZCrystal extends ToolTipItem implements RegistryComponentDefault {
    private final ElementalType element;

    public SpecialZCrystal(Item.Properties properties, ElementalType element) {
        super(properties);
        this.element = element;
    }

    public ElementalType getElement() {
        return element;
    }

    @Override
    public String registryType() {
        return RegistryLocator.Z_CRYSTAL_ITEM;
    }
}
