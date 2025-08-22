package logisticspipes.property.layer

import logisticspipes.property.ValueProperty

interface ValuePropertyOverlay<T, P : ValueProperty<T>> : PropertyOverlay<T, P> {

  fun get(): T
  fun set(value: T)
}
