package logisticspipes.property.layer

import logisticspipes.property.InventoryProperty
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

class PropertyOverlayInventoryAdapter<T : Container, out P : InventoryProperty<T>>(
  private val propertyOverlay: PropertyOverlay<T, P>) : Container {

  override fun getContainerSize(): Int = propertyOverlay.read { it.containerSize }

  override fun isEmpty(): Boolean = propertyOverlay.read { it.isEmpty }

  /**
   * @return the item stack at the given slot.
   * DO NOT MODIFY THE RETURNED STACK. HANDLE IT AS IMMUTABLE.
   */
  override fun getItem(slot: Int): ItemStack = propertyOverlay.read { it.getItem(slot) }

  override fun removeItem(slot: Int, amount: Int): ItemStack =
    propertyOverlay.write { it.removeItem(slot, amount) }

  override fun removeItemNoUpdate(slot: Int): ItemStack =
    propertyOverlay.write { it.removeItemNoUpdate(slot) }

  override fun setItem(slot: Int, stack: ItemStack) =
    propertyOverlay.write { it.setItem(slot, stack) }

  override fun setChanged() = propertyOverlay.write { it.setChanged() }

  override fun stillValid(player: Player): Boolean = propertyOverlay.read { it.stillValid(player) }

  override fun clearContent() = propertyOverlay.write { it.clearContent() }
}
