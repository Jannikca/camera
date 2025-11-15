package de.jannik.camera.network;

import net.minecraft.network.FriendlyByteBuf;

public class PlaybackToggleC2S {
    public final boolean playing;
    public PlaybackToggleC2S(boolean playing) { this.playing = playing; }
    public PlaybackToggleC2S(FriendlyByteBuf buf) { this.playing = buf.readBoolean(); }
    public void write(FriendlyByteBuf buf) { buf.writeBoolean(playing); }
}

