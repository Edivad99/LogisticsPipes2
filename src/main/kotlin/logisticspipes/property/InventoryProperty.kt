package logisticspipes.property

import net.minecraft.world.Container

interface InventoryProperty<T : Container> : Property<T>, Container {

  override fun copyProperty(): InventoryProperty<out T>
}
