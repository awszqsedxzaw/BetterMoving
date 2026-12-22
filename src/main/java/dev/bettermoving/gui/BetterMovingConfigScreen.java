package dev.bettermoving.gui;

import dev.bettermoving.BetterMovingClient;
import dev.bettermoving.config.BetterMovingConfigs;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;

public final class BetterMovingConfigScreen extends GuiConfigsBase {
    public BetterMovingConfigScreen(Screen parent) {
        super(10, 50, BetterMovingClient.MOD_ID, parent, "bettermoving.gui.title");
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs() {
        return ConfigOptionWrapper.createFor(BetterMovingConfigs.GUI_OPTIONS);
    }

    @Override
    protected WidgetListConfigOptions createListWidget(int listX, int listY) {
        return new WidgetListConfigOptions(
                listX, listY, getBrowserWidth(), getBrowserHeight(), getConfigWidth(),
                0.0F, useKeybindSearch(), this) {
            @Override
            protected WidgetConfigOption createListEntryWidget(
                    int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper wrapper) {
                return new WidgetBetterMovingConfigOption(
                        x, y, this.browserEntryWidth, this.browserEntryHeight,
                        this.maxLabelWidth, this.configWidth, wrapper, listIndex, this.parent, this);
            }
        };
    }

    @Override
    protected int getConfigWidth() {
        return 200;
    }
}
