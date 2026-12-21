package dev.bettermoving.mixin;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityFluidStateAccessor {
    @Accessor("touchingWater")
    boolean bettermoving$isTouchingWaterRaw();

    @Accessor("firstUpdate")
    boolean bettermoving$isFirstUpdate();

    @Accessor("fluidHeight")
    Object2DoubleMap<TagKey<Fluid>> bettermoving$getFluidHeights();
}
