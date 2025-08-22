package logisticspipes.property

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag

/**
 * Holds a [properties] list and can read and write [CompoundTag][net.minecraft.nbt.CompoundTag]
 * via [INBTSerializable<CompoundTag>][net.neoforged.neoforge.common.util.INBTSerializable].
 */
interface PropertyHolder {
  val properties: List<Property<*>>

  companion object {
    @JvmStatic
    fun serializeNBT(provider: HolderLookup.Provider, tag: CompoundTag, holder: PropertyHolder) {
      holder.properties.serializeNBT(provider, tag)
    }

    @JvmStatic
    fun deserializeNBT(provider: HolderLookup.Provider, tag: CompoundTag, holder: PropertyHolder) =
      holder.properties.deserializeNBT(provider, tag)
  }
}
