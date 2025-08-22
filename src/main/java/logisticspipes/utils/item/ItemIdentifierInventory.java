package logisticspipes.utils.item;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import logisticspipes.LogisticsPipes;
import logisticspipes.interfaces.ISimpleInventoryEventHandler;
import logisticspipes.inventory.IItemIdentifierInventory;
import logisticspipes.inventory.SlotAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class ItemIdentifierInventory implements INBTSerializable<CompoundTag>,
    Iterable<Tuple<ItemIdentifierStack, Integer>>, IItemIdentifierInventory {

  private final ItemIdentifierStack[] contents;
  private final String name;
  private final int stackLimit;
  private final HashMap<ItemIdentifier, Integer> contentsMap;
  private final HashSet<ItemIdentifier> contentsUndamagedSet;
  private final HashSet<ItemIdentifier> contentsNoNBTSet;
  private final HashSet<ItemIdentifier> contentsUndamagedNoNBTSet;
  private final boolean isLiquidInventory;

  private final LinkedList<ISimpleInventoryEventHandler> listeners = new LinkedList<>();

  public final SlotAccess slotAccess = new SlotAccess() {

    @Override
    public void mergeSlots(int intoSlot, int fromSlot) {
      if (contents[intoSlot] == null) {
        contents[intoSlot] = contents[fromSlot];
      } else {
        contents[intoSlot].setStackSize(contents[intoSlot].getStackSize() + contents[fromSlot].getStackSize());
      }
      contents[fromSlot] = null;
      updateContents();
    }

    @Override
    public boolean canMerge(int intoSlot, int fromSlot) {
      return contents[intoSlot].getItem().equals(contents[fromSlot].getItem());
    }

    @Override
    public boolean isSlotEmpty(int idx) {
      return contents[idx] == null;
    }
  };

  public ItemIdentifierInventory(int size, String name, int stackLimit, boolean liquidInv) {
    this.contents = new ItemIdentifierStack[size];
    this.name = name;
    this.stackLimit = stackLimit;
    this.contentsMap = new HashMap<>((int) (size * 1.5));
    this.contentsUndamagedSet = new HashSet<>((int) (size * 1.5));
    this.contentsNoNBTSet = new HashSet<>((int) (size * 1.5));
    this.contentsUndamagedNoNBTSet = new HashSet<>((int) (size * 1.5));
    this.isLiquidInventory = liquidInv;
  }

  public ItemIdentifierInventory(int size, String name, int stackLimit) {
    this(size, name, stackLimit, false);
  }

  public ItemIdentifierInventory(ItemIdentifierInventory copy) {
    this.contents = Arrays.copyOf(copy.contents, copy.contents.length);
    for (int i = 0; i < contents.length; i++) {
      if (copy.contents[i] != null) contents[i] = new ItemIdentifierStack(copy.contents[i]);
    }
    this.name = copy.name;
    this.stackLimit = copy.stackLimit;
    this.contentsMap = new HashMap<>(copy.contentsMap);
    this.contentsUndamagedSet = new HashSet<>(copy.contentsUndamagedSet);
    this.contentsNoNBTSet = new HashSet<>(copy.contentsNoNBTSet);
    this.contentsUndamagedNoNBTSet = new HashSet<>(copy.contentsUndamagedNoNBTSet);
    this.isLiquidInventory = copy.isLiquidInventory;
  }

  public static void dropItems(Level level, ItemStack stack, BlockPos pos) {
    dropItems(level, stack, pos.getX(), pos.getY(), pos.getZ());
  }

  public static void dropItems(Level level, ItemStack stack, int i, int j, int k) {
    if (stack.isEmpty()) {
      return;
    }
    float f1 = 0.7F;
    double d = (level.random.nextFloat() * f1) + (1.0F - f1) * 0.5D;
    double d1 = (level.random.nextFloat() * f1) + (1.0F - f1) * 0.5D;
    double d2 = (level.random.nextFloat() * f1) + (1.0F - f1) * 0.5D;
    var itemEntity = new ItemEntity(level, i + d, j + d1, k + d2, stack);
    itemEntity.setPickUpDelay(10);
    level.addFreshEntity(itemEntity);
  }

  @Override
  public int getContainerSize() {
    return contents.length;
  }

  @Override
  public ItemStack getItem(int slot) {
    if(contents[slot] == null) {
      return ItemStack.EMPTY;
    }
    return contents[slot].makeNormalStack();
  }

  @Override
  @Nullable
  public ItemIdentifierStack getIDStackInSlot(int i) {
    return contents[i];
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (contents[slot] == null) {
      return ItemStack.EMPTY;
    }
    ItemStack ret = contents[slot].makeNormalStack();
    if (contents[slot].getStackSize() > amount) {
      ret.setCount(amount);
      contents[slot].setStackSize(contents[slot].getStackSize() - amount);
    } else {
      contents[slot] = null;
    }
    updateContents();
    return ret;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    if (stack.isEmpty()) {
      contents[slot] = null;
    } else {
      if (isInvalidStack(stack)) {
        if (LogisticsPipes.isDebug()) {
          throw new UnsupportedOperationException("Not valid for this Inventory: (" + stack + ")");
        }
        return;
      }
      contents[slot] = ItemIdentifierStack.getFromStack(stack);
    }
    updateContents();
  }

  @Override
  public void setInventorySlotContents(int i, @Nullable ItemIdentifierStack itemstack) {
    if (itemstack == null) {
      contents[i] = null;
    } else {
      if (!isValidStack(itemstack)) {
        if (LogisticsPipes.isDebug()) {
          throw new UnsupportedOperationException("Not valid for this Inventory: (" + itemstack + ")");
        }
        return;
      }
      contents[i] = itemstack;
    }
    updateContents();
  }

  @Override
  public int getMaxStackSize() {
    return this.stackLimit;
  }

  @Override
  public void setChanged() {
    updateContents();
    listeners.forEach(handler -> handler.inventoryChanged(this));
  }

  @Override
  public boolean stillValid(Player player) {
    return true;
  }

  @Override
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
    var tags = tag.getList("items", tag.getId());

    Arrays.fill(contents, null);
    for (int j = 0; j < tags.size(); ++j) {
      var element = tags.getCompound(j);
      int index = element.getInt("index");
      if (index < contents.length) {
        ItemIdentifierStack itemstack = ItemIdentifierStack.parse(provider, element);
        if (isValidStack(itemstack)) {
          contents[index] = itemstack;
        }
      } else {
        throw new ArrayIndexOutOfBoundsException("Index " + index + " is bigger than " + contents.length);
      }
    }
    updateContents();
  }

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    var tag = new CompoundTag();

    var listTag = new ListTag();
    for (int j = 0; j < contents.length; ++j) {
      if (contents[j] != null && contents[j].getStackSize() > 0) {
        var element = new CompoundTag();
        listTag.add(element);
        element.putInt("index", j);
        contents[j].makeNormalStack().save(provider, element);
      }
    }
    tag.put("items", listTag);
    tag.putInt("itemsCount", contents.length);

    return tag;
  }

  public void dropContents(Level level, BlockPos pos) {
    dropContents(level, pos.getX(), pos.getY(), pos.getZ());
  }

  public void dropContents(Level level, int posX, int posY, int posZ) {
    if (!level.isClientSide) {
      for (int i = 0; i < contents.length; i++) {
        while (contents[i] != null) {
          ItemStack toDrop = removeItem(i, contents[i].getItem().getMaxStackSize());
          ItemIdentifierInventory.dropItems(level, toDrop, posX, posY, posZ);
        }
      }
      updateContents();
    }
  }

  @Override
  public void addListener(ISimpleInventoryEventHandler listener) {
    if (!this.listeners.contains(listener)) {
      this.listeners.add(listener);
    }
  }

  @Override
  public void removeListener(@NotNull ISimpleInventoryEventHandler listener) {
    this.listeners.remove(listener);
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    if (contents[slot] == null) {
      return ItemStack.EMPTY;
    }

    ItemStack stackToTake = contents[slot].makeNormalStack();
    contents[slot] = null;
    updateContents();
    return stackToTake;
  }

  @Override
  public void handleItemIdentifierList(Collection<? extends ItemIdentifierStack> allItems) {
    int i = 0;
    for (ItemIdentifierStack stack : allItems) {
      if (contents.length <= i) {
        break;
      }
      contents[i] = stack;
      i++;
    }
    setChanged();
  }

  private int tryAddToSlot(int i, ItemStack stack, int realstacklimit) {
    if (isInvalidStack(stack)) {
      if (LogisticsPipes.isDebug()) {
        throw new UnsupportedOperationException("Not valid for this Inventory: (" + stack + ")");
      }
      return 0;
    }
    ItemIdentifierStack slot = contents[i];

    if (slot == null) {
      contents[i] = ItemIdentifierStack.getFromStack(stack);
      contents[i].setStackSize(Math.min(contents[i].getStackSize(), realstacklimit));
      return contents[i].getStackSize();
    }

    ItemIdentifier stackIdent = ItemIdentifier.get(stack);
    ItemIdentifier slotIdent = slot.getItem();

    if (slotIdent.equals(stackIdent)) {
      slot.setStackSize(slot.getStackSize() + stack.getCount());

      if (slot.getStackSize() > realstacklimit) {
        int ans = stack.getCount() - (slot.getStackSize() - realstacklimit);
        slot.setStackSize(realstacklimit);
        return ans;
      } else {
        return stack.getCount();
      }
    } else {
      return 0;
    }
  }

  public int addCompressed(ItemStack stack, boolean ignoreMaxStackSize) {
    if (stack.isEmpty()) return 0;

    if (isInvalidStack(stack)) {
      if (LogisticsPipes.isDebug()) {
        throw new UnsupportedOperationException("Not valid for this Inventory: (" + stack + ")");
      }
      return stack.getCount();
    }

    stack = stack.copy();

    ItemIdentifier stackIdent = ItemIdentifier.get(stack);
    int stacklimit = stackLimit;

    if (!ignoreMaxStackSize) {
      stacklimit = Math.min(stacklimit, stackIdent.getMaxStackSize());
    }

    for (int i = 0; i < contents.length; i++) {
      if (stack.getCount() <= 0){
        break;
      }
      if (contents[i] == null){
        continue; //Skip Empty Slots on first attempt.
      }

      int added = tryAddToSlot(i, stack, stacklimit);
      stack.setCount(stack.getCount() - added);
    }

    for (int i = 0; i < contents.length; i++) {
      if (stack.getCount() <= 0) break;

      int added = tryAddToSlot(i, stack, stacklimit);
      stack.setCount(stack.getCount() - added);
    }

    setChanged();
    return stack.getCount();
  }

  /* InventoryUtil-like functions */

  private void updateContents() {
    contentsMap.clear();
    contentsUndamagedSet.clear();
    contentsNoNBTSet.clear();
    contentsUndamagedNoNBTSet.clear();
    for (ItemIdentifierStack _content : contents) {
      if (_content == null) continue;

      ItemIdentifier itemId = _content.getItem();
      contentsMap.merge(itemId, _content.getStackSize(), Integer::sum);
      contentsUndamagedSet.add(itemId
          .getUndamaged()); // add is cheaper than check then add; it just returns false if it is already there
      throw new NotImplementedException();
      /*contentsNoNBTSet.add(itemId
          .getIgnoringNBT()); // add is cheaper than check then add; it just returns false if it is already there
      contentsUndamagedNoNBTSet.add(itemId.getIgnoringNBT()
          .getUndamaged()); // add is cheaper than check then add; it just returns false if it is
           already there
       */
    }
  }

  @Override
  public int itemCount(ItemIdentifier item) {
    return this.contentsMap.getOrDefault(item, 0);
  }

  @Override
  public Map<ItemIdentifier, Integer> getItemsAndCount() {
    return this.contentsMap;
  }

  @Override
  public boolean containsItem(@Nullable ItemIdentifier item) {
    return this.contentsMap.containsKey(item);
  }

  @Override
  public boolean containsUndamagedItem(final ItemIdentifier item) {
    return this.contentsUndamagedSet.contains(item);
  }

  @Override
  public boolean containsExcludeNBTItem(final ItemIdentifier item) {
    return this.contentsNoNBTSet.contains(item);
  }

  @Override
  public boolean containsUndamagedExcludeNBTItem(final ItemIdentifier item) {
    return this.contentsUndamagedNoNBTSet.contains(item);
  }

  @Override
  public boolean isEmpty() {
    return this.contentsMap.isEmpty();
  }

  @Override
  public void clearContent() {
    Arrays.fill(contents, null);
    updateContents();
  }

  @Override
  public void clearInventorySlotContents(int i) {
    this.contents[i] = null;
    updateContents();
  }

  @Override
  public void recheckStackLimit() {
    for (ItemIdentifierStack content : contents) {
      if (content != null) {
        content.setStackSize(Math.min(content.getStackSize(), stackLimit));
      }
    }
  }

  private boolean isInvalidStack(ItemStack stack) {
    if (isLiquidInventory && !stack.isEmpty()) {
      throw new NotImplementedException();
      //return FluidIdentifier.get(stack) == null;
    }
    return false;
  }

  private boolean isValidStack(@Nullable ItemIdentifierStack stack) {
    if (stack == null) {
      return true;
    }
    if (isLiquidInventory) {
      throw new NotImplementedException();
      //return FluidIdentifier.get(stack.getItem()) != null;
    }
    return true;
  }

  @Override
  public Iterator<Tuple<ItemIdentifierStack, Integer>> iterator() {
    final Iterator<ItemIdentifierStack> iter = Arrays.asList(contents).iterator();
    return new Iterator<>() {

      int pos = -1;

      @Override
      public boolean hasNext() {
        return iter.hasNext();
      }

      @Override
      public Tuple<ItemIdentifierStack, Integer> next() {
        pos++;
        return new Tuple<>(iter.next(), pos);
      }
    };
  }

  public void clearGrid() {
    for (int i = 0; i < getContainerSize(); i++) {
      this.contents[i] = null;
    }
    updateContents();
  }

  @Override
  public List<String> getClientInformation() {
    return Arrays.stream(contents)
        .filter(Objects::nonNull)
        .map(String::valueOf)
        .collect(Collectors.toList());
  }

  @Override
  public Iterable<Tuple<ItemIdentifierStack, Integer>> contents() {
    return this;
  }

  @Override
  @NotNull
  public SlotAccess getSlotAccess() {
    return slotAccess;
  }
}
