package logisticspipes.property

import java.util.Objects
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.properties.Delegates
import kotlin.reflect.KProperty

abstract class ValueProperty<V>(initialValue: V) : Property<V> {

  override val propertyObservers: CopyOnWriteArraySet<(Property<V>) -> Unit> = CopyOnWriteArraySet()

  var value: V by Delegates.observable(initialValue) { _: KProperty<*>, oldValue: V, newValue: V ->
    if (oldValue != newValue) {
      iChanged()
    }
  }

  override fun equals(other: Any?): Boolean =
    other is ValueProperty<*> && tagKey == other.tagKey && value == other.value

  override fun hashCode(): Int = Objects.hash(value, tagKey)

  override fun toString(): String = "Property($value)"
}
