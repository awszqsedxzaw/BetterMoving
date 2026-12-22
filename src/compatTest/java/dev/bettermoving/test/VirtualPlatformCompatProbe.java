package dev.bettermoving.test;

import com.google.gson.JsonObject;
import dev.bettermoving.BetterMovingClient;
import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.config.FluidMovementModel;
import dev.bettermoving.gui.BetterMovingConfigScreen;
import dev.bettermoving.physics.VirtualPlatform;
import dev.bettermoving.physics.VoidProtectionPlatform;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOptionBase;
import fi.dy.masa.malilib.gui.widgets.WidgetContainer;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.hotkeys.KeybindMulti;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

public final class VirtualPlatformCompatProbe {
    private static final double TOLERANCE = 1.0E-6;

    private VirtualPlatformCompatProbe() {
    }

    public static void verify(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        Vec3d originalPosition = player.getPos();
        boolean allowedFlying = player.getAbilities().allowFlying;
        BlockPos floor = player.getBlockPos().withY(256);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.IGNORE_FLUID_PHYSICS.setBooleanValue(false);
        player.getAbilities().allowFlying = false;
        try {
            verifyConfiguration();
            clearArea(client, floor);
            verifyFixedHeightAndIsolation(client, floor);
            verifyHeightControls(client, floor);
            verifyBoatSupport(client, floor);
            verifyMiningIgnoresVirtualPlatform(client, floor);
            verifyVoidProtectionPlatform(client, floor);
            for (Motion motion : Motion.values()) {
                List<Sample> ground = measure(client, floor, false, motion);
                List<Sample> platform = measure(client, floor, true, motion);
                for (int tick = 0; tick < ground.size(); ++tick) {
                    compareSamples(motion + " tick " + tick, ground.get(tick), platform.get(tick));
                }
                BetterMovingClient.LOGGER.info("Virtual platform matched stone ground: {}", motion);
            }
            verifyObstacles(client, floor);
            verifyFluidModes(client, floor);
            verifyToggleAndSessionReset(client, floor);
            BetterMovingClient.LOGGER.info("Virtual and void protection platform compatibility checks passed");
        } finally {
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
            BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(false);
            BetterMovingConfigs.IGNORE_FLUID_PHYSICS.setBooleanValue(false);
            releaseKeys(client);
            player.getAbilities().allowFlying = allowedFlying;
            player.setNoGravity(false);
            player.setPosition(originalPosition);
            player.setVelocity(Vec3d.ZERO);
            player.setOnGround(false);
            player.setSneaking(false);
            player.setSprinting(false);
            player.setSwimming(false);
            player.baseTick();
        }
    }

