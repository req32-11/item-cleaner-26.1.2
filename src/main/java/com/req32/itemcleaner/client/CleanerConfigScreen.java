package com.req32.itemcleaner.client;

import com.req32.itemcleaner.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CleanerConfigScreen extends Screen {

    private final Screen parent;
    private Button toggleButton;

    public CleanerConfigScreen(Screen parent) {
        super(Component.translatable("itemcleaner.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config cfg = Config.get();
        int centerX = this.width / 2;
        int top = this.height / 4;

        this.toggleButton = Button.builder(toggleLabel(), button -> {
            Config current = Config.get();
            current.enabled = !current.enabled;
            Config.save();
            ItemCleanerClient.TRACKER.reset();
            button.setMessage(toggleLabel());
        }).bounds(centerX - 105, top, 210, 20).build();
        addRenderableWidget(this.toggleButton);

        addRenderableWidget(new RangeSlider(centerX - 105, top + 26, 210, 20, cfg.rangeBlocks));
        addRenderableWidget(new CountdownSlider(centerX - 105, top + 52, 210, 20, cfg.countdownSeconds));

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(centerX - 105, top + 100, 210, 20).build());
    }

    private static Component toggleLabel() {
        boolean on = Config.get().enabled;
        return Component.translatable("itemcleaner.config.enabled",
                Component.translatable(on ? "itemcleaner.config.on" : "itemcleaner.config.off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g, mouseX, mouseY, a);

        int centerX = this.width / 2;
        int top = this.height / 4;
        g.centeredText(this.font, this.title, centerX, top - 34, 0xFFFFFFFF);
        g.centeredText(this.font, Component.translatable("itemcleaner.config.hint"),
                centerX, top + 82, 0xFFA0A0A0);
    }

    @Override
    public void onClose() {
        Config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static class RangeSlider extends AbstractSliderButton {
        private static final int MIN = 16;
        private static final int MAX = 512;
        private static final int STEP = 16;

        RangeSlider(int x, int y, int width, int height, int blocks) {
            super(x, y, width, height, Component.empty(), toProgress(blocks));
            updateMessage();
        }

        private static double toProgress(int blocks) {
            int clamped = Math.max(MIN, Math.min(MAX, blocks));
            return (double) (clamped - MIN) / (double) (MAX - MIN);
        }

        private int blocks() {
            int steps = (int) Math.round(this.value * (MAX - MIN) / (double) STEP);
            int blocks = MIN + steps * STEP;
            return Math.max(MIN, Math.min(MAX, blocks));
        }

        @Override
        protected void updateMessage() {
            int blocks = blocks();
            setMessage(Component.translatable("itemcleaner.config.range", blocks, blocks));
        }

        @Override
        protected void applyValue() {
            Config.get().rangeBlocks = blocks();
            Config.save();
        }
    }

    private static class CountdownSlider extends AbstractSliderButton {
        private static final int MIN = 3;
        private static final int MAX = 60;

        CountdownSlider(int x, int y, int width, int height, int seconds) {
            super(x, y, width, height, Component.empty(),
                    (double) (Math.max(MIN, Math.min(MAX, seconds)) - MIN) / (double) (MAX - MIN));
            updateMessage();
        }

        private int seconds() {
            int seconds = MIN + (int) Math.round(this.value * (MAX - MIN));
            return Math.max(MIN, Math.min(MAX, seconds));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("itemcleaner.config.countdown", seconds()));
        }

        @Override
        protected void applyValue() {
            Config.get().countdownSeconds = seconds();
            Config.save();
        }
    }
}