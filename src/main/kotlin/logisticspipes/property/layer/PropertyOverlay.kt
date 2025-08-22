package logisticspipes.property.layer

import logisticspipes.property.Property

interface PropertyOverlay<T, P : Property<T>> {

  fun <V> read(func: (P) -> V): V
  fun <V> write(func: (P) -> V): V
  fun isWriteMode(): Boolean
}
