package logisticspipes.network.to_client.modules;

import org.jetbrains.annotations.Nullable;
import logisticspipes.LogisticsPipes;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.modules.SneakyDirection;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SneakyModuleDirectionUpdatePacket extends ModuleCoordinatesPacket {

  public static final Type<SneakyModuleDirectionUpdatePacket> TYPE =
      new Type<>(LogisticsPipes.rl("sneaky_module_direction_update"));

  public static StreamCodec<RegistryFriendlyByteBuf, SneakyModuleDirectionUpdatePacket> STREAM_CODEC =
      StreamCodec.ofMember(SneakyModuleDirectionUpdatePacket::encode, SneakyModuleDirectionUpdatePacket::new);

  @Nullable
  private final Direction direction;

  public SneakyModuleDirectionUpdatePacket(LogisticsModule module, @Nullable Direction direction) {
    super(module);
    this.direction = direction;
  }

  public SneakyModuleDirectionUpdatePacket(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.direction = buffer.readNullable(b -> b.readEnum(Direction.class));
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeNullable(this.direction, FriendlyByteBuf::writeEnum);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(SneakyModuleDirectionUpdatePacket message, IPayloadContext context) {
    SneakyDirection module = message.getLogisticsModule(context.player(), SneakyDirection.class);
    if (module == null) {
      return;
    }
    module.setSneakyDirection(message.direction);
  }
}
