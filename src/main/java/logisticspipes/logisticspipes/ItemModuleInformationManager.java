package logisticspipes.logisticspipes;

import logisticspipes.modules.LogisticsModule;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public class ItemModuleInformationManager {


  public static void readInformation(ItemStack stack, LogisticsModule module,
      HolderLookup.Provider provider) {
    if (stack.has(DataComponents.CUSTOM_DATA)) {
      var tag = stack.get(DataComponents.CUSTOM_DATA).copyTag();
      if (tag.contains("moduleInformation")) {
        module.deserializeNBT(provider, tag.getCompound("moduleInformation"));
      }
    }
  }
}
