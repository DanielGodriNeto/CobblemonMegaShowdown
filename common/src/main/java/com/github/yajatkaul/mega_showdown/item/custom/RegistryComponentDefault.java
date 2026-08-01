package com.github.yajatkaul.mega_showdown.item.custom;

/**
 * 1.20.1 backport shim for default data components.
 * <p>
 * On 1.21 these items baked their registry type into the stack via
 * {@code Item.Properties.component(REGISTRY_TYPE, ...)} defaults; 1.20.1 has no default-component
 * mechanism. Items that need a built-in registry type implement this instead, and
 * {@link com.github.yajatkaul.mega_showdown.utils.RegistryLocator} falls back to it when the stack
 * carries no explicit NBT value. The matching resource-location default was always the item's own
 * registry id, so it is derived from the item key rather than declared here.
 */
public interface RegistryComponentDefault {
    /** @see com.github.yajatkaul.mega_showdown.utils.RegistryLocator */
    String registryType();
}
