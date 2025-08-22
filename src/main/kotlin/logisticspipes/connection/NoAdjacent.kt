package logisticspipes.connection

import logisticspipes.utils.ConnectionType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import java.util.Optional

object NoAdjacent : Adjacent {

  override fun connectedPos(): Map<BlockPos, ConnectionType> = emptyMap()
  override fun get(direction: Direction): ConnectionType? = null
  override fun optionalGet(direction: Direction): Optional<ConnectionType> = Optional.empty()
  override fun neighbors(): Map<NeighborBlockEntity<BlockEntity>, ConnectionType> = emptyMap()
  override fun inventories(): List<NeighborBlockEntity<BlockEntity>> = emptyList()
  override fun fluidTanks(): List<NeighborBlockEntity<BlockEntity>> = emptyList()
  override fun toString(): String = "NoAdjacent"
}
