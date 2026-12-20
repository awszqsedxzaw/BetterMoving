package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bettermoving.config.BetterMovingConfigs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerNoFallMixin {
    @ModifyExpressionValue(
            method = "sendMovementPackets",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;isOnGround()Z"))
    private boolean bettermoving$reportNoFallGround(boolean onGround) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        // Keep packet construction and lastOnGround consistent without changing local physics.
        return onGround || (player == MinecraftClient.getInstance().player
                && !player.hasVehicle()
                && BetterMovingConfigs.NO_FALL.getBooleanValue());
    }
}
