package de.jannik.camera.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import de.jannik.camera.client.cutscene.CutsceneManager;
import de.jannik.camera.client.cutscene.RecordingManager;
import de.jannik.camera.client.cutscene.SelectRecordingScreen;
import de.jannik.camera.network.Network;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class CameraCommands {

    public static void register() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registryAccess, selection) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("cam")
                        .then(Commands.literal("record")
                                .then(Commands.literal("start").executes(ctx -> onRecordStart(ctx.getSource())))
                                .then(Commands.literal("stop").executes(ctx -> onRecordStop(ctx.getSource())))
                        )
                        .then(Commands.literal("play")
                                .executes(ctx -> onPlay(ctx.getSource(), null))
                                .then(Commands.argument("name", StringArgumentType.greedyString()).executes(ctx -> onPlay(ctx.getSource(), StringArgumentType.getString(ctx, "name"))))
                        )
                        .then(Commands.literal("stopplay").executes(ctx -> onStopPlay(ctx.getSource())))
                        .then(Commands.literal("clear").executes(ctx -> onClear(ctx.getSource())))
                        .then(Commands.literal("list").executes(ctx -> onList(ctx.getSource())))
                        .then(Commands.literal("rename")
                                .then(Commands.argument("old", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                        .then(Commands.argument("new", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                                .executes(ctx -> onRename(ctx.getSource(),
                                                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "old"),
                                                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "new"))))
                                )
                        )
        );
    }

    private static int onRecordStart(CommandSourceStack src) {
        runClient(() -> CutsceneManager.get().startRecording());
        src.sendSuccess(() -> Component.literal("[Camera] Recording started (client)"), false);
        return 1;
    }

    private static int onRecordStop(CommandSourceStack src) {
        runClient(() -> CutsceneManager.get().stopRecording());
        src.sendSuccess(() -> Component.literal("[Camera] Recording stopped (client)"), false);
        return 1;
    }

    private static int onPlay(CommandSourceStack src, String name) {
        runClient(() -> {
            if (name == null || name.isBlank()) {
                // Open selection GUI - auf dem Render Thread!
                var mc = net.minecraft.client.Minecraft.getInstance();
                mc.execute(() -> {
                    mc.setScreen(new SelectRecordingScreen(mc.screen));
                });
            } else {
                var rec = RecordingManager.get().get(name);
                if (rec != null) {
                    CutsceneManager.get().play(rec.frames);
                    Network.sendPlaybackToggle(true);
                } else {
                    src.sendFailure(Component.literal("[Camera] Aufnahme nicht gefunden: " + name));
                }
            }
        });
        src.sendSuccess(() -> Component.literal("[Camera] Playback triggered (client)"), false);
        return 1;
    }

    private static int onStopPlay(CommandSourceStack src) {
        runClient(() -> {
            CutsceneManager.get().stopPlayback();
            Network.sendPlaybackToggle(false);
        });
        src.sendSuccess(() -> Component.literal("[Camera] Playback stopped (client)"), false);
        return 1;
    }

    private static int onClear(CommandSourceStack src) {
        runClient(() -> CutsceneManager.get().clear());
        src.sendSuccess(() -> Component.literal("[Camera] Frames cleared (client)"), false);
        return 1;
    }

    private static int onList(CommandSourceStack src) {
        final java.util.List<String> names = new java.util.ArrayList<>();
        runClient(() -> {
            names.addAll(RecordingManager.get().names());
        });
        if (names.isEmpty()) {
            src.sendSuccess(() -> Component.literal("[Camera] Keine Aufnahmen gespeichert."), false);
        } else {
            src.sendSuccess(() -> Component.literal("[Camera] Gespeicherte Aufnahmen (" + names.size() + "):"), false);
            for (String name : names) {
                src.sendSuccess(() -> Component.literal("  - " + name), false);
            }
        }
        return 1;
    }

    private static int onRename(CommandSourceStack src, String oldName, String newName) {
        final boolean ok[] = {false};
        runClient(() -> {
            boolean res = RecordingManager.get().rename(oldName, newName);
            ok[0] = res;
        });
        if (ok[0]) {
            src.sendSuccess(() -> Component.literal("[Camera] Umbenannt: '" + oldName + "' -> '" + newName + "'"), false);
        } else {
            src.sendFailure(Component.literal("[Camera] Konnte nicht umbenennen. Verfügbar: " + String.join(", ", RecordingManager.get().names())));
        }
        return ok[0] ? 1 : 0;
    }

    private static void runClient(Runnable r) {
        try {
            r.run();
        } catch (Throwable ignored) {
        }
    }
}
