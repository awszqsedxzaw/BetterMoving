package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.physics.MovementInertiaPolicy;
import dev.bettermoving.physics.SlipperinessPolicy;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityNoMovementInertiaMixin {
    @WrapOperation(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V"))
    private void bettermoving$applyInputWithoutMomentum(
            LivingEntity entity,
            float speed,
            Vec3d movementInput,
            Operation<Void> original) {
        boolean active = MovementInertiaPolicy.shouldApply(
                BetterMovingConfigs.NO_MOVEMENT_INERTIA.getBooleanValue(),
                entity instanceof ClientPlayerEntity
                        && MinecraftClient.getInstance().player == entity);
        if (!active) {
            original.call(entity, speed, movementInput);
            return;
        }

        float drag = bettermoving$horizontalDrag(entity);
        Vec3d velocity = entity.getVelocity();
        entity.setVelocity(0.0, velocity.y, 0.0);
        original.call(
                entity,
                MovementInertiaPolicy.resolveInputSpeed(speed, drag),
                movementInput);
    }

    private static float bettermoving$horizontalDrag(LivingEntity entity) {
        FluidState fluidState = entity.getWorld().getFluidState(entity.getBlockPos());
        if (entity.isTouchingWater() && !entity.canWalkOnFluid(fluidState)) {
            float drag = entity.isSprinting() ? 0.9F : 0.8F;
            float depthStrider = Math.min(3.0F, EnchantmentHelper.getDepthStrider(entity));
            if (!entity.isOnGround()) {
                depthStrider *= 0.5F;
            }
            if (depthStrider > 0.0F) {
                drag += (0.54600006F - drag) * depthStrider / 3.0F;
            }
            if (entity.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                drag = 0.96F;
            }
            return drag;
        }
        if (entity.isInLava() && !entity.canWalkOnFluid(fluidState)) {
            return 0.5F;
        }
        Block block = entity.getWorld().getBlockState(entity.getBlockPos().down()).getBlock();
        float slipperiness = SlipperinessPolicy.resolve(
                BetterMovingConfigs.IGNORE_SLIPPERY_BLOCKS.getBooleanValue(),
                true,
                block.getSlipperiness());
        return entity.isOnGround() ? slipperiness * 0.91F : 0.91F;
    }
}
