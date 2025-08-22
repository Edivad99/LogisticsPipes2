package logisticspipes.property

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag

typealias ObserverCallback<V> = (Property<V>) -> Unit

fun Collection<Property<*>>.addObserver(callback: ObserverCallback<*>) =
  forEach { prop -> prop.addObserver(callback) }

fun Collection<Property<*>>.removeObserver(callback: ObserverCallback<*>) =
  forEach { prop -> prop.removeObserver(callback) }

fun Collection<Property<*>>.deserializeNBT(provider: HolderLookup.Provider, tag: CompoundTag) =
  forEach { prop -> prop.deserializeNBT(provider, tag.getCompound(prop.tagKey)) }

fun Collection<Property<*>>.serializeNBT(provider: HolderLookup.Provider, tag: CompoundTag) {
  for (prop in this) {
    tag.put(prop.tagKey, prop.serializeNBT(provider))
  }
}
