package com.github.yajatkaul.mega_showdown.item.custom.mega;

import com.github.yajatkaul.mega_showdown.item.custom.RegistryComponentDefault;
import com.github.yajatkaul.mega_showdown.item.custom.ToolTipItem;
import com.github.yajatkaul.mega_showdown.utils.RegistryLocator;

public class MegaStone extends ToolTipItem implements RegistryComponentDefault {
    public MegaStone(Properties properties) {
        super(properties);
    }

    @Override
    public String registryType() {
        return RegistryLocator.MEGA;
    }
}
