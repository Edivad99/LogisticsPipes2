package logisticspipes.world.item;

import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;
import logisticspipes.interfaces.ILevelProvider;
import logisticspipes.interfaces.IPipeServiceProvider;
import logisticspipes.logisticspipes.ItemModuleInformationManager;
import logisticspipes.modules.LogisticsModule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class ItemModule extends Item {

  private final Module module;

  public ItemModule(Module module, Properties properties) {
    super(properties);
    this.module = module;
  }

  @Nullable
  public static LogisticsModule getLogisticsModule(Player player, int invSlot) {
    ItemStack item = player.getInventory().items.get(invSlot);
    if (item.isEmpty() || !(item.getItem() instanceof ItemModule itemModule)) {
      return null;
    }
    LogisticsModule module = itemModule.getModuleForItem(item, null, player::level, null);
    if (module == null) {
      return null;
    }
    module.registerPosition(LogisticsModule.ModulePositionType.IN_HAND, invSlot);
    ItemModuleInformationManager.readInformation(item, module, player.registryAccess());
    return module;
  }

  @Nullable
  private LogisticsModule getModuleForItem(ItemStack itemStack, @Nullable LogisticsModule currentModule,
      @Nullable ILevelProvider level, @Nullable IPipeServiceProvider service) {
    if (itemStack.isEmpty()) {
      return null;
    }
    if (itemStack.getItem() != this) {
      return null;
    }
    return this.getModule(currentModule, level, service);
  }

  private LogisticsModule getModule(@Nullable LogisticsModule currentModule,
      @Nullable ILevelProvider level, @Nullable IPipeServiceProvider service) {
    if (currentModule != null) {
      if (this.module.getILogisticsModuleClass().equals(currentModule.getClass())) {
        return currentModule;
      }
    }
    LogisticsModule newModule = this.module.getILogisticsModule();
    newModule.registerHandler(level, service);
    return newModule;
  }

  public static class Module {

    private final Supplier<? extends LogisticsModule> moduleConstructor;
    private final Class<? extends LogisticsModule> moduleClass;

    Module(Supplier<? extends LogisticsModule> moduleConstructor) {
      this.moduleConstructor = moduleConstructor;
      this.moduleClass = moduleConstructor.get().getClass();
    }

    private LogisticsModule getILogisticsModule() {
      return moduleConstructor.get();
    }

    private Class<? extends LogisticsModule> getILogisticsModuleClass() {
      return moduleClass;
    }

  }
}
