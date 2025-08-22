package logisticspipes.connection

import logisticspipes.utils.ConnectionType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import java.util.Optional

interface Adjacent {

  fun connectedPos(): Map<BlockPos, ConnectionType>

  operator fun get(direction: Direction): ConnectionType?

  fun optionalGet(direction: Direction): Optional<ConnectionType>

  fun neighbors(): Map<NeighborBlockEntity<BlockEntity>, ConnectionType>

  fun inventories(): List<NeighborBlockEntity<BlockEntity>>

  fun fluidTanks(): List<NeighborBlockEntity<BlockEntity>>
}
