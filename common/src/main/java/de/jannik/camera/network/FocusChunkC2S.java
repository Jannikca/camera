package de.jannik.camera.network;

import net.minecraft.network.FriendlyByteBuf;

public class FocusChunkC2S {
    public final int cx, cz;
    public final int radius;
    public FocusChunkC2S(int cx, int cz, int radius) { this.cx = cx; this.cz = cz; this.radius = radius; }
    public FocusChunkC2S(FriendlyByteBuf buf) { this.cx = buf.readInt(); this.cz = buf.readInt(); this.radius = buf.readVarInt(); }
    public void write(FriendlyByteBuf buf) { buf.writeInt(cx); buf.writeInt(cz); buf.writeVarInt(radius); }
}

