package logisticspipes.network.to_client.modules;

import java.util.List;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.utils.item.ItemIdentifierStack;
import net.minecraft.network.RegistryFriendlyByteBuf;

public abstract class InventoryModuleCoordinatesPacket extends ModuleCoordinatesPacket {

  protected final List<ItemIdentifierStack> identList;

  public InventoryModuleCoordinatesPacket(LogisticsModule module, List<ItemIdentifierStack> identList) {
    super(module);
    this.identList = identList;
  }

  public InventoryModuleCoordinatesPacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.identList =
        buffer.readList(b -> ItemIdentifierStack.STREAM_CODEC.decode((RegistryFriendlyByteBuf) b));
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeCollection(this.identList,
        (b, v) -> ItemIdentifierStack.STREAM_CODEC.encode((RegistryFriendlyByteBuf) b, v));
  }
}
