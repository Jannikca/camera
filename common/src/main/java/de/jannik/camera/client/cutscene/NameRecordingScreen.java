package de.jannik.camera.client.cutscene;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

@Environment(EnvType.CLIENT)
public class NameRecordingScreen extends Screen {
    private final java.util.List<CutsceneFrame> frames;
    private EditBox nameBox;
    private final Screen parent;

    public NameRecordingScreen(Screen parent, java.util.List<CutsceneFrame> frames) {
        super(Component.literal("Aufnahme benennen"));
        this.frames = new ArrayList<>(frames);
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Maus freigeben - wichtig für Sichtbarkeit
        if (this.minecraft != null && this.minecraft.mouseHandler != null) {
            System.out.println("[Camera NameRecordingScreen] UNLOCKING Maus in init()");
            this.minecraft.mouseHandler.releaseMouse();
            System.out.println("[Camera NameRecordingScreen] Maus isMouseGrabbed: " + this.minecraft.mouseHandler.isMouseGrabbed());
        }

        int w = 200;
        int h = 20;
        int x = (this.width - w) / 2;
        int y = this.height / 3;
        nameBox = new EditBox(this.font, x, y, w, h, Component.literal("Name"));
        nameBox.setValue(RecordingManager.get().uniqueName("Aufnahme"));
        addRenderableWidget(nameBox);
        setInitialFocus(nameBox);
        nameBox.setFocused(true);
        addRenderableWidget(Button.builder(Component.literal("Speichern"), b -> save())
                .bounds(x, y + 30, 95, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Abbrechen"), b -> onClose())
                .bounds(x + 105, y + 30, 95, 20).build());
    }

    @Override
    public void tick() {
        super.tick();
        // Stelle sicher dass Maus frei bleibt
        if (this.minecraft != null && this.minecraft.mouseHandler != null) {
            boolean wasGrabbed = this.minecraft.mouseHandler.isMouseGrabbed();
            if (wasGrabbed) {
                System.out.println("[Camera NameRecordingScreen] UNLOCKING Maus in tick() - war grabbed!");
                this.minecraft.mouseHandler.releaseMouse();
            }
        }
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 3 - 30, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void save() {
        String name = nameBox.getValue().trim();
        if (name.isEmpty()) {
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            name = "timestamp-" + stamp;
        }
        name = RecordingManager.get().uniqueName(name);
        RecordingManager.get().put(new Recording(name, this.frames));
        onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
