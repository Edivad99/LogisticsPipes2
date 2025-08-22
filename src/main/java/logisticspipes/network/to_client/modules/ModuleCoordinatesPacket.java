package logisticspipes.network.to_client.modules;

import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;
import logisticspipes.LogisticsPipes;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.network.to_client.CoordinatesPacket;
import logisticspipes.pipes.PipeLogisticsChassis;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.world.item.ItemModule;
import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;

public abstract class ModuleCoordinatesPacket extends CoordinatesPacket {

  @Nullable
  private final LogisticsModule.ModulePositionType type;
  private final int positionInt;
  protected boolean moduleBased;

  public ModuleCoordinatesPacket(LogisticsModule module) {
    super(module.getSlot() != null && module.getSlot().isInWorld() ? module.getPos() : BlockPos.ZERO);
    this.type = module.getSlot();
    this.positionInt = module.getPositionInt();
  }

  public ModuleCoordinatesPacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.type = buffer.readNullable(b -> b.readEnum(LogisticsModule.ModulePositionType.class));
    this.positionInt = buffer.readVarInt();
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeNullable(this.type, FriendlyByteBuf::writeEnum);
    buffer.writeVarInt(this.positionInt);
  }

  @Nullable
  public <T> T getLogisticsModule(Player player, Class<T> clazz) {
    LogisticsModule module;

    switch (this.type) {
      case IN_PIPE -> {
        this.moduleBased = true;
        LogisticsGenericPipeBlockEntity<?> blockEntity = this.getPipe(player.level());
        this.moduleBased = false;
        if (!(blockEntity.pipe instanceof CoreRoutedPipe coreRoutedPipe)) {
          throw new IllegalStateException("Couldn't find %s, pipe didn't exist".formatted(clazz.getName()));
        }
        module = coreRoutedPipe.getLogisticsModule();
      }
      case IN_HAND -> {
        if (player instanceof ServerPlayer) {
          if (player.containerMenu instanceof InventoryMenu) {
            module = ItemModule.getLogisticsModule(player, this.positionInt);
            if (module == null) {
              var msg = "Couldn't find %s, module not found at slot %d".formatted(clazz.getName(), this.positionInt);
              throw new IllegalStateException(msg);
            }
          } else {
            var msg = "Couldn't find %s, the player is in another GUI".formatted(clazz.getName());
            throw new IllegalStateException(msg);
          }
        } else {
          throw new NotImplementedException();
        }
      }
      case SLOT -> {
        this.moduleBased = true;
        LogisticsGenericPipeBlockEntity<?> blockEntity = this.getPipe(player.level());
        this.moduleBased = false;
        if (!(blockEntity.pipe instanceof CoreRoutedPipe)) {
          throw new IllegalStateException("Couldn't find %s, pipe didn't exist".formatted(clazz.getName()));
        } else if (!blockEntity.isInitialized()) {
          return null;
        }
        if (!(blockEntity.pipe instanceof PipeLogisticsChassis pipeLogisticsChassis)) {
          throw new IllegalStateException("Couldn't find %s, pipe wasn't a chassi pipe".formatted(clazz.getName()));
        }
        module = pipeLogisticsChassis.getSubModule(positionInt);
      }
      case null -> module = null;
    }

    if (module == null) {
      throw new IllegalStateException("Couldn't find %s".formatted(clazz.getName()));
    }
    if (clazz.isAssignableFrom(module.getClass())) {
      return clazz.cast(module);
    }
    throw new IllegalStateException("Couldn't find %s, found %s".formatted(clazz.getName(), module.getClass()));
  }

  @Override
  public <T> T getBlockEntityAs(Level level, Class<T> clazz) {
    if (LogisticsPipes.isDebug() && !moduleBased && type != null) {
      throw new IllegalStateException("ModulePacket was asked for a pipe");
    }
    return super.getBlockEntityAs(level, clazz);
  }
}
