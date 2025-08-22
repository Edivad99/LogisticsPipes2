package logisticspipes.network.to_client.modules;

import java.util.List;
import logisticspipes.LogisticsPipes;
import logisticspipes.interfaces.IModuleInventoryReceive;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.utils.item.ItemIdentifierStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ModuleInventoryPacket extends InventoryModuleCoordinatesPacket {

  public static final CustomPacketPayload.Type<ModuleInventoryPacket> TYPE =
      new CustomPacketPayload.Type<>(LogisticsPipes.rl("module_inventory"));

  public static StreamCodec<RegistryFriendlyByteBuf, ModuleInventoryPacket> STREAM_CODEC =
      StreamCodec.ofMember(ModuleInventoryPacket::encode, ModuleInventoryPacket::new);

  public ModuleInventoryPacket(LogisticsModule module, List<ItemIdentifierStack> identList) {
    super(module, identList);
  }

  public ModuleInventoryPacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(ModuleInventoryPacket message, IPayloadContext context) {
    var module = message.getLogisticsModule(context.player(), IModuleInventoryReceive.class);
    if (module == null) {
      return;
    }
    module.handleInvContent(message.identList);
  }
}
