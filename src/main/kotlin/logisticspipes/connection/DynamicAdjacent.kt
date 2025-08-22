package logisticspipes.connection

import logisticspipes.pipes.basic.CoreRoutedPipe
import logisticspipes.utils.ConnectionType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import java.util.Optional

class DynamicAdjacent(private val parent: CoreRoutedPipe, private val cache: Array<ConnectionType?>) : Adjacent {
  override fun connectedPos(): Map<BlockPos, ConnectionType> = cache
    .mapIndexedNotNull { index, type -> type?.let { parent.pos.relative(Direction.entries[index]) to type } }
    .let { it.associateTo(LinkedHashMap(it.size)) { pair -> pair } }

  override fun get(direction: Direction): ConnectionType? = cache[direction.get3DDataValue()]

  override fun optionalGet(direction: Direction): Optional<ConnectionType> = Optional.ofNullable(cache[direction.get3DDataValue()])

  override fun neighbors(): Map<NeighborBlockEntity<BlockEntity>, ConnectionType> = cache
    .mapIndexedNotNull { index, connectionType ->
      connectionType?.let {
        Direction.entries[index].let { dir ->
          parent.level?.getBlockEntity(parent.pos.relative(dir))?.let { LPNeighborBlockEntity(it, dir) to connectionType }
        }
      }
    }
    .let { it.associateTo(LinkedHashMap(it.size)) { pair -> pair } }

  override fun inventories() = cache
    .filter { it?.isItem == true }
    .mapIndexedNotNull { index, _ ->
      Direction.entries[index].let { dir ->
        parent.level?.getBlockEntity(parent.pos.relative(dir))?.let { it to dir }
      }
    }
    .mapNotNull { (tile, dir) -> LPNeighborBlockEntity(tile, dir).takeIf { it.canHandleItems() } }

  override fun fluidTanks(): List<NeighborBlockEntity<BlockEntity>> = cache
    .filter { it?.isFluid == true }
    .mapIndexedNotNull { index, _ ->
      Direction.entries[index].let { dir ->
        parent.level?.getBlockEntity(parent.pos.relative(dir))?.let { it to dir }
      }
    }
    .mapNotNull { (tile, dir) -> LPNeighborBlockEntity(tile, dir).takeIf { it.canHandleFluids() } }

  override fun toString(): String = "DynamicAdjacent(${
    Direction.entries.withIndex().joinToString { "{${it.value.getName()}: ${cache[it.index]}}" }})"
}
