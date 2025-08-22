package logisticspipes.property

import logisticspipes.inventory.IItemIdentifierInventory
import logisticspipes.inventory.SlotAccess
import logisticspipes.utils.item.ItemIdentifierInventory
import logisticspipes.utils.item.ItemIdentifierStack
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import java.util.concurrent.CopyOnWriteArraySet

class ItemIdentifierInventoryProperty(private val inv: ItemIdentifierInventory, override val tagKey: String) :
  InventoryProperty<ItemIdentifierInventory>, IItemIdentifierInventory by inv, Collection<ItemIdentifierStack> {

  override val slotAccess: SlotAccess = object : SlotAccess by inv.slotAccess {
    override fun mergeSlots(intoSlot: Int, fromSlot: Int) =
      inv.slotAccess.mergeSlots(intoSlot, fromSlot).alsoIChanged()
  }

  override val propertyObservers: CopyOnWriteArraySet<ObserverCallback<ItemIdentifierInventory>> =
    CopyOnWriteArraySet()

  override val size: Int = containerSize

  override fun removeItem(slot: Int, amount: Int): ItemStack = inv.removeItem(slot, amount).alsoIChanged()

  override fun removeItemNoUpdate(index: Int): ItemStack = inv.removeItemNoUpdate(index).alsoIChanged()

  override fun setItem(index: Int, stack: ItemStack) = inv.setItem(index, stack).alsoIChanged()

  override fun setInventorySlotContents(i: Int, itemstack: ItemIdentifierStack?) =
    inv.setInventorySlotContents(i, itemstack).alsoIChanged()

  override fun handleItemIdentifierList(allItems: Collection<ItemIdentifierStack>) =
    inv.handleItemIdentifierList(allItems).alsoIChanged()

  override fun clearContent() = inv.clearContent().alsoIChanged()

  override fun recheckStackLimit() = inv.recheckStackLimit().alsoIChanged()

  override fun clearInventorySlotContents(i: Int) = inv.clearInventorySlotContents(i).alsoIChanged()

  override fun deserializeNBT(provider: HolderLookup.Provider, nbt: CompoundTag) {
    if (nbt.contains(tagKey)) {
      inv.deserializeNBT(provider, nbt).alsoIChanged()
    }
  }

  override fun serializeNBT(provider: HolderLookup.Provider) = inv.serializeNBT(provider)

  override fun copyValue(): ItemIdentifierInventory = ItemIdentifierInventory(inv)

  override fun copyProperty(): ItemIdentifierInventoryProperty = ItemIdentifierInventoryProperty(copyValue(), tagKey)

  override fun contains(element: ItemIdentifierStack): Boolean = inv.itemCount(element.item) >= element.stackSize

  override fun containsAll(elements: Collection<ItemIdentifierStack>): Boolean =
    inv.itemsAndCount.let { items ->
      elements.all { items[it.item]?.run { compareTo(it.stackSize) >= 0 } == true }
  }

  override fun iterator(): Iterator<ItemIdentifierStack> =
    inv.itemsAndCount.map { it.key.makeStack(it.value) }.iterator()


}
