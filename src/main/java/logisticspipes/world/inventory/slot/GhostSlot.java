package logisticspipes.world.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

public class GhostSlot extends Slot {

  public GhostSlot(Container container, int slot, int x, int y) {
    super(container, slot, x, y);
  }

  @Override
  public int getMaxStackSize() {
    return 0;
  }

  @Override
  public boolean mayPickup(Player player) {
    return false;
  }
}
