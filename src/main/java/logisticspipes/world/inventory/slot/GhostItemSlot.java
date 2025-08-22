package logisticspipes.world.inventory.slot;

import net.minecraft.world.Container;

public class GhostItemSlot extends GhostSlot implements Type.Item {

  public GhostItemSlot(Container container, int slot, int x, int y) {
    super(container, slot, x, y);
  }
}
