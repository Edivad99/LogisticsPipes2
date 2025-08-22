package logisticspipes.modules

import logisticspipes.connection.NeighborBlockEntity
import logisticspipes.connection.getInventoryUtil
import logisticspipes.connection.sneakyInsertion
import logisticspipes.interfaces.IInventoryUtil
import logisticspipes.interfaces.IPipeServiceProvider
import logisticspipes.interfaces.ISlotUpgradeManager
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity

fun IPipeServiceProvider.availableSneakyInventories(sneakyDirection: Direction?): List<IInventoryUtil?> =
  sneakyDirection?.let {
    availableAdjacent.inventories().map { adjacent ->
      adjacent.sneakyInsertion().from(sneakyDirection).getInventoryUtil()
    }
  } ?: availableInventories()

fun IPipeServiceProvider.availableSneakyInventories(upgradeManager: ISlotUpgradeManager): List<IInventoryUtil?> =
  availableAdjacent.inventories().map { adjacent -> adjacent.sneakyInsertion().from(upgradeManager).getInventoryUtil() }

fun IPipeServiceProvider.availableInventories(): List<IInventoryUtil?> =
  availableAdjacent.inventories().map(NeighborBlockEntity<BlockEntity>::getInventoryUtil)
