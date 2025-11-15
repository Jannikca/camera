package de.jannik.camera.fabric.client;

import de.jannik.camera.client.CameraClient;
import net.fabricmc.api.ClientModInitializer;

public final class CameraFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CameraClient.init();
    }
}


