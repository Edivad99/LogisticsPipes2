package logisticspipes.property.layer;

import logisticspipes.property.Property

class SimplePropertyOverlay<T : Any, P : Property<T>>(private val sourceProperty: P) :
  PropertyOverlay<T, P> {
  private var isPropertyCopied: Boolean = false
  private lateinit var copiedProperty: P

  override fun <V> read(func: (P) -> V): V =
    if (isPropertyCopied) func(copiedProperty) else func(sourceProperty)

  override fun <V> write(func: (P) -> V): V {
    if (!isPropertyCopied) {
      @Suppress("UNCHECKED_CAST") // as specified by copyProperty
      copiedProperty = sourceProperty.copyProperty() as P
      isPropertyCopied = true
    }
    return func(copiedProperty)
  }

  override fun isWriteMode(): Boolean = isPropertyCopied
}
