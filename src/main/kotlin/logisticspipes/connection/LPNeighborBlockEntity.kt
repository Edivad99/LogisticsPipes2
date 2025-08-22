package logisticspipes.connection

import logisticspipes.interfaces.IInventoryUtil
import logisticspipes.proxy.SimpleServiceLocator
import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import org.jetbrains.annotations.Nullable
import java.util.Optional

@Nullable
fun <T : BlockEntity> NeighborBlockEntity<T>.getInventoryUtil(): IInventoryUtil? =
  SimpleServiceLocator.inventoryUtilFactory.getInventoryUtil(blockEntity, getOurDirection())

/*@Nullable
fun <T : BlockEntity> NeighborBlockEntity<T>.getTankUtil(): ITankUtil? =
  PipeFluidUtil.getTankUtilForTE(blockEntity, getOurDirection())*/

fun <T : BlockEntity> NeighborBlockEntity<T>.sneakyInsertion(): LPNeighborBlockEntitySneakyInsertion<T> =
  LPNeighborBlockEntitySneakyInsertion(blockEntity, direction)

fun <T : BlockEntity, C : T> NeighborBlockEntity<T>.optionalIs(clazz: Class<C>): Optional<LPNeighborBlockEntity<C>> =
  if (clazz.isInstance(blockEntity)) {
    Optional.of(LPNeighborBlockEntity(clazz.cast(blockEntity), direction))
  } else {
    Optional.empty()
  }

open class LPNeighborBlockEntity<T : BlockEntity>(blockEntity: T, direction: Direction) :
  NeighborBlockEntity<T>(blockEntity, direction) {

  override fun isLogisticsPipe(): Boolean = blockEntity is LogisticsGenericPipeBlockEntity<*>

  override fun canHandleItems(): Boolean = getInventoryUtil() != null

  override fun canHandleFluids(): Boolean = false
}
