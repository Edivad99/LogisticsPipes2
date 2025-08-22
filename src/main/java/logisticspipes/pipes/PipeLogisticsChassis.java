package logisticspipes.pipes;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;
import logisticspipes.connection.Adjacent;
import logisticspipes.connection.NoAdjacent;
import logisticspipes.connection.SingleAdjacent;
import logisticspipes.modules.AsyncExtractorModule;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.property.AdjacentProperty;
import logisticspipes.property.Property;
import logisticspipes.property.PropertyHolder;
import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity;
import net.minecraft.core.Direction;

public class PipeLogisticsChassis extends CoreRoutedPipe implements PropertyHolder {

  //private final ChassisModule module;
  private final AsyncExtractorModule module;

  private final AdjacentProperty pointedAdjacentProperty = new AdjacentProperty(this, "pointedAdjacent");
  private final List<Property<?>> properties = Collections.singletonList(pointedAdjacentProperty);

  public PipeLogisticsChassis() {
    super();
    //this.module = new ChassisModule(2, this);
    this.module = new AsyncExtractorModule();
    this.module.registerHandler(this, this);
    this.module.registerPosition(LogisticsModule.ModulePositionType.IN_PIPE, 0);
  }

  @Nonnull
  @Override
  public List<Property<?>> getProperties() {
    return this.properties;
  }

  /**
   * Returns the pointed adjacent EnumFacing or null, if this chassis does not have an attached inventory.
   */
  @Override
  public Direction getPointedOrientation() {
    return this.pointedAdjacentProperty.getDirectionOrNull();
  }

  /**
   * Returns just the adjacent this chassis points at or no adjacent.
   */
  @Override
  public Adjacent getAvailableAdjacent() {
    return this.pointedAdjacentProperty.getValue();
  }

  /**
   * Updates pointedAdjacent on {@link CoreRoutedPipe}.
   */
  @Override
  protected void updateAdjacentCache() {
    super.updateAdjacentCache();
    final Adjacent adjacent = getAdjacent();
    if (adjacent instanceof SingleAdjacent) {
      this.pointedAdjacentProperty.setValue(adjacent);
    } else {
      final @Nullable Direction oldPointedDirection = this.pointedAdjacentProperty.getDirectionOrNull();
      SingleAdjacent newPointedAdjacent = null;
      if (oldPointedDirection != null) {
        // update pointed adjacent with connection type or reset it
        newPointedAdjacent = adjacent.optionalGet(oldPointedDirection)
            .map(connectionType -> new SingleAdjacent(this, oldPointedDirection, connectionType))
            .orElse(null);
      }
      if (newPointedAdjacent == null) {
        newPointedAdjacent = adjacent.neighbors().entrySet().stream().findAny()
            .map(connectedNeighbor -> new SingleAdjacent(this, connectedNeighbor.getKey().getDirection(), connectedNeighbor.getValue()))
            .orElse(null);
      }
      if (newPointedAdjacent == null) {
        this.pointedAdjacentProperty.setValue(NoAdjacent.INSTANCE);
      } else {
        this.pointedAdjacentProperty.setValue(newPointedAdjacent);
      }
    }
  }

  @Override
  public ItemSendMode getItemSendMode() {
    return ItemSendMode.NORMAL;
  }

  @Override
  public LogisticsModule getLogisticsModule() {
    return this.module;
  }

  @Override
  public void setBlockEntity(LogisticsGenericPipeBlockEntity<? extends CoreUnroutedPipe> blockEntity) {
    super.setBlockEntity(blockEntity);
    this.module.registerPosition(LogisticsModule.ModulePositionType.IN_PIPE, 0);
  }



  public LogisticsModule getSubModule(int positionInt) {
    throw new NotImplementedException();
  }
}
