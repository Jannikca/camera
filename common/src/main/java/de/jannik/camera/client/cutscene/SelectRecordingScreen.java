package de.jannik.camera.client.cutscene;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class SelectRecordingScreen extends Screen {
    private final Screen parent;
    private ListWidget list;

    public SelectRecordingScreen(Screen parent) {
        super(Component.literal("Aufnahme auswählen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Maus freigeben - wichtig für Sichtbarkeit
        if (this.minecraft != null && this.minecraft.mouseHandler != null) {
            System.out.println("[Camera SelectRecordingScreen] UNLOCKING Maus in init()");
            this.minecraft.mouseHandler.releaseMouse();
            System.out.println("[Camera SelectRecordingScreen] Maus isMouseGrabbed: " + this.minecraft.mouseHandler.isMouseGrabbed());
        }

        list = new ListWidget(minecraft, width, height, 40, height - 70, 20);
        for (String n : RecordingManager.get().names()) {
            list.addItem(new Entry(n));
        }
        addWidget(list);
        addRenderableWidget(Button.builder(Component.literal("Spielen"), b -> playSelected()).bounds(width/2 - 100, height - 60, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Abbrechen"), b -> onClose()).bounds(width/2 - 100, height - 35, 200, 20).build());
    }

    @Override
    public void tick() {
        super.tick();
        // Stelle sicher dass Maus frei bleibt
        if (this.minecraft != null && this.minecraft.mouseHandler != null) {
            boolean wasGrabbed = this.minecraft.mouseHandler.isMouseGrabbed();
            if (wasGrabbed) {
                System.out.println("[Camera SelectRecordingScreen] UNLOCKING Maus in tick() - war grabbed!");
                this.minecraft.mouseHandler.releaseMouse();
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        list.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void playSelected() {
        Entry e = list.getSelected();
        if (e != null) {
            Recording rec = RecordingManager.get().get(e.name);
            if (rec != null) {
                CutsceneManager.get().play(rec.frames);
                onClose();
            }
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    class ListWidget extends ObjectSelectionList<Entry> {
        public ListWidget(Minecraft mc, int width, int height, int top, int bottom, int itemHeight) {
            super(mc, width, height, top, bottom, itemHeight);
        }
        public void addItem(SelectRecordingScreen.Entry e) { this.addEntry(e); }
    }

    class Entry extends ObjectSelectionList.Entry<Entry> {
        final String name;
        Entry(String name) { this.name = name; }
        @Override public Component getNarration() { return Component.literal(name); }
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int i, int y, int x, int w, int h, int mouseX, int mouseY, boolean hovered, float delta) {
            g.drawString(font, name, x + 4, y + 6, 0xFFFFFF, false);
        }
        @Override public boolean mouseClicked(double mx, double my, int button) {
            list.setSelected(this);
            return true;
        }
    }
}
