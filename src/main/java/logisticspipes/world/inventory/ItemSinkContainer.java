package logisticspipes.world.inventory;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import logisticspipes.modules.ModuleItemSink;
import logisticspipes.property.BitSetProperty;
import logisticspipes.property.InventoryProperty;
import logisticspipes.property.layer.PropertyLayer;
import logisticspipes.property.layer.PropertyOverlay;
import logisticspipes.property.layer.PropertyOverlayInventoryAdapter;
import logisticspipes.util.FuzzyFlag;
import logisticspipes.utils.item.ItemIdentifierInventory;
import logisticspipes.world.inventory.slot.GhostSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class ItemSinkContainer extends LPBaseContainerMenu<ModuleItemSink> {

  private final PropertyOverlay<ItemIdentifierInventory, ? extends InventoryProperty<ItemIdentifierInventory>> filterInventoryOverlay;
  private final PropertyLayer propertyLayer;
  private final boolean isFuzzy;
  private final ItemStack moduleInHand;

  private final EnumSet<FuzzyFlag> flags = EnumSet.of(FuzzyFlag.IGNORE_NBT, FuzzyFlag.IGNORE_DAMAGE);
  private final PropertyOverlay<BitSet, BitSetProperty> fuzzyFlagOverlay;
  private final List<GhostSlot> filterSlots;

  public ItemSinkContainer(int containerId, ModuleItemSink module,
      PropertyOverlay<ItemIdentifierInventory, ? extends InventoryProperty<ItemIdentifierInventory>> filterInventoryOverlay,
      PropertyLayer propertyLayer, boolean isFuzzy, ItemStack moduleInHand) {
    super(LogisticsPipesMenuTypes.BASIC_PIPE_2.get(), containerId, module);
    this.filterInventoryOverlay = filterInventoryOverlay; // FIXME: property layer should not be passed into the container, it is a client GUI thing
    this.propertyLayer = propertyLayer;
    this.isFuzzy = isFuzzy;
    this.moduleInHand = moduleInHand;
    this.fuzzyFlagOverlay = propertyLayer.overlay(this.module.fuzzyFlags);
    this.filterSlots = this.addDummySlotsToContainer(
        new PropertyOverlayInventoryAdapter<>(filterInventoryOverlay), module.filterInventory, 0, 0);
  }

  @Override
  List<GhostSlot> addDummySlotsToContainer(Container overlayInventory,
      @Nullable InventoryProperty<?> baseProperty, int startX, int startY) {
    var filterSlots = new ArrayList<GhostSlot>();
    for (int column = 0; column < 9; column++) {
      if (isFuzzy) {
        int finalColumn = column;
        filterSlots.add(this.addFuzzyItemSlotToContainer(overlayInventory, baseProperty, column,
            startX + column * slotSize, startY, flags, () ->
                fuzzyFlagOverlay.read(p -> p.get(finalColumn * 4, finalColumn * 4 + 3))));
      } else {
        filterSlots.add(this.addGhostItemSlotToContainer(overlayInventory, baseProperty, column,
            startX + column * slotSize, startY));
      }
    }
    return filterSlots;
  }

  @Override
  public boolean stillValid(Player player) {
    return true;
  }
}
