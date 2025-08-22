package logisticspipes.world.inventory.slot;

import java.util.EnumSet;
import java.util.function.Supplier;
import logisticspipes.property.IBitSet;
import logisticspipes.util.FuzzyFlag;
import net.minecraft.world.Container;

public class FuzzyItemSlot extends GhostSlot implements Type.Item, Type.Fuzzy {

  private final EnumSet<FuzzyFlag> usedFlags;
  private final Supplier<IBitSet> flagGetter;

  public FuzzyItemSlot(Container container, int slot, int x, int y, EnumSet<FuzzyFlag> usedFlags,
      Supplier<IBitSet> flagGetter) {
    super(container, slot, x, y);
    this.usedFlags = usedFlags;
    this.flagGetter = flagGetter;
  }
}
