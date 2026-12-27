package fr.sorcellerie;

import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = Sorcellerie.MODID, dist = Dist.CLIENT)
public class SorcellerieClient {
    public SorcellerieClient(IEventBus modEventBus) {
        modEventBus.addListener(SorcellerieClient::renderers);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModCreatures.MANDRAKE.get(), SilverfishRenderer::new);
    }
}
