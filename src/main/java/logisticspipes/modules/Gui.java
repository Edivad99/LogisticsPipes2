package logisticspipes.modules;

import logisticspipes.network.to_client.container.ModuleCoordinatesGuiProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface Gui extends MenuProvider {

  default void openMenu(ServerPlayer serverPlayer) {
    serverPlayer.openMenu(this, buf -> getProvider().encode(buf));
  }

  ModuleCoordinatesGuiProvider getProvider();

  @Override
  default AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
    return getProvider().getContainer(containerId, player);
  }
}
