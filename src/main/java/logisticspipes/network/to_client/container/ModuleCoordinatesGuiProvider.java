package logisticspipes.network.to_client.container;

import org.jetbrains.annotations.Nullable;
import logisticspipes.LogisticsPipes;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.modules.ModuleItemSink;
import logisticspipes.pipes.PipeLogisticsChassis;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.world.inventory.LPBaseContainerMenu;
import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class ModuleCoordinatesGuiProvider extends CoordinatesGuiProvider {

  protected final LogisticsModule.ModulePositionType slot;
  protected final int positionInt;

  public ModuleCoordinatesGuiProvider(BlockPos blockPos, LogisticsModule.ModulePositionType slot,
      int positionInt) {
    super(blockPos);
    this.slot = slot;
    this.positionInt = positionInt;
  }

  public ModuleCoordinatesGuiProvider(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.slot = buffer.readEnum(LogisticsModule.ModulePositionType.class);
    this.positionInt = buffer.readVarInt();
  }

  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeEnum(this.slot);
    buffer.writeVarInt(this.positionInt);
  }

  @Nullable
  public <T> T getLogisticsModule(Level level, Class<T> clazz) {
    var pipe = getTileAs(level, LogisticsGenericPipeBlockEntity.class);
    if (!(pipe.pipe instanceof CoreRoutedPipe)) {
      if (LogisticsPipes.isDebug() && pipe.isInitialized()) {
        LogisticsPipes.LOG.error(toString(),
            new RuntimeException("Couldn't find %s, pipe didn't exist".formatted(clazz.getName())));
      }
      return null;
    }
    LogisticsModule module;
    switch (slot) {
      case IN_PIPE:
        module = ((CoreRoutedPipe) pipe.pipe).getLogisticsModule();
        break;
      case SLOT:
        if (pipe.pipe instanceof PipeLogisticsChassis pipeLogisticsChassis) {
          module = pipeLogisticsChassis.getSubModule(positionInt);
          break;
        } else if (LogisticsPipes.isDebug()) {
          LogisticsPipes.LOG.error(toString(),
              new RuntimeException("Couldn't find %s, pipe wasn't a chassi pipe".formatted(clazz.getName())));
          return null;
        }
      case IN_HAND:
        throw new UnsupportedOperationException("NO IN_HAND FOR THIS PACKET TYPE");
      default:
        throw new UnsupportedOperationException("Unknown ModulePositionType: " + slot);
    }
    if (clazz.isAssignableFrom(module.getClass())) {
      return clazz.cast(module);
    }
    if (LogisticsPipes.isDebug()) {
      LogisticsPipes.LOG.error(toString(),
          new RuntimeException("Couldn't find %s, found %s".formatted(clazz.getName(), module.getClass())));
    }
    return null;
  }

  public abstract LPBaseContainerMenu<?> getContainer(int id, Player player);
}
