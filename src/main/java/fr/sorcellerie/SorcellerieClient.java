package fr.sorcellerie;

import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = Sorcellerie.MODID, dist = Dist.CLIENT)
public class SorcellerieClient {
    public SorcellerieClient(IEventBus modEventBus) {
        modEventBus.addListener(SorcellerieClient::renderers);
        modEventBus.addListener(SorcellerieClient::screens);
    }

    private static void screens(RegisterMenuScreensEvent event) {
        event.register(ModMachines.OVEN_MENU.get(), MachineScreen::new);
        event.register(ModMachines.DISTILLERY_MENU.get(), MachineScreen::new);
        event.register(ModMachines.SPINNING_MENU.get(), MachineScreen::new);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModCreatures.MANDRAKE.get(), SilverfishRenderer::new);
    }
}
