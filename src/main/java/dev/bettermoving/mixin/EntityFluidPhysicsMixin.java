package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.config.FluidMovementModel;
import dev.bettermoving.physics.BetterMovingMovementPolicy;
import dev.bettermoving.physics.FluidMovementContext;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 2100)
public abstract class EntityFluidPhysicsMixin {
    @Shadow
    protected boolean firstUpdate;

    @Shadow
    protected Object2DoubleMap<TagKey<Fluid>> fluidHeight;

    @ModifyReturnValue(method = "isTouchingWater", at = @At("RETURN"))
    private boolean bettermoving$resolveTouchingWaterState(boolean detectedWaterState) {
        Entity entity = (Entity) (Object) this;
        return FluidMovementContext.resolveWaterState(
                entity,
                detectedWaterState);
    }

    @ModifyReturnValue(method = "isSubmergedInWater", at = @At("RETURN"))
    private boolean bettermoving$resolveSubmergedInWaterState(boolean detectedWaterState) {
        Entity entity = (Entity) (Object) this;
        return FluidMovementContext.resolveSubmergedWaterState(
                entity,
                detectedWaterState);
    }

    @ModifyReturnValue(method = "isInLava", at = @At("RETURN"))
    private boolean bettermoving$resolveLavaState(boolean detectedLavaState) {
        return FluidMovementContext.resolveLavaState(
                (Entity) (Object) this,
                detectedLavaState);
    }

    @ModifyReturnValue(method = "getFluidHeight", at = @At("RETURN"))
    private double bettermoving$resolveFluidHeight(double detectedHeight, TagKey<Fluid> fluid) {
        return FluidMovementContext.resolveFluidHeight(
                (Entity) (Object) this,
                fluid,
                detectedHeight,
                this.fluidHeight.getDouble(FluidTags.WATER),
                this.fluidHeight.getDouble(FluidTags.LAVA));
    }

    @ModifyVariable(
            method = "updateMovementInFluid",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private double bettermoving$resolveFluidCurrentSpeed(
            double vanillaSpeed, TagKey<Fluid> fluid, double originalSpeed) {
        if (!bettermoving$isLocalPlayer() || !BetterMovingConfigs.ignoreFluidPhysics()) {
            return vanillaSpeed;
        }
        FluidMovementModel environment = fluid.equals(FluidTags.WATER) ? FluidMovementModel.WATER
                : fluid.equals(FluidTags.LAVA) ? FluidMovementModel.LAVA : null;
        if (environment == FluidMovementModel.LAVA
                && ((EntityFluidStateAccessor) this).bettermoving$isTouchingWaterRaw()) {
            environment = FluidMovementModel.WATER;
        }
        return environment == null ? vanillaSpeed : BetterMovingMovementPolicy.resolveCurrentSpeed(
                BetterMovingConfigs.fluidMode(environment),
                vanillaSpeed,
                ((Entity) (Object) this).getWorld().getDimension().ultrawarm());
    }

    @ModifyExpressionValue(
            method = "getVelocityMultiplier",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean bettermoving$resolveFluidVelocityMultiplier(boolean fluidBlock) {
        return bettermoving$resolveTouchingWater(fluidBlock);
    }

    @WrapOperation(
            method = "updateSwimming",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/fluid/FluidState;isIn(Lnet/minecraft/registry/tag/TagKey;)Z"))
    private boolean bettermoving$resolveSwimmingFluidState(
            FluidState fluidState,
            TagKey<Fluid> fluid,
            Operation<Boolean> original) {
        return FluidMovementContext.resolveWaterState(
                (Entity) (Object) this,
                original.call(fluidState, fluid));
    }

    @WrapOperation(
            method = "checkWaterState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;onLanding()V"))
    private void bettermoving$preserveFallDistanceInWater(
            Entity entity,
            Operation<Void> original) {
        // checkWaterState sets touchingWater only after this onLanding call.
        FluidMovementModel model = bettermoving$isLocalPlayer() && BetterMovingConfigs.ignoreFluidPhysics()
                ? BetterMovingConfigs.fluidMode(FluidMovementModel.WATER) : null;
        if (model == null || model == FluidMovementModel.WATER) {
            original.call(entity);
        } else if (model == FluidMovementModel.LAVA) {
            entity.fallDistance *= 0.5f;
        }
    }

    @ModifyExpressionValue(
            method = "baseTick",
            at = @At(value = "CONSTANT", args = "floatValue=0.5"))
    private float bettermoving$resolveFallDistanceInLava(float vanillaMultiplier) {
        FluidMovementModel model = FluidMovementContext.movementModel((Entity) (Object) this);
        if (model != null && ((EntityFluidStateAccessor) this).bettermoving$isTouchingWaterRaw()) {
            // Water's fall handling already ran, including at water/lava boundaries.
            return 1.0f;
        }
        if (BetterMovingMovementPolicy.shouldResetFallDistance(model)) {
            ((Entity) (Object) this).onLanding();
        }
        return BetterMovingMovementPolicy.resolveFallDistanceMultiplier(model, vanillaMultiplier);
    }

    @Inject(method = "baseTick", at = @At("RETURN"))
    private void bettermoving$resolveAirFallDistance(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        EntityFluidStateAccessor state = (EntityFluidStateAccessor) this;
        if (state.bettermoving$isTouchingWaterRaw() || bettermoving$isTouchingLavaRaw()) {
            return;
        }
        FluidMovementModel model = FluidMovementContext.movementModel(entity);
        if (BetterMovingMovementPolicy.shouldResetFallDistance(model)) {
            entity.onLanding();
        } else if (model == FluidMovementModel.LAVA) {
            entity.fallDistance *= 0.5f;
        }
    }

    @Inject(
            method = {"onBubbleColumnSurfaceCollision", "onBubbleColumnCollision"},
            at = @At("HEAD"),
            cancellable = true)
    private void bettermoving$resolveBubbleColumnMovement(boolean drag, CallbackInfo ci) {
        if (!BetterMovingMovementPolicy.shouldApplyBubbleColumnMovement(
                FluidMovementContext.movementModel((Entity) (Object) this))) {
            ci.cancel();
        }
    }

    @Unique
    private boolean bettermoving$resolveTouchingWater(boolean detectedWaterState) {
        return FluidMovementContext.resolveWaterState(
                (Entity) (Object) this,
                detectedWaterState);
    }

    @Unique
    private boolean bettermoving$isTouchingLavaRaw() {
        return !this.firstUpdate && this.fluidHeight.getDouble(FluidTags.LAVA) > 0.0;
    }

    @Unique
    private boolean bettermoving$isLocalPlayer() {
        return (Object) this instanceof ClientPlayerEntity;
    }
}
