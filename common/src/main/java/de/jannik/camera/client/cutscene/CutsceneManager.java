package de.jannik.camera.client.cutscene;

import de.jannik.camera.network.Network;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CutsceneManager {
    private static final CutsceneManager INSTANCE = new CutsceneManager();

    public static CutsceneManager get() { return INSTANCE; }

    private final List<CutsceneFrame> frames = new ArrayList<>();
    private boolean recording = false;
    private boolean playing = false;
    private int tick = 0;
    private GameType prevGameType = null;

    private CutsceneManager() {
    }

    public void startRecording() {
        frames.clear();
        recording = true;
        playing = false;
        tick = 0;
        toast("Aufnahme gestartet");
    }

    public void stopRecording() {
        recording = false;
        // Öffne Benennungs-UI mit einer Kopie der Frames - auf dem Render Thread!
        Minecraft mc = Minecraft.getInstance();
        java.util.List<CutsceneFrame> framesCopy = new java.util.ArrayList<>(frames);
        mc.execute(() -> {
            Screen parent = mc.screen;
            mc.setScreen(new NameRecordingScreen(parent, framesCopy));
        });
        toast("Aufnahme gestoppt: " + frames.size() + " Ticks");
    }


    public void startPlayback() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || frames.isEmpty()) return;
        playing = true;
        recording = false;
        tick = 0;
        if (mc.gameMode != null) {
            prevGameType = mc.gameMode.getPlayerMode();
            mc.gameMode.setLocalMode(GameType.SPECTATOR);
        }
        applyFrame(frames.get(0));
        // inform server
        Network.sendPlaybackToggle(true);
        toast("Cutscene gestartet");
    }

    public void stopPlayback() {
        Minecraft mc = Minecraft.getInstance();
        playing = false;
        tick = 0;
        if (mc.player != null && prevGameType != null && mc.gameMode != null) {
            mc.gameMode.setLocalMode(prevGameType);
        }
        prevGameType = null;
        // inform server
        Network.sendPlaybackToggle(false);
        toast("Cutscene beendet");
    }

    public boolean isRecording() { return recording; }
    public boolean isPlaying() { return playing; }

    public void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;

        if (recording) {
            var options = mc.options;
            CutsceneFrame frame = new CutsceneFrame(
                    options.keyUp.isDown(),
                    options.keyDown.isDown(),
                    options.keyLeft.isDown(),
                    options.keyRight.isDown(),
                    options.keyJump.isDown(),
                    options.keyShift.isDown(),
                    options.keySprint.isDown(),
                    options.keyAttack.isDown(),
                    options.keyUse.isDown(),
                    p.getYRot(),
                    p.getXRot(),
                    p.position()
            );
            frames.add(frame);
            tick++;
        } else if (playing) {
            suppressInputs();

            if (tick >= frames.size()) {
                stopPlayback();
                return;
            }
            CutsceneFrame frame = frames.get(tick);
            applyFrame(frame);
            if (tick % 10 == 0) {
                BlockPos c = BlockPos.containing(frame.position);
                int cx = c.getX() >> 4;
                int cz = c.getZ() >> 4;
                Network.sendFocusChunk(cx, cz, 3);
            }
            tick++;
        }
    }

    private void suppressInputs() {
        Minecraft mc = Minecraft.getInstance();
        var o = mc.options;
        o.keyUp.setDown(false);
        o.keyDown.setDown(false);
        o.keyLeft.setDown(false);
        o.keyRight.setDown(false);
        o.keyJump.setDown(false);
        o.keyShift.setDown(false);
        o.keySprint.setDown(false);
        o.keyAttack.setDown(false);
        o.keyUse.setDown(false);
    }

    public void play(java.util.List<CutsceneFrame> frames) {
        if (frames == null || frames.isEmpty()) return;
        this.frames.clear();
        this.frames.addAll(frames);
        startPlayback();
    }

    private void applyFrame(CutsceneFrame frame) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;

        // Für ultra-smooth Bewegung: Catmull-Rom Spline-Interpolation zwischen Frames
        if (tick > 0 && tick < frames.size() - 1) {
            // Hol dir 4 Frames für Catmull-Rom: p0, p1 (current), p2 (next), p3
            CutsceneFrame p0 = frames.get(Math.max(0, tick - 1));
            CutsceneFrame p1 = frame; // current
            CutsceneFrame p2 = frames.get(tick + 1);
            CutsceneFrame p3 = frames.get(Math.min(frames.size() - 1, tick + 2));

            // Interpoliere mit t=0.5 für smooth Bewegung zwischen Frames
            float t = 0.5f;

            // Position Interpolation (Catmull-Rom)
            double x = catmullRom(p0.position.x, p1.position.x, p2.position.x, p3.position.x, t);
            double y = catmullRom(p0.position.y, p1.position.y, p2.position.y, p3.position.y, t);
            double z = catmullRom(p0.position.z, p1.position.z, p2.position.z, p3.position.z, t);

            // Rotation Interpolation (mit Winkel-Wrapping für Yaw)
            float yaw = catmullRomAngle(p0.yaw, p1.yaw, p2.yaw, p3.yaw, t);
            float pitch = catmullRom(p0.pitch, p1.pitch, p2.pitch, p3.pitch, t);

            p.setPos(x, y, z);
            p.setYRot(yaw);
            p.setXRot(pitch);

            // Old-Werte für Sub-Tick-Rendering
            p.yRotO = yaw;
            p.xRotO = pitch;
        } else {
            // An den Rändern: direkt setzen
            p.setPos(frame.position.x, frame.position.y, frame.position.z);
            p.setYRot(frame.yaw);
            p.setXRot(frame.pitch);
            p.yRotO = frame.yaw;
            p.xRotO = frame.pitch;
        }

        // Bewegung vollständig beruhigen
        p.setDeltaMovement(0.0, 0.0, 0.0);
        p.input.forwardImpulse = 0.0f;
        p.input.leftImpulse = 0.0f;
        p.input.jumping = false;
        p.input.shiftKeyDown = false;
        p.setSprinting(false);
    }

    // Catmull-Rom Spline für smooth Interpolation
    private static double catmullRom(double p0, double p1, double p2, double p3, float t) {
        double t2 = t * t;
        double t3 = t2 * t;

        return 0.5 * (
            (2 * p1) +
            (-p0 + p2) * t +
            (2*p0 - 5*p1 + 4*p2 - p3) * t2 +
            (-p0 + 3*p1 - 3*p2 + p3) * t3
        );
    }

    private static float catmullRom(float p0, float p1, float p2, float p3, float t) {
        return (float) catmullRom((double)p0, (double)p1, (double)p2, (double)p3, t);
    }

    // Catmull-Rom für Winkel (mit Wrapping)
    private static float catmullRomAngle(float a0, float a1, float a2, float a3, float t) {
        // Normalisiere alle Winkel relativ zu a1
        float d0 = wrapDegrees(a0 - a1);
        float d2 = wrapDegrees(a2 - a1);
        float d3 = wrapDegrees(a3 - a1);

        // Interpoliere die Deltas
        float interpolatedDelta = catmullRom(d0, 0f, d2, d3, t);

        // Addiere zurück zu a1
        return a1 + interpolatedDelta;
    }

    private static float wrapDegrees(float angle) {
        angle = angle % 360.0f;
        if (angle >= 180.0f) angle -= 360.0f;
        if (angle < -180.0f) angle += 360.0f;
        return angle;
    }

    public void clear() {
        frames.clear();
    }

    private static void toast(String msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("[Camera] " + msg), true);
        if (mc.level != null) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F));
    }
}
