package dev.waypoints;

import java.util.OptionalDouble;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class SettingsScreen extends Screen {
    private ButtonWidget enabledButton;
    private ButtonWidget keyButton;
    private DelaySlider slider;
    private ButtonWidget randomButton;
    private TextFieldWidget maxField;
    private TextFieldWidget field;
    private boolean capturing;
    private boolean syncing;

    public SettingsScreen() {
        super(Text.literal("WayPoints"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 100;
        enabledButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            WayPointsClient.setEnabled(client, !WayPointsClient.config.enabled);
            refreshLabels();
        }).dimensions(x, y, 200, 20).build());
        keyButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            capturing = true;
            refreshLabels();
        }).dimensions(x, y + 24, 200, 20).build());
        slider = addDrawableChild(new DelaySlider(x, y + 48));
        field = addDrawableChild(new TextFieldWidget(textRenderer, x, y + 72, 200, 20, Text.literal("Delay in ms")));
        field.setText(Delay.format(WayPointsClient.config.delayMs));
        field.setChangedListener(text -> {
            OptionalDouble value = Delay.parse(text);
            // Apply in-range values while typing; out-of-range ones are clamped on Enter or close.
            if (!syncing && value.isPresent() && value.getAsDouble() >= Delay.MIN && value.getAsDouble() <= Delay.MAX) {
                WayPointsClient.config.delayMs = value.getAsDouble();
                slider.show(value.getAsDouble());
            }
        });
        randomButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            WayPointsClient.config.randomDelay = !WayPointsClient.config.randomDelay;
            refreshLabels();
        }).dimensions(x, y + 96, 200, 20).build());
        maxField = addDrawableChild(new TextFieldWidget(textRenderer, x, y + 120, 200, 20, Text.literal("Maximum delay in ms")));
        maxField.setText(Delay.format(WayPointsClient.config.maxDelayMs));
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 188, 200, 20).build());
        refreshLabels();
    }

    private void refreshLabels() {
        randomButton.setMessage(Text.literal("Random delay: " + (WayPointsClient.config.randomDelay ? "ON" : "OFF")));
        maxField.visible = WayPointsClient.config.randomDelay;
        enabledButton.setMessage(Text.literal("Swapping: " + (WayPointsClient.config.enabled ? "ON" : "OFF")));
        keyButton.setMessage(capturing
                ? Text.literal("Press a key (Esc cancels)")
                : Text.literal("Activation key: ").append(WayPointsClient.toggleKey.getBoundKeyLocalizedText()));
    }

    private void commitField() {
        Delay.parse(maxField.getText())
                .ifPresent(v -> WayPointsClient.config.maxDelayMs = Delay.clamp(v));
        maxField.setText(Delay.format(WayPointsClient.config.maxDelayMs));
        OptionalDouble value = Delay.parse(field.getText());
        if (value.isPresent()) WayPointsClient.config.delayMs = Delay.clamp(value.getAsDouble());
        syncing = true;
        field.setText(Delay.format(WayPointsClient.config.delayMs));
        syncing = false;
        slider.show(WayPointsClient.config.delayMs);
    }

    private void bind(InputUtil.Key key) {
        WayPointsClient.toggleKey.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        client.options.write();
        capturing = false;
        refreshLabels();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (capturing) {
            if (input.isEscape() || WayPointsClient.menuKey.matchesKey(input)) {
                capturing = false;
                refreshLabels();
            } else {
                bind(InputUtil.fromKeyCode(input));
            }
            return true;
        }
        if (WayPointsClient.menuKey.matchesKey(input)) {
            close();
            return true;
        }
        if (input.isEnter() && (field.isFocused() || maxField.isFocused())) {
            commitField();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (capturing) {
            // Left and right click are reserved; they cancel capture.
            if (click.button() > 1) {
                bind(InputUtil.Type.MOUSE.createFromCode(click.button()));
            } else {
                capturing = false;
                refreshLabels();
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = width / 2;
        int y = height / 2 - 100;
        context.drawCenteredTextWithShadow(textRenderer, title, cx, y - 16, 0xFFFFFFFF);
        String[] help = {
            "Range 0.010 - 10 ms. Random: between the two boxes.",
            "It is a minimum: slot 1 returns on the next frame check.",
            "Ticks, the OS and input handling limit precision."
        };
        for (int i = 0; i < help.length; i++) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(help[i]), cx, y + 148 + i * 12, 0xFFAAAAAA);
        }
    }

    @Override
    public void removed() {
        commitField();
        WayPointsClient.config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private final class DelaySlider extends SliderWidget {
        DelaySlider(int x, int y) {
            super(x, y, 200, 20, Text.empty(), Delay.toSlider(WayPointsClient.config.delayMs));
            updateMessage();
        }

        void show(double ms) {
            value = Delay.toSlider(ms);
            setMessage(Text.literal("Input delay: " + Delay.format(ms) + " ms"));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Input delay: " + Delay.format(WayPointsClient.config.delayMs) + " ms"));
        }

        @Override
        protected void applyValue() {
            WayPointsClient.config.delayMs = Delay.fromSlider(value);
            syncing = true;
            field.setText(Delay.format(WayPointsClient.config.delayMs));
            syncing = false;
        }
    }
}