    private static void verifyConfiguration() {
        check(!BetterMovingConfigs.VIRTUAL_PLATFORM.getDefaultBooleanValue(), "Platform must default to off");
        check(BetterMovingConfigs.GUI_OPTIONS.contains(BetterMovingConfigs.VIRTUAL_PLATFORM), "Missing GUI toggle");
        check(BetterMovingConfigs.ALL_HOTKEYS.contains(BetterMovingConfigs.VIRTUAL_PLATFORM), "Missing toggle hotkey");
        BetterMovingConfigs.VIRTUAL_PLATFORM.getKeybind().setValueFromString("LEFT_ALT,P");
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        JsonObject serialized = new JsonObject();
        ConfigUtils.writeConfigBase(serialized, "options", BetterMovingConfigs.OPTIONS);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.VIRTUAL_PLATFORM.getKeybind().setValueFromString("");
        ConfigUtils.readConfigBase(serialized, "options", BetterMovingConfigs.OPTIONS);
        check(BetterMovingConfigs.VIRTUAL_PLATFORM.getBooleanValue(), "Platform toggle did not persist");
        check("LEFT_ALT,P".equals(BetterMovingConfigs.VIRTUAL_PLATFORM.getKeybind().getStringValue()),
                "Platform hotkey did not persist");
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.VIRTUAL_PLATFORM.getKeybind().setValueFromString("");

        check(BetterMovingConfigs.GUI_OPTIONS.contains(BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT)
                        && BetterMovingConfigs.OPTIONS.contains(BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT),
                "Missing height configuration");
        for (var action : List.of(
                BetterMovingConfigs.VIRTUAL_PLATFORM_UP, BetterMovingConfigs.VIRTUAL_PLATFORM_DOWN)) {
            check(BetterMovingConfigs.GUI_OPTIONS.contains(action)
                            && BetterMovingConfigs.ALL_HOTKEYS.contains(action)
                            && BetterMovingConfigs.STANDALONE_HOTKEYS.contains(action),
                    "Missing platform height action registration");
            check(action.getDefaultStringValue().isEmpty(), "Height actions must default unbound");
            action.getKeybind().setValueFromString("LEFT_ALT,PAGE_UP");
            JsonObject hotkeys = new JsonObject();
            ConfigUtils.writeHotkeys(hotkeys, "hotkeys", BetterMovingConfigs.STANDALONE_HOTKEYS);
            action.getKeybind().setValueFromString("");
            ConfigUtils.readHotkeys(hotkeys, "hotkeys", BetterMovingConfigs.STANDALONE_HOTKEYS);
            check("LEFT_ALT,PAGE_UP".equals(action.getKeybind().getStringValue()),
                    "Height action hotkey did not persist");
            action.getKeybind().setValueFromString("");
        }

        check(!BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getDefaultBooleanValue(),
                "Void protection platform must default to off");
        check(BetterMovingConfigs.GUI_OPTIONS.contains(BetterMovingConfigs.VOID_PROTECTION_PLATFORM),
                "Missing void protection GUI toggle");
        check(BetterMovingConfigs.ALL_HOTKEYS.contains(BetterMovingConfigs.VOID_PROTECTION_PLATFORM),
                "Missing void protection toggle hotkey");
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getKeybind().setValueFromString("LEFT_ALT,O");
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(true);
        JsonObject voidSerialized = new JsonObject();
        ConfigUtils.writeConfigBase(voidSerialized, "options", BetterMovingConfigs.OPTIONS);
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getKeybind().setValueFromString("");
        ConfigUtils.readConfigBase(voidSerialized, "options", BetterMovingConfigs.OPTIONS);
        check(BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getBooleanValue(),
                "Void protection toggle did not persist");
        check("LEFT_ALT,O".equals(BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getKeybind().getStringValue()),
                "Void protection hotkey did not persist");
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.getKeybind().setValueFromString("");
    }

    private static void verifyHeightControls(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.setDoubleValue(-42.75);
        check(!VirtualPlatform.shiftHeight(1.0), "Disabled platform accepted a height action");
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        close("Activation replaces the configured height", floor.getY(), platformHeight());

        BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.setValueFromString(Double.toString(floor.getY() - 0.375));
        player.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
        close("Typed fractional height controls collision", floor.getY() - 0.375, player.getY());
        Vec3d position = player.getPos();
        var up = (KeybindMulti) BetterMovingConfigs.VIRTUAL_PLATFORM_UP.getKeybind();
        var down = (KeybindMulti) BetterMovingConfigs.VIRTUAL_PLATFORM_DOWN.getKeybind();
        check(up.getCallback().onKeyAction(KeyAction.PRESS, up), "Up hotkey was not handled");
        close("Up adds exactly one block", floor.getY() + 0.625, platformHeight());
        check(player.getPos().equals(position), "Height action teleported the player");
        check(!up.getCallback().onKeyAction(KeyAction.RELEASE, up), "Release changed platform height");
        check(down.getCallback().onKeyAction(KeyAction.PRESS, down), "Down hotkey was not handled");
        close("Down preserves fractional height", floor.getY() - 0.375, platformHeight());
        for (double invalid : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.setDoubleValue(invalid);
            close("Non-finite height must be rejected", floor.getY() - 0.375, platformHeight());
            check(!VirtualPlatform.shiftHeight(invalid), "Non-finite height offset accepted");
        }
        BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.setDoubleValue(-42.75);
        close("Negative platform height", -42.75, platformHeight());
        verifyHeightGui(client, floor);

        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        player.setPosition(player.getX(), floor.getY() + 0.125, player.getZ());
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        close("Retoggling discards edited height", floor.getY() + 0.125, platformHeight());
        client.player = null;
        try {
            check(!VirtualPlatform.shiftHeight(1.0), "Missing player accepted a height action");
        } finally {
            client.player = player;
        }
        player.setPosition(player.getX(), floor.getY() + 1.25, player.getZ());
        VirtualPlatform.tick(client);
        close("New session synchronizes height", floor.getY() + 1.25, platformHeight());
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        BetterMovingClient.LOGGER.info("Virtual platform height controls passed: editing, collision, "
                + "arrows, hotkeys, live field synchronization, invalid input, toggling and session reset");
    }

