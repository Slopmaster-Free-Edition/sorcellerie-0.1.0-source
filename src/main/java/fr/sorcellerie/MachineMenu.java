package fr.sorcellerie;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slots placed on the machine textures. Container indices are those of MachineBlockEntity. */
public class MachineMenu extends AbstractContainerMenu {
    final MachineBlock.Kind kind;
    private final Container container;
    private final ContainerData data;
    private final int machineSlots;

    public MachineMenu(MenuType<?> type, int containerId, Inventory inventory, MachineBlock.Kind kind,
            Container container, ContainerData data) {
        super(type, containerId);
        this.kind = kind;
        this.container = container;
        this.data = data;
        switch (kind) {
            case OVEN -> {
                input(0, 56, 17);
                input(18, 56, 53);
                input(26, 83, 53);
                output(13, 118, 21);
                output(16, 118, 53);
            }
            case DISTILLERY -> {
                input(1, 48, 16);
                input(2, 48, 34);
                input(3, 16, 24);
                input(18, 48, 54);
                output(7, 110, 16);
                output(8, 128, 16);
                output(16, 110, 34);
                output(17, 128, 34);
            }
            default -> {
                input(1, 56, 20);
                input(9, 56, 53);
                input(11, 74, 53);
                input(19, 92, 53);
                output(10, 118, 21);
            }
        }
        machineSlots = slots.size();
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, 9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
        addDataSlots(data);
    }

    /** Client side: empty copies that the server fills. */
    static MachineMenu client(MenuType<?> type, int containerId, Inventory inventory, MachineBlock.Kind kind) {
        return new MachineMenu(type, containerId, inventory, kind, new SimpleContainer(27), new SimpleContainerData(3));
    }

    private void input(int containerIndex, int x, int y) {
        addSlot(new Slot(container, containerIndex, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return MachineBlockEntity.accepts(kind, containerIndex, stack);
            }
        });
    }

    private void output(int containerIndex, int x, int y) {
        addSlot(new Slot(container, containerIndex, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    int progress() {
        return data.get(0);
    }

    int duration() {
        return data.get(1);
    }

    /** Remaining fuel, 0 to 1000. */
    int flame() {
        return data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < machineSlots
                ? moveItemStackTo(stack, machineSlots, slots.size(), true)
                : moveItemStackTo(stack, 0, machineSlots, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
