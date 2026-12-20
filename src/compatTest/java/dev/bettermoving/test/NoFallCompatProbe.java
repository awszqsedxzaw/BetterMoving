package dev.bettermoving.test;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import dev.bettermoving.BetterMovingClient;
import dev.bettermoving.compat.ClientPlayerNoFallProbe;
import dev.bettermoving.config.BetterMovingConfigs;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.hotkeys.KeybindMulti;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class NoFallCompatProbe {
    private static List<PlayerMoveC2SPacket> captured;

    private NoFallCompatProbe() {
    }

    public static boolean capturePacket(Packet<?> packet) {
        if (captured == null) {
            return false;
        }
        if (packet instanceof PlayerMoveC2SPacket movement) {
            captured.add(movement);
        }
        // Test movement is replayed against an isolated server player.
        return true;
    }

    public static void verify(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        Vec3d position = player.getPos();
        Vec3d velocity = player.getVelocity();
        boolean flying = player.getAbilities().flying;
        boolean allowFlying = player.getAbilities().allowFlying;
        boolean onGround = player.isOnGround();
        boolean noGravity = player.hasNoGravity();
        float fallDistance = player.fallDistance;
        float yaw = player.getYaw();
        float pitch = player.getPitch();
        boolean enabled = BetterMovingConfigs.NO_FALL.getBooleanValue();
        String binding = BetterMovingConfigs.NO_FALL.getKeybind().getStringValue();
        BlockPos floor = player.getBlockPos().withY(256);
        captured = new ArrayList<>();
        try {
            verifyConfiguration();
            verifyPacketVariants(client);
            verifyIsolation(client);
            prepareFloor(client, floor);
            Fall baseline = fall(client, floor, false);
            Fall protectedFall = fall(client, floor, true);
            check(baseline.positions.equals(protectedFall.positions), "NoFall changed the falling trajectory");
            check(baseline.velocities.equals(protectedFall.velocities), "NoFall changed gravity or velocity");
            check(protectedFall.packets.stream().allMatch(PlayerMoveC2SPacket::isOnGround),
                    "An enabled falling packet did not report on-ground");
            check(baseline.packets.stream().anyMatch(packet -> !packet.isOnGround()),
                    "Disabled falling packets lost their airborne state");
            verifyServerDamage(client, floor, baseline, protectedFall);
            BetterMovingClient.LOGGER.info(
                    "NoFall checks passed: UI, hotkey, persistence, all packet variants, live toggles, "
                            + "local physics, riding/player isolation, and vanilla server fall damage");
        } finally {
            captured = null;
            BetterMovingConfigs.NO_FALL.setBooleanValue(enabled);
            BetterMovingConfigs.NO_FALL.getKeybind().setValueFromString(binding);
            player.getAbilities().flying = flying;
            player.getAbilities().allowFlying = allowFlying;
            player.setNoGravity(noGravity);
            player.setPosition(position);
            player.setVelocity(velocity);
            player.setOnGround(onGround);
            player.fallDistance = fallDistance;
            player.setYaw(yaw);
            player.setPitch(pitch);
        }
    }

    private static void verifyConfiguration() {
        var option = BetterMovingConfigs.NO_FALL;
        check(!option.getDefaultBooleanValue(), "NoFall must default to off");
        check(option.getKeybind().getDefaultStringValue().isEmpty(), "NoFall must default to unbound");
        check(BetterMovingConfigs.GUI_OPTIONS.contains(option), "NoFall missing from MaLiLib UI");
        check(BetterMovingConfigs.OPTIONS.contains(option), "NoFall missing from saved options");
        check(BetterMovingConfigs.ALL_HOTKEYS.contains(option), "NoFall hotkey not registered");
        option.setBooleanValue(false);
        KeybindMulti keybind = (KeybindMulti) option.getKeybind();
        check(keybind.getCallback().onKeyAction(KeyAction.PRESS, keybind), "NoFall hotkey not handled");
        check(option.getBooleanValue(), "NoFall hotkey did not enable");
        keybind.setValueFromString("LEFT_ALT,N");
        JsonObject json = new JsonObject();
        ConfigUtils.writeConfigBase(json, "options", BetterMovingConfigs.OPTIONS);
        option.setBooleanValue(false);
        keybind.setValueFromString("");
        ConfigUtils.readConfigBase(json, "options", BetterMovingConfigs.OPTIONS);
        check(option.getBooleanValue() && "LEFT_ALT,N".equals(keybind.getStringValue()),
                "NoFall state or hotkey did not persist");
        keybind.getCallback().onKeyAction(KeyAction.PRESS, keybind);
        check(!option.getBooleanValue(), "NoFall hotkey did not disable");
        keybind.setValueFromString("");
    }

    private static void verifyPacketVariants(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        BetterMovingConfigs.NO_FALL.setBooleanValue(false);
        player.setOnGround(false);
        send(player);
        BetterMovingConfigs.NO_FALL.setBooleanValue(true);
        captured.clear();
        send(player);
        check(lastPacket() instanceof PlayerMoveC2SPacket.OnGroundOnly && lastPacket().isOnGround(),
                "Enabling while stationary did not synchronize the ground flag");
        int count = captured.size();
        send(player);
        check(captured.size() == count, "Stationary NoFall flooded redundant ground packets");
        player.setPosition(player.getPos().add(0.0, 0.25, 0.0));
        send(player);
        check(lastPacket() instanceof PlayerMoveC2SPacket.PositionAndOnGround && lastPacket().isOnGround(),
                "Position packet missing NoFall flag");
        player.setYaw(player.getYaw() + 10.0F);
        send(player);
        check(lastPacket() instanceof PlayerMoveC2SPacket.LookAndOnGround && lastPacket().isOnGround(),
                "Look packet missing NoFall flag");
        player.setPosition(player.getPos().add(0.0, 0.25, 0.0));
        player.setPitch(player.getPitch() + 5.0F);
        send(player);
        check(lastPacket() instanceof PlayerMoveC2SPacket.Full && lastPacket().isOnGround(),
                "Full packet missing NoFall flag");
        check(!player.isOnGround(), "NoFall modified local onGround");
        BetterMovingConfigs.NO_FALL.setBooleanValue(false);
        send(player);
        check(lastPacket() instanceof PlayerMoveC2SPacket.OnGroundOnly && !lastPacket().isOnGround(),
                "Disabling while stationary did not restore airborne packets");
        player.setOnGround(true);
        send(player);
        check(lastPacket().isOnGround(), "Disabled NoFall changed a real grounded packet");
    }

    private static void verifyIsolation(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        BetterMovingConfigs.NO_FALL.setBooleanValue(true);
        player.setOnGround(false);
        send(player);
        client.player = null;
        try {
            send(player);
            check(!lastPacket().isOnGround(), "NoFall affected an inactive local player");
        } finally {
            client.player = player;
        }
        Entity originalVehicle = player.getVehicle();
        BoatEntity boat = new BoatEntity(client.world, player.getX(), player.getY(), player.getZ());
        try {
            check(player.startRiding(boat, true), "Could not mount isolation boat");
            player.setPosition(player.getPos().add(0.0, 0.25, 0.0));
            send(player);
            check(!lastPacket().isOnGround(), "NoFall changed mounted movement packets");
        } finally {
            player.stopRiding();
            if (originalVehicle != null) {
                player.startRiding(originalVehicle, true);
            }
            boat.discard();
        }
    }

    private static void prepareFloor(MinecraftClient client, BlockPos floor) {
        for (BlockPos pos : BlockPos.iterate(floor.add(-1, -1, -1), floor.add(1, 16, 1))) {
            client.world.setBlockState(pos,
                    (pos.getY() < floor.getY() ? Blocks.STONE : Blocks.AIR).getDefaultState(),
                    Block.NOTIFY_LISTENERS);
        }
    }

    private static Fall fall(MinecraftClient client, BlockPos floor, boolean enabled) {
        ClientPlayerEntity player = client.player;
        BetterMovingConfigs.NO_FALL.setBooleanValue(enabled);
        player.getAbilities().flying = false;
        player.getAbilities().allowFlying = false;
        player.setNoGravity(false);
        player.setOnGround(false);
        player.setPosition(floor.getX() + 0.5, floor.getY() + 12.0, floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0.0F;
        player.baseTick();
        send(player);
        captured.clear();
        List<Vec3d> positions = new ArrayList<>();
        List<Vec3d> velocities = new ArrayList<>();
        for (int tick = 0; tick < 100; ++tick) {
            player.baseTick();
            player.tickMovement();
            positions.add(player.getPos());
            velocities.add(player.getVelocity());
            boolean localGround = player.isOnGround();
            float localDistance = player.fallDistance;
            send(player);
            check(player.isOnGround() == localGround && player.fallDistance == localDistance,
                    "Packet construction changed local ground or fall distance");
            if (localGround) {
                check(player.getY() == floor.getY(), "Fall landed at the wrong height");
                return new Fall(List.copyOf(positions), List.copyOf(velocities), List.copyOf(captured));
            }
        }
        throw new AssertionError("Player did not land during NoFall trajectory test");
    }

    private static void verifyServerDamage(MinecraftClient client, BlockPos floor, Fall baseline, Fall protectedFall) {
        try {
            client.getServer().submit(() -> {
                var server = client.getServer();
                var world = server.getOverworld();
                for (BlockPos pos : BlockPos.iterate(floor.add(-1, -1, -1), floor.add(1, 16, 1))) {
                    world.setBlockState(pos,
                            (pos.getY() < floor.getY() ? Blocks.STONE : Blocks.AIR).getDefaultState());
                }
                ServerPlayerEntity subject = new ServerPlayerEntity(server, world,
                        new GameProfile(UUID.randomUUID(), "NoFallTest"));
                subject.changeGameMode(GameMode.SURVIVAL);
                expireJoinInvulnerability(subject);
                for (Fall scenario : List.of(baseline, protectedFall, baseline)) {
                    subject.setHealth(subject.getMaxHealth());
                    subject.timeUntilRegen = 0;
                    subject.fallDistance = 0.0F;
                    subject.setOnGround(false);
                    subject.setPosition(floor.getX() + 0.5, floor.getY() + 12.0, floor.getZ() + 0.5);
                    replayFall(subject, scenario.packets);
                    check(subject.getY() == floor.getY(), "Server rejected the captured falling trajectory");
                    if (scenario == protectedFall) {
                        check(subject.getHealth() == subject.getMaxHealth(), "NoFall did not prevent server fall damage");
                        check(subject.fallDistance == 0.0F, "NoFall left accumulated server fall distance");
                        check(subject.damage(subject.getDamageSources().generic(), 1.0F)
                                        && subject.getHealth() < subject.getMaxHealth(),
                                "NoFall unexpectedly prevented unrelated server damage");
                    } else {
                        check(subject.getHealth() < subject.getMaxHealth(),
                                "Disabled NoFall control did not take server fall damage");
                    }
                }
            }).get(30, TimeUnit.SECONDS);
        } catch (Exception exception) {
            throw new AssertionError("Failed to verify NoFall against vanilla server movement handling", exception);
        }
    }

    private static void replayFall(ServerPlayerEntity subject, List<PlayerMoveC2SPacket> packets) {
        double x = subject.getX();
        double y = subject.getY();
        double z = subject.getZ();
        for (PlayerMoveC2SPacket packet : packets) {
            double nextX = packet.getX(x);
            double nextY = packet.getY(y);
            double nextZ = packet.getZ(z);
            subject.updatePositionAndAngles(nextX, nextY, nextZ,
                    packet.getYaw(subject.getYaw()), packet.getPitch(subject.getPitch()));
            subject.handleFall(nextX - x, nextY - y, nextZ - z, packet.isOnGround());
            subject.setOnGround(packet.isOnGround(), new Vec3d(nextX - x, nextY - y, nextZ - z));
            x = nextX;
            y = nextY;
            z = nextZ;
        }
    }

    private static void expireJoinInvulnerability(ServerPlayerEntity subject) {
        try {
            var field = ServerPlayerEntity.class.getDeclaredField("joinInvulnerabilityTicks");
            field.setAccessible(true);
            field.setInt(subject, 0);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Could not prepare server fall-damage control", exception);
        }
    }

    private static void send(ClientPlayerEntity player) {
        ((ClientPlayerNoFallProbe) player).bettermovingTest$sendMovementPackets();
    }

    private static PlayerMoveC2SPacket lastPacket() {
        check(!captured.isEmpty(), "Expected a movement packet");
        return captured.get(captured.size() - 1);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private record Fall(List<Vec3d> positions, List<Vec3d> velocities, List<PlayerMoveC2SPacket> packets) {
    }
}
