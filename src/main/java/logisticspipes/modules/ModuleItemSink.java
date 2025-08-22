package logisticspipes.modules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;
import com.google.common.collect.ImmutableList;
import logisticspipes.connection.LPNeighborBlockEntityKt;
import logisticspipes.interfaces.IClientInformationProvider;
import logisticspipes.interfaces.IModuleInventoryReceive;
import logisticspipes.interfaces.ISimpleInventoryEventHandler;
import logisticspipes.interfaces.ISlotUpgradeManager;
import logisticspipes.network.PacketHandler;
import logisticspipes.network.to_client.container.ItemSinkSlot;
import logisticspipes.network.to_client.container.ModuleCoordinatesGuiProvider;
import logisticspipes.network.to_client.modules.ItemSinkDefaultPacket;
import logisticspipes.network.to_client.modules.ModuleInventoryPacket;
import logisticspipes.property.BitSetProperty;
import logisticspipes.property.BooleanProperty;
import logisticspipes.property.IBitSet;
import logisticspipes.property.ItemIdentifierInventoryProperty;
import logisticspipes.property.Property;
import logisticspipes.util.FuzzyFlag;
import logisticspipes.util.FuzzyUtil;
import logisticspipes.utils.PlayerCollectionList;
import logisticspipes.utils.SinkReply;
import logisticspipes.utils.item.ItemIdentifier;
import logisticspipes.utils.item.ItemIdentifierInventory;
import logisticspipes.utils.item.ItemIdentifierStack;
import logisticspipes.world.level.block.entity.ChassiPipeBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

