package com.practicalmod.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Raw access to SimpleOption.value, used to set a gamma value above the normal
 * 0-1 slider range for the fullbright feature.
 */
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor {
    @Accessor("value")
    void practicalmod$setRawValue(Object value);

    @Accessor("value")
    Object practicalmod$getRawValue();
}