    private static void verifyHeightGui(MinecraftClient client, BlockPos floor) {
        Screen previous = client.currentScreen;
        BetterMovingConfigScreen screen = new BetterMovingConfigScreen(previous);
        try {
            client.setScreen(screen);
            var getList = GuiListBase.class.getDeclaredMethod("getListWidget");
            getList.setAccessible(true);
            WidgetListConfigOptions list = (WidgetListConfigOptions) getList.invoke(screen);
            list.getSearchBarWidget().setSearchOpen(true);
            for (char character : "virtualPlatform".toCharArray()) {
                list.onCharTyped(character, 0);
            }
            list.refreshEntries();
            var widgetsField = WidgetListBase.class.getDeclaredField("listWidgets");
            widgetsField.setAccessible(true);
            List<?> widgets = (List<?>) widgetsField.get(list);
            WidgetConfigOption heightWidget = widgets.stream().map(WidgetConfigOption.class::cast)
                    .filter(widget -> widget.getEntry().getConfig() == BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT)
                    .findFirst().orElseThrow(() -> new AssertionError("Height field is missing"));
            var fieldMember = WidgetConfigOptionBase.class.getDeclaredField("textField");
            fieldMember.setAccessible(true);
            GuiTextFieldGeneric field = ((TextFieldWrapper<?>) fieldMember.get(heightWidget)).getTextField();
            close("GUI displays actual height", platformHeight(), Double.parseDouble(field.getText()));
            field.setFocused(true);
            field.setText(Double.toString(floor.getY() - 1.625));
            check(heightWidget.onKeyTyped(GLFW.GLFW_KEY_ENTER, 0, 0), "Enter did not apply height");
            close("GUI edits platform height", floor.getY() - 1.625, platformHeight());

            var subWidgets = WidgetContainer.class.getDeclaredField("subWidgets");
            subWidgets.setAccessible(true);
            for (var action : List.of(
                    BetterMovingConfigs.VIRTUAL_PLATFORM_UP, BetterMovingConfigs.VIRTUAL_PLATFORM_DOWN)) {
                WidgetConfigOption actionWidget = widgets.stream().map(WidgetConfigOption.class::cast)
                        .filter(widget -> widget.getEntry().getConfig() == action)
                        .findFirst().orElseThrow(() -> new AssertionError("Height action row is missing"));
                ButtonBase button = ((List<?>) subWidgets.get(actionWidget)).stream()
                        .filter(ButtonBase.class::isInstance).map(ButtonBase.class::cast)
                        .findFirst().orElseThrow(() -> new AssertionError("Height action arrow is missing"));
                double before = platformHeight();
                check(screen.onMouseClicked(button.getX() + 1, button.getY() + 1, 0),
                        "Arrow click was not handled");
                close("Arrow changes height", before + (action == BetterMovingConfigs.VIRTUAL_PLATFORM_UP ? 1 : -1),
                        platformHeight());
                heightWidget.render(0, 0, false, new DrawContext(client, client.getBufferBuilders().getEntityVertexConsumers()));
                close("Visible field follows arrow", platformHeight(), Double.parseDouble(field.getText()));
            }

            field.setText("NaN");
            heightWidget.applyNewValueToConfig();
            close("Invalid GUI input restores actual height", platformHeight(), Double.parseDouble(field.getText()));
            field.setText("unfinished");
            VirtualPlatform.shiftHeight(1.0);
            double changed = platformHeight();
            client.setScreen(previous);
            close("Closing the screen preserves the latest height", changed, platformHeight());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not inspect MaLiLib height controls", e);
        } finally {
            client.setScreen(previous);
        }
    }

    private static double platformHeight() {
        return BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.getDoubleValue();
    }

