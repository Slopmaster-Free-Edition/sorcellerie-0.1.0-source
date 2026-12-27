package fr.sorcellerie;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private final Identifier texture;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        String name = switch (menu.kind) {
            case OVEN -> "witches_oven";
            case DISTILLERY -> "distillery";
            default -> "spinning_wheel";
        };
        texture = Identifier.fromNamespaceAndPath(Sorcellerie.MODID, "textures/gui/" + name + ".png");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        part(graphics, 0, 0, 0, 0, 176, 166);
        int progress = menu.progress();
        int duration = Math.max(1, menu.duration());
        switch (menu.kind) {
            case OVEN -> {
                if (progress > 0) {
                    part(graphics, 56, 36, 176, 0, 14, 14);
                    part(graphics, 80, 21, 176, 14, progress * 23 / duration, 17);
                }
            }
            case DISTILLERY -> {
                if (progress > 0) {
                    part(graphics, 68, 17, 176, 31, progress * 37 / duration, 31);
                    int bubbles = progress % 27 + 1;
                    part(graphics, 34, 49 - bubbles, 186, 28 - bubbles, 10, bubbles);
                }
                if (menu.missingAltar()) {
                    part(graphics, 80, 54, 197, 0, 9, 9);
                }
            }
            default -> {
                if (progress > 0) {
                    part(graphics, 80, 21, 176, 14, progress * 23 / duration, 17);
                }
            }
        }
    }

    private void part(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + x, topPos + y, u, v, width, height, 256, 256);
    }
}
