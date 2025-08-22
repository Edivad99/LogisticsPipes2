package logisticspipes.connection

import logisticspipes.pipes.basic.CoreRoutedPipe
import logisticspipes.utils.ConnectionType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import java.util.Optional

class SingleAdjacent(private val parent: CoreRoutedPipe, val dir: Direction, private val adjacentType: ConnectionType) : Adjacent {

  override fun connectedPos(): Map<BlockPos, ConnectionType> =
    mapOf(parent.pos.relative(dir) to adjacentType)

  override fun get(direction: Direction): ConnectionType? = adjacentType.takeIf { dir == direction }

  override fun optionalGet(direction: Direction): Optional<ConnectionType> {
    return if (dir == direction) {
      Optional.of(adjacentType)
    } else {
      Optional.empty()
    }
  }

  override fun neighbors(): Map<NeighborBlockEntity<BlockEntity>, ConnectionType> =
    parent.level?.getBlockEntity(parent.pos.relative(dir))
      ?.let { mapOf(LPNeighborBlockEntity(it, dir) to adjacentType) }
      ?: emptyMap()

  override fun inventories(): List<NeighborBlockEntity<BlockEntity>> =
    if (adjacentType.isItem) {
      listOfNotNull(parent.level?.getBlockEntity(parent.pos.relative(dir))?.let { tile ->
        LPNeighborBlockEntity(tile, dir).takeIf { it.canHandleItems() }
      })
    } else emptyList()

  override fun fluidTanks(): List<NeighborBlockEntity<BlockEntity>> =
    if (adjacentType.isFluid) {
      listOfNotNull(parent.level?.getBlockEntity(parent.pos.relative(dir))?.let { tile ->
        LPNeighborBlockEntity(tile, dir).takeIf { it.canHandleFluids() }
      })
    } else emptyList()

  override fun toString(): String = "SingleAdjacent(${dir.getName()}: $adjacentType)"

}