    private static void verifyVoidProtectionPlatform(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;
        int bottomY = client.world.getBottomY();
        int voidY = bottomY - 64;
        BlockPos bottomArea = floor.withY(bottomY);
        BlockPos voidArea = floor.withY(voidY);
        for (BlockPos pos : BlockPos.iterate(
                bottomArea.add(-2, 0, -2), bottomArea.add(2, 3, 2))) {
            client.world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        for (BlockPos pos : BlockPos.iterate(
                voidArea.add(-2, 0, -2), voidArea.add(2, 3, 2))) {
            client.world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }

        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(false);
        player.setPosition(floor.getX() + 0.5, bottomY + 2.0, floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.setOnGround(false);
        player.move(MovementType.SELF, new Vec3d(0.0, -100.0, 0.0));
        close("Disabled void protection allows falling below the void boundary", bottomY - 98.0, player.getY());

        player.setPosition(floor.getX() + 0.5, bottomY + 2.0, floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.setOnGround(false);
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -100.0, 0.0));
        close("Void protection stops at the world's void damage boundary", voidY, player.getY());
        check(player.isOnGround() && player.verticalCollision,
                "Void protection must create ordinary ground collision");
        check(client.world.getBlockState(voidArea).isAir(), "Void protection created a world block");

        ArmorStandEntity other = new ArmorStandEntity(client.world, player.getX(), bottomY + 2.0, player.getZ());
        other.move(MovementType.SELF, new Vec3d(0.0, -100.0, 0.0));
        close("Void protection changed another entity", bottomY - 98.0, other.getY());

        player.setPosition(floor.getX() + 0.5, bottomY + 4.0, floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.setOnGround(false);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -10.0, 0.0));
        close("Virtual platform remains independent of void protection", bottomY + 4.0, player.getY());

        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        player.setPosition(floor.getX() + 0.5, bottomY + 2.0, floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.setOnGround(false);
        client.player = null;
        try {
            VoidProtectionPlatform.tick(client);
        } finally {
            client.player = player;
        }
        VoidProtectionPlatform.tick(client);
        player.move(MovementType.SELF, new Vec3d(0.0, -100.0, 0.0));
        close("Void protection rebinds after a player session change", voidY, player.getY());
        BetterMovingConfigs.VOID_PROTECTION_PLATFORM.setBooleanValue(false);
    }

    private static void verifyFixedHeightAndIsolation(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;
        resetPlayer(client, floor);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.25, 0.0));
        close("Disabled platform allows falling", floor.getY() - 0.25, player.getY());

