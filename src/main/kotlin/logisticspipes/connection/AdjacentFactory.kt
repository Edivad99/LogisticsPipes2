package logisticspipes.connection

import logisticspipes.fromkotlin.WorldCoordinatesWrapper
import logisticspipes.pipes.basic.CoreRoutedPipe
import logisticspipes.proxy.SimpleServiceLocator
import logisticspipes.utils.ConnectionType
import net.minecraft.core.Direction

object AdjacentFactory {
  fun createAdjacentCache(parent: CoreRoutedPipe): Adjacent {
    val connectedTileEntities = WorldCoordinatesWrapper(parent.container!!).connectedTileEntities()
      .filter { SimpleServiceLocator.pipeInformationManager.isNotAPipe(it.blockEntity) && !parent.isSideBlocked(it.direction, false) }

    // FIXME: container.canPipeConnect(neighbor.getTileEntity(), neighbor.getDirection()))
    // the above will check InventoryUtil.getSizeInventory() > 0 (which is wrong)
    // it is similar to SimpleServiceLocator.pipeInformationManager.isNotAPipe
    return when {
      connectedTileEntities.isEmpty() -> NoAdjacent
      // FIXME: check when to use FLUID/ITEM/UNDEFINED
      connectedTileEntities.size == 1 -> SingleAdjacent(parent, connectedTileEntities[0].direction, ConnectionType.UNDEFINED)
      else -> DynamicAdjacent(parent, arrayOfNulls<ConnectionType>(Direction.entries.size).also { arr ->
        connectedTileEntities.forEach { neighbor -> arr[neighbor.direction.get3DDataValue()] = ConnectionType.UNDEFINED }
      })
    }
  }
}
