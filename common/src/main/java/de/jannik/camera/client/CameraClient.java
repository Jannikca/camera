package de.jannik.camera.client;

import de.jannik.camera.client.cutscene.CutsceneManager;
import de.jannik.camera.network.Network;
import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Client-side initialization
 */
@Environment(EnvType.CLIENT)
public class CameraClient {

    public static void init() {
        // Register client tick for playback tick logic (chunk loading etc.)
        ClientTickEvent.CLIENT_POST.register(minecraft -> CutsceneManager.get().onClientTick());
        // Register networking handlers
        Network.registerClient();
    }
}
