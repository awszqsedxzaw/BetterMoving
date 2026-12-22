package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.physics.FluidMovementContext;
import dev.bettermoving.physics.NoGravityFlightPolicy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPlayerEntity.class, priority = 2100)
public abstract class ClientPlayerMovementMixin {
    @Unique
    private boolean bettermoving$noGravityActive;

    @Unique
    private boolean bettermoving$originalNoGravity;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void bettermoving$enterMovementContext(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        FluidMovementContext.enter(player);
        this.bettermoving$updateNoGravity(player);
        if (this.bettermoving$noGravityActive
                && !player.input.jumping
                && !player.input.sneaking
                && player.getVelocity().y < 0.0) {
            player.setVelocity(player.getVelocity().x, 0.0, player.getVelocity().z);
        }
    }

    @Inject(method = "tickMovement", at = @At("RETURN"))
    private void bettermoving$exitMovementContext(CallbackInfo ci) {
        FluidMovementContext.exit((ClientPlayerEntity) (Object) this);
    }

    @ModifyReturnValue(method = "isSubmergedInWater", at = @At("RETURN"))
    private boolean bettermoving$resolveSubmergedInWater(boolean detectedWaterState) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        return FluidMovementContext.resolveSubmergedWaterState(
                player,
                detectedWaterState);
    }

    @Unique
    private void bettermoving$updateNoGravity(ClientPlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean survivalMode = client.interactionManager != null
                && client.interactionManager.getCurrentGameMode() == GameMode.SURVIVAL;
        boolean suppress = NoGravityFlightPolicy.shouldSuppress(
                BetterMovingConfigs.NO_GRAVITY.getBooleanValue(),
                client.player == player,
                survivalMode,
                player.isAlive(),
                !player.isOnGround(),
                player.isTouchingWater() || player.isInLava(),
                player.hasVehicle(),
                player.getAbilities().flying,
                player.isFallFlying());
        if (suppress) {
            if (!this.bettermoving$noGravityActive) {
                this.bettermoving$originalNoGravity = player.hasNoGravity();
                this.bettermoving$noGravityActive = true;
            }
            player.setNoGravity(true);
        } else if (this.bettermoving$noGravityActive) {
            player.setNoGravity(this.bettermoving$originalNoGravity);
            this.bettermoving$noGravityActive = false;
        }
    }
}
