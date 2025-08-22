package logisticspipes.inventory

import logisticspipes.interfaces.IClientInformationProvider
import logisticspipes.interfaces.ISimpleInventoryEventHandler
import logisticspipes.utils.item.ItemIdentifier
import logisticspipes.utils.item.ItemIdentifierStack
import net.minecraft.util.Tuple
import net.minecraft.world.Container

interface IItemIdentifierInventory : Container, IClientInformationProvider {
  val itemsAndCount: Map<ItemIdentifier, Int>
  val slotAccess: SlotAccess
  fun getIDStackInSlot(i: Int): ItemIdentifierStack?
  fun setInventorySlotContents(i: Int, itemstack: ItemIdentifierStack?)
  fun containsItem(item: ItemIdentifier?): Boolean
  fun handleItemIdentifierList(allItems: Collection<ItemIdentifierStack>)
  fun addListener(listener: ISimpleInventoryEventHandler)
  fun removeListener(listener: ISimpleInventoryEventHandler)
  fun containsUndamagedItem(item: ItemIdentifier): Boolean
  fun containsExcludeNBTItem(item: ItemIdentifier): Boolean
  fun containsUndamagedExcludeNBTItem(item: ItemIdentifier): Boolean
  fun itemCount(item: ItemIdentifier): Int
  fun contents(): Iterable<Tuple<ItemIdentifierStack, Int>>
  fun recheckStackLimit()
  fun clearInventorySlotContents(i: Int)
}
