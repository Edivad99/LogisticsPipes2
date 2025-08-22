package logisticspipes.network.to_client.container;

import logisticspipes.modules.ModuleItemSink;
import logisticspipes.network.to_client.CoordinatesPacket;
import logisticspipes.world.inventory.ItemSinkContainer;
import logisticspipes.world.inventory.LPBaseContainerMenu;
import lombok.ToString;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@ToString
public abstract class CoordinatesGuiProvider {

  protected final BlockPos blockPos;

  public CoordinatesGuiProvider(BlockPos blockPos) {
    this.blockPos = blockPos;
  }

  public CoordinatesGuiProvider(RegistryFriendlyByteBuf buffer) {
    this.blockPos = buffer.readBlockPos();
  }

  public void encode(RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(this.blockPos);
  }

  public <T> T getTileAs(Level level, Class<T> clazz) {
    return CoordinatesPacket.getBlockEntityAs(level, this.blockPos, clazz);
  }
}