        resetPlayer(client, floor);
        double height = floor.getY() + 0.375;
        player.setPosition(player.getX(), height, player.getZ());
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.25, 0.0));
        close("Exact captured feet height", height, player.getY());
        check(player.isOnGround() && player.verticalCollision, "Platform must cause ordinary ground collision");
        check(!player.getAbilities().flying && !player.hasNoGravity(), "Platform must not enable flight");
        check(client.world.getBlockState(player.getBlockPos().down()).isAir(), "Platform created a world block");
        check(client.world.isSpaceEmpty(player, player.getBoundingBox().offset(0.0, -0.5, 0.0)),
                "Platform leaked into ordinary world collision queries");
        HitResult hit = client.world.raycast(new RaycastContext(
                player.getPos().add(0.0, 1.0, 0.0), player.getPos().add(0.0, -2.0, 0.0),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        check(hit.getType() == HitResult.Type.MISS, "Platform became an interaction target");

        ArmorStandEntity other = new ArmorStandEntity(client.world, player.getX(), height, player.getZ());
        other.move(MovementType.SELF, new Vec3d(0.0, -0.25, 0.0));
        close("Other entities remain unaffected", height - 0.25, other.getY());

        player.move(MovementType.SELF, new Vec3d(0.0, 1.0, 0.0));
        close("Platform permits upward movement", height + 1.0, player.getY());
        player.move(MovementType.SELF, new Vec3d(2.0, -2.0, 2.0));
        close("Jump returns to fixed platform height", height, player.getY());
        Vec3d before = player.getPos();
        player.move(MovementType.SELF, new Vec3d(24.0, -100.0, 24.0));
        close("Fast diagonal motion X", before.x + 24.0, player.getX());
        close("Fast diagonal motion Z", before.z + 24.0, player.getZ());
        close("Fast downward collision", height, player.getY());
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
    }

    private static void verifyBoatSupport(MinecraftClient client, BlockPos floor) {
        for (BoatEntity.Type type : BoatEntity.Type.values()) {
            verifyBoatMovement(client, floor, false, type);
            verifyBoatMovement(client, floor, true, type);
        }
        verifyBoatIsolation(client, floor);
        verifyServerBoatIsolation(client, floor);
        BetterMovingClient.LOGGER.info("Virtual platform boat checks passed: all boat and chest boat types, "
                + "sliding, paddling, mounted activation, toggling, dismounting, remote and server isolation");
    }

    private static void verifyBoatMovement(
            MinecraftClient client, BlockPos floor, boolean chest, BoatEntity.Type type) {
        ClientPlayerEntity player = client.player;
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        BoatEntity boat = chest
                ? new ChestBoatEntity(client.world, player.getX(), floor.getY() + 1.0, player.getZ())
                : new BoatEntity(client.world, player.getX(), floor.getY() + 1.0, player.getZ());
        boat.setVariant(type);
        try {
            check(player.startRiding(boat, true), "Could not mount the platform test boat");
            boat.move(MovementType.SELF, new Vec3d(2.0, -2.0, 0.0));
            close("Locally ridden boat fell through the virtual platform", floor.getY(), boat.getY());
            check(boat.isOnGround() && boat.verticalCollision, "Boat did not collide with the virtual platform");
            close("Platform blocked boat sliding", floor.getX() + 2.5, boat.getX());

            boat.setYaw(-90.0F);
            boat.setVelocity(0.3, 0.0, 0.0);
            boat.setInputs(false, false, true, false);
            double startX = boat.getX();
            for (int tick = 0; tick < 12; tick++) {
                boat.tick();
                boat.updatePassengerPosition(player);
                close("Boat sank while paddling on the platform", floor.getY(), boat.getY());
                check(boat.isOnGround(), "Boat lost ground collision while paddling");
            }
            check(boat.getX() > startX + 0.1, "Platform stopped boat movement input");
            check(client.world.isSpaceEmpty(boat, boat.getBoundingBox().offset(0.0, -0.5, 0.0)),
                    "Boat platform leaked into ordinary world collision queries");

            // Retoggling while seated must capture the hull height, not the passenger offset.
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
            boat.setPosition(floor.getX() + 0.5, floor.getY() + 0.375, floor.getZ() + 0.5);
            boat.setVelocity(Vec3d.ZERO);
            boat.updatePassengerPosition(player);
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
            close("Mounted activation synchronizes height field", floor.getY() + 0.375, platformHeight());
            boat.move(MovementType.SELF, new Vec3d(1.0, -1.0, 1.0));
            close("Mounted activation did not capture the hull height", floor.getY() + 0.375, boat.getY());
            boat.move(MovementType.SELF, new Vec3d(0.0, 1.0, 0.0));
            boat.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
            close("Boat did not return to the fixed platform", floor.getY() + 0.375, boat.getY());

            player.stopRiding();
            player.setPosition(floor.getX() + 0.5, floor.getY() + 1.0, floor.getZ() + 0.5);
            player.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
            close("Dismounting changed the fixed platform", floor.getY() + 0.375, player.getY());
            boat.move(MovementType.SELF, new Vec3d(0.0, -0.5, 0.0));
            close("An empty boat was still supported", floor.getY() - 0.125, boat.getY());

            boat.setPosition(floor.getX() + 0.5, floor.getY() + 0.375, floor.getZ() + 0.5);
            check(player.startRiding(boat, true), "Could not remount the platform test boat");
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
            boat.move(MovementType.SELF, new Vec3d(0.0, -0.5, 0.0));
            close("Disabling did not restore boat falling", floor.getY() - 0.125, boat.getY());
        } finally {
            player.stopRiding();
            boat.discard();
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        }
    }

    private static void verifyBoatIsolation(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        BoatEntity boat = new BoatEntity(client.world, player.getX(), floor.getY() + 1.0, player.getZ());
        OtherClientPlayerEntity remote = new OtherClientPlayerEntity(client.world, player.getGameProfile());
        try {
            boat.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
            close("Platform affected an empty boat", floor.getY() - 1.0, boat.getY());
            boat.setPosition(player.getX(), floor.getY() + 1.0, player.getZ());
            check(remote.startRiding(boat, true), "Could not mount the remote driver");
            check(player.startRiding(boat, true), "Could not mount the local passenger");
            boat.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
            close("Platform affected a remotely driven boat", floor.getY() - 1.0, boat.getY());
        } finally {
            player.stopRiding();
            remote.stopRiding();
            boat.discard();
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        }
    }

    private static void verifyServerBoatIsolation(MinecraftClient client, BlockPos floor) {
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        try {
            client.getServer().submit(() -> {
                BoatEntity boat = new BoatEntity(client.getServer().getOverworld(),
                        floor.getX() + 0.5, floor.getY() + 1.0, floor.getZ() + 0.5);
                try {
                    boat.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
                    close("Virtual platform changed server boat movement", floor.getY() - 1.0, boat.getY());
                } finally {
                    boat.discard();
                }
            }).join();
        } finally {
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        }
    }

    private static List<Sample> measure(
            MinecraftClient client, BlockPos floor, boolean virtual, Motion motion) {
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        setFloor(client, floor, !virtual);
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(virtual);
        ClientPlayerEntity player = client.player;
        player.move(MovementType.SELF, new Vec3d(0.0, -0.1, 0.0));
        check(player.isOnGround(), "Test surface did not support the player");
        // Let vanilla establish its normal standing velocity before recording movement.
        for (int tick = 0; tick < 2; ++tick) {
            player.baseTick();
            player.tickMovement();
        }
        Vec3d start = player.getPos();
        List<Sample> samples = new ArrayList<>();
        for (int tick = 0; tick < 32; ++tick) {
            client.options.forwardKey.setPressed(true);
            client.options.sprintKey.setPressed(motion == Motion.SPRINT || motion == Motion.SPRINT_JUMP);
            client.options.sneakKey.setPressed(motion == Motion.SNEAK);
            client.options.jumpKey.setPressed(motion == Motion.SPRINT_JUMP && tick == 0);
            player.setSprinting(motion == Motion.SPRINT || motion == Motion.SPRINT_JUMP);
            player.baseTick();
            player.tickMovement();
            samples.add(new Sample(player.getPos().subtract(start), player.getVelocity(), player.isOnGround()));
        }
        releaseKeys(client);
        check(samples.get(31).position.x > 0.1, "Player did not move on the " + motion + " surface");
        if (motion == Motion.SPRINT_JUMP) {
            check(samples.stream().anyMatch(sample -> sample.position.y > 1.0 && !sample.onGround),
                    "Sprint jump did not leave the surface");
            check(samples.get(31).onGround, "Sprint jump did not land back on the surface");
        } else {
            check(samples.stream().allMatch(Sample::onGround),
                    motion + " lost ground contact on " + (virtual ? "virtual platform" : "stone ground"));
        }
        return samples;
    }

    private static void verifyObstacles(MinecraftClient client, BlockPos floor) {
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        setFloor(client, floor, false);
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        ClientPlayerEntity player = client.player;
        for (int y = 0; y < 3; ++y) {
            client.world.setBlockState(floor.east().up(y), Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        player.move(MovementType.SELF, new Vec3d(2.0, -0.1, 0.0));
        check(player.getX() < floor.getX() + 1.0 && player.horizontalCollision, "Real wall collision was lost");
        for (int y = 0; y < 3; ++y) {
            client.world.setBlockState(floor.east().up(y), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        resetPlayer(client, floor);
        client.world.setBlockState(floor.up(2), Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
        player.move(MovementType.SELF, new Vec3d(0.0, 1.0, 0.0));
        check(player.getY() < floor.getY() + 0.3 && player.verticalCollision, "Real ceiling collision was lost");
        client.world.setBlockState(floor.up(2), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        resetPlayer(client, floor);
        client.world.setBlockState(floor.east(), Blocks.STONE_SLAB.getDefaultState(), Block.NOTIFY_LISTENERS);
        player.move(MovementType.SELF, new Vec3d(1.0, -0.1, 0.0));
        close("Step up on a real slab", floor.getY() + 0.5, player.getY());
        player.move(MovementType.SELF, new Vec3d(1.0, 0.0, 0.0));
        player.move(MovementType.SELF, new Vec3d(0.0, -1.0, 0.0));
        close("Return from real step to virtual floor", floor.getY(), player.getY());
        client.world.setBlockState(floor.east(), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
    }

    private static void verifyFluidModes(MinecraftClient client, BlockPos floor) {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
            resetPlayer(client, floor);
            for (BlockPos pos : BlockPos.iterate(floor.add(-1, 0, -1), floor.add(1, 2, 1))) {
                client.world.setBlockState(pos, Blocks.LAVA.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
            BetterMovingConfigs.IGNORE_FLUID_PHYSICS.setBooleanValue(true);
            BetterMovingConfigs.LAVA_FLUID_MODE.setOptionListValue(model);
            BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
            client.player.baseTick();
            client.player.travel(Vec3d.ZERO);
            client.player.travel(Vec3d.ZERO);
            close("Platform support with " + model + " in lava", floor.getY(), client.player.getY());
            check(!client.player.getAbilities().flying, "Fluid combination enabled flight");
        }
        BetterMovingConfigs.IGNORE_FLUID_PHYSICS.setBooleanValue(false);
        for (BlockPos pos : BlockPos.iterate(floor.add(-1, 0, -1), floor.add(1, 2, 1))) {
            client.world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void verifyToggleAndSessionReset(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.5, 0.0));
        close("Disabling restores falling immediately", floor.getY() - 0.5, player.getY());
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.5, 0.0));
        close("Re-enabling captures the new height", floor.getY() - 0.5, player.getY());

        client.player = null;
        try {
            VirtualPlatform.tick(client);
        } finally {
            client.player = player;
        }
        player.setPosition(player.getX(), floor.getY() + 2.25, player.getZ());
        VirtualPlatform.tick(client);
        player.move(MovementType.SELF, new Vec3d(0.0, -1.0, 0.0));
        close("New player session captures a fresh height", floor.getY() + 2.25, player.getY());
    }

    private static void verifyMiningIgnoresVirtualPlatform(MinecraftClient client, BlockPos floor) {
        ClientPlayerEntity player = client.player;

        setFloor(client, floor, false);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        resetPlayer(client, floor);
        player.setOnGround(false);
        float airborneSpeed = player.getBlockBreakingSpeed(Blocks.STONE.getDefaultState());

        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.1, 0.0));
        check(player.isOnGround(), "Virtual platform did not establish ground contact for mining check");
        float virtualPlatformSpeed = player.getBlockBreakingSpeed(Blocks.STONE.getDefaultState());
        close("Virtual platform changed air mining speed", airborneSpeed, virtualPlatformSpeed);

        setFloor(client, floor, true);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
        resetPlayer(client, floor);
        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(true);
        player.move(MovementType.SELF, new Vec3d(0.0, -0.1, 0.0));
        check(player.isOnGround(), "Real floor did not establish ground contact for mining check");
        float realFloorSpeed = player.getBlockBreakingSpeed(Blocks.STONE.getDefaultState());
        check(realFloorSpeed > virtualPlatformSpeed,
                "Real floor mining speed was reduced to virtual-platform air speed");

        BetterMovingConfigs.VIRTUAL_PLATFORM.setBooleanValue(false);
    }

    private static void resetPlayer(MinecraftClient client, BlockPos floor) {
        releaseKeys(client);
        ClientPlayerEntity player = client.player;
        player.setPosition(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
        player.setVelocity(Vec3d.ZERO);
        player.setYaw(-90.0F);
        player.setPitch(0.0F);
        player.setOnGround(false);
        player.setNoGravity(false);
        player.setSwimming(false);
        player.setSneaking(false);
        player.setSprinting(false);
        player.setPose(EntityPose.STANDING);
        player.getAbilities().flying = false;
        player.fallDistance = 0.0F;
        player.baseTick();
    }

    private static void releaseKeys(MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.sprintKey.setPressed(false);
        client.options.sneakKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
    }

    private static void clearArea(MinecraftClient client, BlockPos floor) {
        for (BlockPos pos : BlockPos.iterate(floor.add(-16, -3, -4), floor.add(16, 5, 4))) {
            client.world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void setFloor(MinecraftClient client, BlockPos floor, boolean solid) {
        for (BlockPos pos : BlockPos.iterate(floor.add(-16, -1, -4), floor.add(16, -1, 4))) {
            client.world.setBlockState(pos, (solid ? Blocks.STONE : Blocks.AIR).getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void compareSamples(String label, Sample expected, Sample actual) {
        close(label + " X", expected.position.x, actual.position.x);
        close(label + " Y", expected.position.y, actual.position.y);
        close(label + " Z", expected.position.z, actual.position.z);
        close(label + " velocity X", expected.velocity.x, actual.velocity.x);
        close(label + " velocity Y", expected.velocity.y, actual.velocity.y);
        close(label + " velocity Z", expected.velocity.z, actual.velocity.z);
        check(expected.onGround == actual.onGround, label + " ground state mismatch");
    }

    private static void close(String label, double expected, double actual) {
        check(Math.abs(expected - actual) <= TOLERANCE, label + ": expected " + expected + " but got " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private enum Motion {
        WALK, SPRINT, SNEAK, SPRINT_JUMP
    }

    private record Sample(Vec3d position, Vec3d velocity, boolean onGround) {
    }
}
