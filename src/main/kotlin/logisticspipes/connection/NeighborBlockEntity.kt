package logisticspipes.connection

import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.neoforge.capabilities.BlockCapability

abstract class NeighborBlockEntity<T : BlockEntity>(val blockEntity: T, val direction: Direction) {
  open fun getOurDirection(): Direction = direction.opposite

  fun hasCapability(capability: BlockCapability<T, Direction>): Boolean {
    val level = blockEntity.level
    val pos = blockEntity.blockPos
    val cap = level?.getCapability(capability, pos, getOurDirection())
    return cap != null
  }

  abstract fun isLogisticsPipe(): Boolean

  abstract fun canHandleItems(): Boolean

  abstract fun canHandleFluids(): Boolean
}
