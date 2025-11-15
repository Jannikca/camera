package de.jannik.camera.forge;

import de.jannik.camera.Camera;
import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

@Mod(Camera.MOD_ID)
public final class CameraForge {
    public CameraForge(IEventBus modEventBus) {
        // Submit our event bus to let Architectury API register our content on the right time.
        EventBuses.registerModEventBus(Camera.MOD_ID, modEventBus);

        // Run our common setup.
        Camera.init();
    }
}
