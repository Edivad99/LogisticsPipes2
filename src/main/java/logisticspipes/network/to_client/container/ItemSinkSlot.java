package logisticspipes.network.to_client.container;

import java.util.BitSet;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.modules.ModuleItemSink;
import logisticspipes.property.layer.PropertyLayer;
import logisticspipes.property.layer.SimplePropertyOverlay;
import logisticspipes.world.inventory.ItemSinkContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemSinkSlot extends ModuleCoordinatesGuiProvider {

  private final boolean isDefaultRoute;
  private final boolean hasFuzzyUpgrade;
  private final BitSet fuzzyFlags;

  public ItemSinkSlot(BlockPos blockPos, LogisticsModule.ModulePositionType slot, int positionInt,
      boolean isDefaultRoute, boolean hasFuzzyUpgrade, BitSet fuzzyFlags) {
    super(blockPos, slot, positionInt);
    this.isDefaultRoute = isDefaultRoute;
    this.hasFuzzyUpgrade = hasFuzzyUpgrade;
    this.fuzzyFlags = fuzzyFlags;
  }

  public ItemSinkSlot(RegistryFriendlyByteBuf buffer) {
    super(buffer);
    this.isDefaultRoute = buffer.readBoolean();
    this.hasFuzzyUpgrade = buffer.readBoolean();
    this.fuzzyFlags = buffer.readBitSet();
  }

  public void encode(RegistryFriendlyByteBuf buffer) {
    super.encode(buffer);
    buffer.writeBoolean(this.isDefaultRoute);
    buffer.writeBoolean(this.hasFuzzyUpgrade);
    buffer.writeBitSet(this.fuzzyFlags);
  }

  public ItemSinkContainer getContainer(int id, Player player) {
    ModuleItemSink module = this.getLogisticsModule(player.level(), ModuleItemSink.class);
    if (module == null) {
      return null;
    }
    return new ItemSinkContainer(id, module,
        new SimplePropertyOverlay<>(module.filterInventory),
        new PropertyLayer(module.getProperties()),
        this.hasFuzzyUpgrade, ItemStack.EMPTY);
  }
}
