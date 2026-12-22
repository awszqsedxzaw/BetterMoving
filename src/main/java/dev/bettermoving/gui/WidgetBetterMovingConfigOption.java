package dev.bettermoving.gui;

import dev.bettermoving.config.BetterMovingConfigs;
import dev.bettermoving.physics.VirtualPlatform;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import net.minecraft.client.gui.DrawContext;

final class WidgetBetterMovingConfigOption extends WidgetConfigOption {
    WidgetBetterMovingConfigOption(
            int x, int y, int width, int height, int labelWidth, int configWidth,
            ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
            WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addHotkeyConfigElements(
            int x, int y, int configWidth, String configName, IHotkey hotkey) {
        boolean up = hotkey == BetterMovingConfigs.VIRTUAL_PLATFORM_UP;
        if (up || hotkey == BetterMovingConfigs.VIRTUAL_PLATFORM_DOWN) {
            ButtonGeneric move = new ButtonGeneric(
                    x, y + 2, up ? MaLiLibIcons.ARROW_UP : MaLiLibIcons.ARROW_DOWN,
                    up ? BetterMovingConfigs.VIRTUAL_PLATFORM_UP.getComment()
                            : BetterMovingConfigs.VIRTUAL_PLATFORM_DOWN.getComment());
            addButton(move, (button, mouseButton) -> VirtualPlatform.shiftHeight(up ? 1.0 : -1.0));
            x += 22;
            configWidth -= 22;
        }
        super.addHotkeyConfigElements(x, y, configWidth, configName, hotkey);
    }

    @Override
    public boolean hasPendingModifications() {
        synchronizeHeight();
        return super.hasPendingModifications();
    }

    @Override
    public void applyNewValueToConfig() {
        synchronizeHeight();
        super.applyNewValueToConfig();
        if (isHeightField()) {
            this.textField.getTextField().setText(this.lastAppliedValue);
        }
    }

    @Override
    public void render(int mouseX, int mouseY, boolean selected, DrawContext drawContext) {
        synchronizeHeight();
        super.render(mouseX, mouseY, selected, drawContext);
    }

    private boolean isHeightField() {
        return this.wrapper.getConfig() == BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT
                && this.textField != null;
    }

    private void synchronizeHeight() {
        if (isHeightField()) {
            String actual = BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT.getStringValue();
            // Refresh before pending edits are applied, including when the screen closes.
            if (!actual.equals(this.lastAppliedValue)) {
                this.textField.getTextField().setText(actual);
                this.lastAppliedValue = actual;
            }
        }
    }
}
