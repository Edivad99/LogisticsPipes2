package logisticspipes.network.to_client.modules;

import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.NotImplementedException;
import logisticspipes.LogisticsPipes;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.modules.ModuleItemSink;
import logisticspipes.utils.item.ItemIdentifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ItemSinkImportPacket extends ModuleCoordinatesPacket {

  public static final Type<ItemSinkImportPacket> TYPE =
      new Type<>(LogisticsPipes.rl("item_sink_import"));

  public static StreamCodec<RegistryFriendlyByteBuf, ItemSinkImportPacket> STREAM_CODEC =
      StreamCodec.ofMember(ItemSinkImportPacket::encode, ItemSinkImportPacket::new);

  private final List<ItemIdentifier> importedItems;

  public ItemSinkImportPacket(LogisticsModule module, List<ItemIdentifier> importedItems) {
    super(module);
    this.importedItems = importedItems;
  }

  public ItemSinkImportPacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.importedItems = buffer.readList(b ->
        ItemIdentifier.STREAM_CODEC.decode((RegistryFriendlyByteBuf) b));
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeCollection(this.importedItems,
        (b, i) -> ItemIdentifier.STREAM_CODEC.encode((RegistryFriendlyByteBuf) b, i));
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(ItemSinkImportPacket message, IPayloadContext context) {
    ModuleItemSink module = message.getLogisticsModule(context.player(), ModuleItemSink.class);
    if (module == null) {
      return;
    }
    var items = module.getAdjacentInventoriesItems()
        .limit(module.filterInventory.getContainerSize()).toList();
    throw new NotImplementedException();
    //module.setDefaultRoute(message.isDefault);
  }
}
