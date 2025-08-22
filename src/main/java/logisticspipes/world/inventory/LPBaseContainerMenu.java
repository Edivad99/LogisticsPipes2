package logisticspipes.world.inventory;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.property.IBitSet;
import logisticspipes.property.InventoryProperty;
import logisticspipes.util.FuzzyFlag;
import logisticspipes.world.inventory.slot.FuzzyItemSlot;
import logisticspipes.world.inventory.slot.GhostItemSlot;
import logisticspipes.world.inventory.slot.GhostSlot;
import logisticspipes.world.inventory.slot.PhantomSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class LPBaseContainerMenu<M extends LogisticsModule> extends AbstractContainerMenu {

  protected final int slotSize = 18;

  private final List<Slot> playerHotbarSlots = new ArrayList<>();
  private final List<Slot> playerBackpackSlots = new ArrayList<>();
  private final Map<Slot, InventoryProperty<?>> directSlotPropertyMap = new HashMap<>();
  protected final M module;

  protected LPBaseContainerMenu(MenuType<?> menuType, int containerId, M module) {
    super(menuType, containerId);
    this.module = module;
  }

  /**
   * Add container-specific's DummySlots to the Container's slot list.
   * This should be implemented in a per-container basis.
   * @param overlayInventory  dummy inventory from which the slots will be grabbed.
   * @param startX            starting leftmost position.
   * @param startY            starting bottommost position.
   * @return the list of added lots.
   */
  abstract List<GhostSlot> addDummySlotsToContainer(Container overlayInventory,
      @Nullable InventoryProperty<?> baseProperty, int startX, int startY);

  /**
   * Add DummySlot to the Container's slot list.
   * @param dummyInventoryIn slot's inventory.
   * @param slotId id to be given to the slot
   */
  protected GhostItemSlot addGhostItemSlotToContainer(Container dummyInventoryIn,
      @Nullable InventoryProperty<?> baseProperty, int slotId, int posX, int posY) {
    var slot = new GhostItemSlot(dummyInventoryIn, slotId, posX, posY);
    this.addSlot(slot);
    if (baseProperty != null) {
      directSlotPropertyMap.put(slot, baseProperty);
    }
    return slot;
  }

  protected FuzzyItemSlot addFuzzyItemSlotToContainer(Container dummyInventoryIn,
      @Nullable InventoryProperty<?> baseProperty, int slotId, int posX, int posY,
      EnumSet<FuzzyFlag> usedFlags, Supplier<IBitSet> flagGetter) {
    var slot = new FuzzyItemSlot(dummyInventoryIn, slotId, posX, posY, usedFlags, flagGetter);
    this.addSlot(slot);
    if (baseProperty != null) {
      directSlotPropertyMap.put(slot, baseProperty);
    }
    return slot;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    return null;
  }
}