public class ModuleItemSink extends LogisticsModule implements ISimpleInventoryEventHandler,
    IModuleInventoryReceive, IClientInformationProvider, Gui {

  /*@Getter
  private final SimpleContainer requestedItemsInventory = new SimpleContainer(9);*/

  public final ItemIdentifierInventoryProperty filterInventory = new ItemIdentifierInventoryProperty(
      new ItemIdentifierInventory(9, "Requested items", 1), "items");
  public final BooleanProperty defaultRoute = new BooleanProperty(false, "defaultdestination");

  public final BitSetProperty fuzzyFlags = new BitSetProperty(
      new BitSet(filterInventory.getContainerSize() * 4), "fuzzyFlags");

  private final List<Property<?>> properties = ImmutableList.<Property<?>>builder()
      .add(filterInventory)
      .add(defaultRoute)
      .add(fuzzyFlags)
      .build();

  private final PlayerCollectionList localModeWatchers = new PlayerCollectionList();
  private SinkReply sinkReply;
  private SinkReply sinkReplyDefault;

  public ModuleItemSink() {
    this.filterInventory.addListener(this);
    //this.requestedItemsInventory.addListener(__ -> this.service.setChanged());
  }

  @Override
  public void registerPosition(ModulePositionType slot, int positionInt) {
    super.registerPosition(slot, positionInt);
    this.sinkReply = new SinkReply(SinkReply.FixedPriority.ITEM_SINK, 0, true, false, 1, 0,
        new ChassiPipeBlockEntity.ChassiTargetInformation(this.getPositionInt()));
    this.sinkReplyDefault = new SinkReply(SinkReply.FixedPriority.DEFAULT_ROUTE, 0, true, true, 1, 0,
        new ChassiPipeBlockEntity.ChassiTargetInformation(this.getPositionInt()));
  }

  @Override
  public List<Property<?>> getProperties() {
    return this.properties;
  }

  public Stream<ItemIdentifier> getAdjacentInventoriesItems() {
    return Objects.requireNonNull(this.service)
        .getAvailableAdjacent()
        .inventories()
        .stream()
        .map(LPNeighborBlockEntityKt::getInventoryUtil)
        .filter(Objects::nonNull)
        .flatMap(invUtil -> invUtil.getItems().stream())
        .distinct();
  }

  @Override
  @Nullable
  public SinkReply sinksItem(ItemStack stack, ItemIdentifier item, int bestPriority,
      int bestCustomPriority, boolean allowDefault, boolean includeInTransit,
      boolean forcePassive) {
    if (defaultRoute.getValue() && !allowDefault) {
      return null;
    }
    if (bestPriority > this.sinkReply.fixedPriority.ordinal() || (bestPriority == this.sinkReply.fixedPriority.ordinal()
        && bestCustomPriority >= this.sinkReply.customPriority)) {
      return null;
    }
    if (service == null) {
      return null;
    }
    if (filterInventory.containsUndamagedItem(item.getUndamaged())) {
      if (service.canUseEnergy(1)) {
        return this.sinkReply;
      }
      return null;
    }
    final ISlotUpgradeManager upgradeManager = getUpgradeManager();
    if (upgradeManager.isFuzzyUpgrade()) {
      for (var filter : filterInventory.contents()) {
        if (filter == null) {
          continue;
        }
        if (filter.getA() == null) {
          continue;
        }
        ItemIdentifier ident1 = item;
        ItemIdentifier ident2 = filter.getA().getItem();
        IBitSet slotFlags = getSlotFuzzyFlags(filter.getB());
        if (FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_DAMAGE)) {
          ident1 = ident1.getIgnoringData();
          ident2 = ident2.getIgnoringData();
        }
        if (FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_NBT)) {
          ident1 = ident1.getIgnoringDataComponents();
          ident2 = ident2.getIgnoringDataComponents();
        }
        if (ident1.equals(ident2)) {
          if (service.canUseEnergy(5)) {
            return sinkReply;
          }
          return null;
        }
      }
    }
    if (defaultRoute.getValue()) {
      if (bestPriority > this.sinkReplyDefault.fixedPriority.ordinal() || (
          bestPriority == this.sinkReplyDefault.fixedPriority.ordinal()
              && bestCustomPriority >= this.sinkReplyDefault.customPriority)) {
        return null;
      }
      if (service.canUseEnergy(1)) {
        return this.sinkReplyDefault;
      }
      return null;
    }
    return null;
  }

  @Override
  public void tick() {
  }

  @Override
  public List<String> getClientInformation() {
    List<String> list = new ArrayList<>();
    list.add("Default: " + (isDefaultRoute() ? "Yes" : "No"));
    list.add("Filter: ");
    list.add("<inventory>");
    list.add("<that>");
    return list;
  }

  public boolean isDefaultRoute() {
    return this.defaultRoute.getValue();
  }

  public void setDefaultRoute(boolean defaultRoute) {
    this.defaultRoute.setValue(defaultRoute);
    Objects.requireNonNull(this.getLevel());
    if (this.getLevel().isClientSide) {
      return;
    }
    PacketHandler.sendToPlayers(new ItemSinkDefaultPacket(this, defaultRoute), localModeWatchers);
  }

  @Override
  public void inventoryChanged(Container inventory) {
    if (!this.getLevel().isClientSide) {
      PacketHandler.sendToPlayers(new ModuleInventoryPacket(this,
          ItemIdentifierStack.getListFromInventory(inventory)), localModeWatchers);
    }
  }

  @Override
  public void handleInvContent(Collection<ItemIdentifierStack> allItems) {
    this.filterInventory.handleItemIdentifierList(allItems);
  }

  @Override
  public boolean hasGenericInterests() {
    return this.defaultRoute.getValue();
  }

  @Override
  public void collectSpecificInterests(Collection<ItemIdentifier> itemIdentifiers) {
    if (this.defaultRoute.getValue()) {
      return;
    }
    Map<ItemIdentifier, Integer> mapIC = filterInventory.getItemsAndCount();
    itemIdentifiers.addAll(mapIC.keySet());
    mapIC.keySet().stream().map(ItemIdentifier::getUndamaged).forEach(itemIdentifiers::add);
    if (getUpgradeManager().isFuzzyUpgrade()) {
      for (var stack : filterInventory.contents()) {
        if (stack.getA() == null) {
          continue;
        }
        ItemIdentifier ident = stack.getA().getItem();
        IBitSet slotFlags = getSlotFuzzyFlags(stack.getB());
        if (FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_DAMAGE)) {
          itemIdentifiers.add(ident.getIgnoringData());
        }
        if (FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_NBT)) {
          itemIdentifiers.add(ident.getIgnoringDataComponents());
        }
        if (FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_DAMAGE) && FuzzyUtil.INSTANCE.get(slotFlags, FuzzyFlag.IGNORE_NBT)) {
          itemIdentifiers.add(ident.getIgnoringData().getIgnoringDataComponents());
        }
      }
    }
  }

  @Override
  public boolean receivePassive() {
    return true;
  }

  public void setFuzzyFlags(BitSet fuzzyFlags) {
    this.fuzzyFlags.replaceWith(fuzzyFlags);
  }

  public IBitSet getSlotFuzzyFlags(int slotId) {
    final int startBit = slotId * 4;
    return fuzzyFlags.get(startBit, startBit + 3);
  }

  @Nullable
  private IItemHandler getInventory(Direction direction) {
    var level = this.getLevel();
    if (level == null) {
      return null;
    }
    return level.getCapability(Capabilities.ItemHandler.BLOCK, this.getPos().relative(direction), null);
  }

  public boolean isNearInventory() {
    return Arrays.stream(Direction.values())
        .anyMatch(direction -> this.getInventory(direction) != null);
  }

  @Override
  public Component getDisplayName() {
    //TODO: Change
    return Component.literal("Requested items");
  }

  @Override
  public ModuleCoordinatesGuiProvider getProvider() {
    return new ItemSinkSlot(this.getPos(), this.slot, this.positionInt,
        this.defaultRoute.getValue(), this.getUpgradeManager().isFuzzyUpgrade(),
        this.fuzzyFlags.copyValue());
  }

  /*public void importFromAdjacentInventory() {
    for (var direction : Direction.values()) {
      var cap = this.getInventory(direction);
      if (cap == null) {
        continue;
      }
      this.requestedItemsInventory.clearContent();
      int requestedItemsIndex = 0;
      for (int i = 0; i < cap.getSlots() && requestedItemsIndex < this.requestedItemsInventory.getContainerSize(); i++) {
        var stack = cap.getStackInSlot(i);
        if (!stack.isEmpty()) {
          this.requestedItemsInventory.setItem(requestedItemsIndex++, stack.copyWithCount(1));
        }
      }
      break;
    }
  }

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    var tag = super.serializeNBT(provider);
    tag.put("requestedItemsInventory", this.requestedItemsInventory.createTag(provider));
    return tag;
  }

  @Override
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
    super.deserializeNBT(provider, tag);
    this.requestedItemsInventory.fromTag(tag.getList("requestedItemsInventory", 10), provider);
  }*/
}
