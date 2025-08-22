package logisticspipes.property

import net.minecraft.nbt.CompoundTag
import net.neoforged.neoforge.common.util.INBTSerializable
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Properties follow a standard observer pattern by notifying on every write access.
 */
interface Property<V> : INBTSerializable<CompoundTag> {
  val tagKey: String
  val propertyObservers: CopyOnWriteArraySet<ObserverCallback<V>>

  fun iChanged() = propertyObservers.forEach { observer -> observer.invoke(this) }
  fun <T> T.alsoIChanged(): T = this.also { iChanged() }
  fun addObserver(callback: ObserverCallback<V>) = propertyObservers.add(callback)
  fun removeObserver(callback: ObserverCallback<V>) = propertyObservers.remove(callback)
  fun copyValue(): V

  /**
   * Copies the property and its current value. Must always return property of same class as the callee.
   */
  fun copyProperty(): Property<out V>
}
