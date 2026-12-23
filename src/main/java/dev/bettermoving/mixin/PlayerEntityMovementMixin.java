package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.config.FluidMovementModel;
import dev.bettermoving.entity.ClientFireworkRocketManager;
import dev.bettermoving.physics.BetterMovingMovementPolicy;
import dev.bettermoving.physics.FluidMovementContext;
import dev.bettermoving.physics.LevitationElytraFlight;
import dev.bettermoving.physics.MovementInertiaPolicy;
import dev.bettermoving.physics.NoGravityFlightPolicy;
import dev.bettermoving.physics.PotionEffectPolicy;
import dev.bettermoving.physics.ClientRiptide;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerEntity.class, priority = 2100)
public abstract class PlayerEntityMovementMixin {
    @Unique
    private boolean bettermoving$wasFallFlyingBeforeStop;

    @Inject(method = "useRiptide", at = @At("RETURN"))
    private void bettermoving$startLocalRiptideSpin(int ticks, CallbackInfo ci) {
        ClientRiptide.startSpin((PlayerEntity) (Object) this);
    }

    @Inject(method = "stopFallFlying", at = @At("HEAD"))
    private void bettermoving$rememberFallFlyingState(CallbackInfo ci) {
        this.bettermoving$wasFallFlyingBeforeStop = ((PlayerEntity) (Object) this).isFallFlying();
    }

    @Inject(method = "startFallFlying", at = @At("RETURN"))
    private void bettermoving$startLocalLevitationFlight(CallbackInfo ci) {
        LevitationElytraFlight.start((PlayerEntity) (Object) this);
    }

    @Inject(method = "stopFallFlying", at = @At("RETURN"))
    private void bettermoving$stopLocalLevitationFlight(CallbackInfo ci) {
        // Vanilla briefly sets the flag to true and triggers tracked-data callbacks.
        PlayerEntity player = (PlayerEntity) (Object) this;
        LevitationElytraFlight.stop(player);
        if (player instanceof ClientPlayerEntity clientPlayer) {
            ClientFireworkRocketManager.cancelOnGlideStop(
                    clientPlayer,
                    this.bettermoving$wasFallFlyingBeforeStop);
        }
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void bettermoving$clearHorizontalMomentum(Vec3d movementInput, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (!MovementInertiaPolicy.shouldClearHorizontalMomentum(
                BetterMovingConfigs.NO_MOVEMENT_INERTIA.getBooleanValue(),
                player instanceof ClientPlayerEntity
                        && MinecraftClient.getInstance().player == player,
                player.getAbilities().flying,
                player.isFallFlying(),
                movementInput.x,
                movementInput.z)) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        player.setVelocity(0.0, velocity.y, 0.0);
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void bettermoving$applyNoGravityVerticalInput(Vec3d movementInput, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (!(player instanceof ClientPlayerEntity clientPlayer)
                || MinecraftClient.getInstance().player != player
                || !BetterMovingConfigs.NO_GRAVITY.getBooleanValue()
                || !player.hasNoGravity()
                || player.isOnGround()
                || player.isTouchingWater()
                || player.isInLava()
                || player.hasVehicle()
                || player.getAbilities().flying
                || player.isFallFlying()) {
            return;
        }

        double verticalVelocity = NoGravityFlightPolicy.verticalVelocity(
                player.getVelocity().y,
                clientPlayer.input.jumping,
                clientPlayer.input.sneaking,
                player.getAbilities().getFlySpeed());
        player.setVelocity(player.getVelocity().x, verticalVelocity, player.getVelocity().z);
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void bettermoving$enterTravelContext(Vec3d movementInput, CallbackInfo ci) {
        FluidMovementContext.enter((PlayerEntity) (Object) this);
    }

    @Inject(method = "travel", at = @At("RETURN"))
    private void bettermoving$exitTravelContext(Vec3d movementInput, CallbackInfo ci) {
        FluidMovementContext.exit((PlayerEntity) (Object) this);
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"))
    private void bettermoving$enterSwimmingContext(CallbackInfo ci) {
        FluidMovementContext.enter((PlayerEntity) (Object) this);
    }

    @Inject(method = "updateSwimming", at = @At("RETURN"))
    private void bettermoving$exitSwimmingContext(CallbackInfo ci) {
        FluidMovementContext.exit((PlayerEntity) (Object) this);
    }

    @Inject(method = "checkFallFlying", at = @At("HEAD"))
    private void bettermoving$enterFallFlyingContext(CallbackInfoReturnable<Boolean> cir) {
        FluidMovementContext.enter((PlayerEntity) (Object) this);
    }

    @Inject(method = "checkFallFlying", at = @At("RETURN"))
    private void bettermoving$exitFallFlyingContext(CallbackInfoReturnable<Boolean> cir) {
        FluidMovementContext.exit((PlayerEntity) (Object) this);
    }

    @ModifyExpressionValue(
            method = {"travel", "increaseTravelMotionStats"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSwimming()Z"))
    private boolean bettermoving$resolveSwimmingMovement(boolean swimming) {
        FluidMovementModel model = FluidMovementContext.movementModel((PlayerEntity) (Object) this);
        return swimming && (model == null || model == FluidMovementModel.WATER);
    }

    @ModifyExpressionValue(
            method = "increaseTravelMotionStats",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSubmergedIn(Lnet/minecraft/registry/tag/TagKey;)Z"))
    private boolean bettermoving$resolveSubmergedMovementStats(boolean submerged) {
        return FluidMovementContext.resolveSubmergedWaterMovementState(
                (PlayerEntity) (Object) this, submerged);
    }

    @ModifyExpressionValue(
            method = "increaseTravelMotionStats",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isTouchingWater()Z"))
    private boolean bettermoving$resolveTouchingWaterMovementStats(boolean touchingWater) {
        return BetterMovingMovementPolicy.resolveMovementState(
                FluidMovementContext.movementModel((PlayerEntity) (Object) this),
                FluidMovementModel.WATER,
                touchingWater);
    }

    @WrapOperation(
            method = "checkFallFlying",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;hasStatusEffect(Lnet/minecraft/entity/effect/StatusEffect;)Z"))
    private boolean bettermoving$ignoreLevitationInFallFlyingCheck(
            PlayerEntity entity,
            StatusEffect effect,
            Operation<Boolean> original) {
        boolean detected = original.call(entity, effect);
        return effect == StatusEffects.LEVITATION
                ? PotionEffectPolicy.resolveLevitation(
                        detected,
                        BetterMovingConfigs.ignoreLevitationAndSlowness(),
                        entity instanceof ClientPlayerEntity
                                && MinecraftClient.getInstance().player == entity)
                : detected;
    }
}
