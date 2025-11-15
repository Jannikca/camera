package de.jannik.camera;


import de.jannik.camera.command.CameraCommands;
import de.jannik.camera.network.Network;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Camera {
    public static final String MOD_ID = "camera";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        LOGGER.info("Initializing Camera Mod...");

        // Register network channels common side
        Network.registerCommon();
        // Register commands (server and client dispatcher via Architectury)
        CameraCommands.register();

        LOGGER.info("Camera Mod initialized successfully!");
    }
}
