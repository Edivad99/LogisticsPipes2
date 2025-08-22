package logisticspipes.network.to_client.modules;

import logisticspipes.LogisticsPipes;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.modules.ModuleItemSink;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ItemSinkDefaultPacket extends ModuleCoordinatesPacket {

  public static final CustomPacketPayload.Type<ItemSinkDefaultPacket> TYPE =
      new CustomPacketPayload.Type<>(LogisticsPipes.rl("item_sink_default"));

  public static StreamCodec<RegistryFriendlyByteBuf, ItemSinkDefaultPacket> STREAM_CODEC =
      StreamCodec.ofMember(ItemSinkDefaultPacket::encode, ItemSinkDefaultPacket::new);

  private final boolean isDefault;

  public ItemSinkDefaultPacket(LogisticsModule module, boolean isDefault) {
    super(module);
    this.isDefault = isDefault;
  }

  public ItemSinkDefaultPacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.isDefault = buffer.readBoolean();
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeBoolean(this.isDefault);
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(ItemSinkDefaultPacket message, IPayloadContext context) {
    ModuleItemSink module = message.getLogisticsModule(context.player(), ModuleItemSink.class);
    if (module == null) {
      return;
    }
    module.setDefaultRoute(message.isDefault);
  }
}
