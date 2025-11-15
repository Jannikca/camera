package de.jannik.camera.forge.client;

import de.jannik.camera.client.CameraClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "camera", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CameraForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        CameraClient.init();
    }
}

