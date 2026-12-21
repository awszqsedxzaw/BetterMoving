package dev.bettermoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bettermoving.config.BetterMovingConfigs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerHungerMixin {
    @Shadow
    private double lastBaseY;

    @Shadow
    private boolean lastSprinting;

    @Redirect(
            method = "sendMovementPackets",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;sendSprintingPacket()V"))
    private void bettermoving$hideSprintDuringMovement(ClientPlayerEntity player) {
        if (bettermoving$reduceRemoteHunger() && player.isSprinting()) {
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(
                    player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            return;
        }

        boolean sprinting = player.isSprinting();
        if (sprinting != this.lastSprinting) {
            ClientCommandC2SPacket.Mode mode = sprinting
                    ? ClientCommandC2SPacket.Mode.START_SPRINTING
                    : ClientCommandC2SPacket.Mode.STOP_SPRINTING;
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, mode));
            this.lastSprinting = sprinting;
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("RETURN"))
    private void bettermoving$restoreSprintAfterMovement(CallbackInfo callbackInfo) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (bettermoving$reduceRemoteHunger() && player.isSprinting()) {
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(
                    player, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }

    @ModifyExpressionValue(
            method = "sendMovementPackets",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;isOnGround()Z"))
    private boolean bettermoving$avoidJumpExhaustion(boolean onGround) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        return onGround || bettermoving$reduceRemoteHunger()
                && !player.hasVehicle()
                && player.getY() > this.lastBaseY;
    }

    private boolean bettermoving$reduceRemoteHunger() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player == (Object) this
                && !client.isInSingleplayer()
                && BetterMovingConfigs.REDUCE_HUNGER.getBooleanValue();
    }
}
