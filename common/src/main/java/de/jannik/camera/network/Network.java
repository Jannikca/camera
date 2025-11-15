package de.jannik.camera.network;

import de.jannik.camera.Camera;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Unit;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import io.netty.buffer.Unpooled;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Network {
    public static final ResourceLocation FOCUS_CHUNK = new ResourceLocation(Camera.MOD_ID, "focus_chunk");
    public static final ResourceLocation PLAYBACK_TOGGLE = new ResourceLocation(Camera.MOD_ID, "playback_toggle");

    private static final Map<UUID, GameType> PREV_GAMEMODE = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<ChunkPos>> FORCED = new ConcurrentHashMap<>();
    private static final TicketType<Unit> CAMERA_TICKET = TicketType.create("camera:cutscene", Comparator.comparingInt(u -> 0));

    public static void registerCommon() {
        // Focus chunk receiver
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, FOCUS_CHUNK, (FriendlyByteBuf buf, NetworkManager.PacketContext ctx) -> {
            int cx = buf.readInt();
            int cz = buf.readInt();
            int radius = buf.readVarInt();
            ctx.queue(() -> handleFocusChunk(cx, cz, radius, (ServerPlayer) ctx.getPlayer()));
        });
        // Playback toggle receiver
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PLAYBACK_TOGGLE, (FriendlyByteBuf buf, NetworkManager.PacketContext ctx) -> {
            boolean playing = buf.readBoolean();
            ctx.queue(() -> handlePlaybackToggle(playing, (ServerPlayer) ctx.getPlayer()));
        });
    }

    public static void registerClient() {
        // No client receivers yet
    }

    // Client helpers
    public static void sendFocusChunk(int cx, int cz, int radius) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeInt(cx);
        buf.writeInt(cz);
        buf.writeVarInt(radius);
        NetworkManager.sendToServer(FOCUS_CHUNK, buf);
    }

    public static void sendPlaybackToggle(boolean playing) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBoolean(playing);
        NetworkManager.sendToServer(PLAYBACK_TOGGLE, buf);
    }

    // Server handlers
    private static void handleFocusChunk(int cx, int cz, int radius, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Set<ChunkPos> set = FORCED.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                ChunkPos pos = new ChunkPos(cx + dx, cz + dz);
                if (set.add(pos)) {
                    level.getChunkSource().addRegionTicket(CAMERA_TICKET, pos, 2, Unit.INSTANCE);
                }
            }
        }
    }

    private static void handlePlaybackToggle(boolean playing, ServerPlayer player) {
        if (playing) {
            PREV_GAMEMODE.putIfAbsent(player.getUUID(), player.gameMode.getGameModeForPlayer());
            player.setGameMode(GameType.SPECTATOR);
        } else {
            GameType prev = PREV_GAMEMODE.remove(player.getUUID());
            if (prev != null) player.setGameMode(prev);
            cleanupTickets(player);
        }
    }

    private static void cleanupTickets(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Set<ChunkPos> set = FORCED.remove(player.getUUID());
        if (set != null) {
            for (ChunkPos pos : set) {
                level.getChunkSource().removeRegionTicket(CAMERA_TICKET, pos, 2, Unit.INSTANCE);
            }
        }
    }
}
