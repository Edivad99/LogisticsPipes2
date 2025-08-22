package logisticspipes.connection

import logisticspipes.interfaces.ISlotUpgradeManager
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity

class LPNeighborBlockEntitySneakyInsertion<T : BlockEntity>(tileEntity: T, direction: Direction) :
  LPNeighborBlockEntity<T>(tileEntity, direction) {
  private var sneakyDirection: Direction = super.getOurDirection()

  override fun getOurDirection(): Direction {
    return sneakyDirection
  }

  fun from(direction: Direction): LPNeighborBlockEntitySneakyInsertion<T> {
    sneakyDirection = direction
    return this
  }

  fun from(upgradeManager: ISlotUpgradeManager?): LPNeighborBlockEntitySneakyInsertion<T> {
    if (upgradeManager?.hasSneakyUpgrade() == true) {
      sneakyDirection = upgradeManager.sneakyOrientation
    }
    return this
  }
}
