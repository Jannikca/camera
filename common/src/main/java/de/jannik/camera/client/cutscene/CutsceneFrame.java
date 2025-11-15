package de.jannik.camera.client.cutscene;

import net.minecraft.world.phys.Vec3;

public class CutsceneFrame {
    public final boolean forward;
    public final boolean back;
    public final boolean left;
    public final boolean right;
    public final boolean jump;
    public final boolean sneak;
    public final boolean sprint;
    public final boolean attack;
    public final boolean use;

    public final float yaw;
    public final float pitch;
    public final Vec3 position;

    public CutsceneFrame(boolean forward, boolean back, boolean left, boolean right,
                         boolean jump, boolean sneak, boolean sprint,
                         boolean attack, boolean use,
                         float yaw, float pitch, Vec3 position) {
        this.forward = forward;
        this.back = back;
        this.left = left;
        this.right = right;
        this.jump = jump;
        this.sneak = sneak;
        this.sprint = sprint;
        this.attack = attack;
        this.use = use;
        this.yaw = yaw;
        this.pitch = pitch;
        this.position = position;
    }
}

