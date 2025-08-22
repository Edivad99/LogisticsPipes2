package logisticspipes.interfaces;

import java.util.Map;
import java.util.Set;
import logisticspipes.utils.item.ItemIdentifier;
import net.minecraft.world.item.ItemStack;

public interface IInventoryUtil {

  int itemCount(ItemIdentifier item);

  Map<ItemIdentifier, Integer> getItemsAndCount();

  @Deprecated
  default ItemStack getSingleItem(ItemIdentifier item) {
    return getMultipleItems(item, 1);
  }

  ItemStack getMultipleItems(ItemIdentifier item, int count);

  /**
   * Checks to see if the item is inside the inventory. Used by the PolymorphicItemSink
   * This includes slots that are limited to one item type but don't contain any items.
   *
   * @param item The item to check
   * @return true if the item is inside the inventory
   */
  boolean containsUndamagedItem(ItemIdentifier item);

  /**
   * Inventory space count which terminates when space for max items are
   * found.
   *
   * @return spaces found. If this is less than max, then there are only
   * spaces for that amount.
   * @param stack
   */
  int roomForItem(ItemStack stack);

  Set<ItemIdentifier> getItems();

  //IInventory adapter
  int getSizeInventory();

  ItemStack getStackInSlot(int slot);

  ItemStack decrStackSize(int slot, int amount);
}
