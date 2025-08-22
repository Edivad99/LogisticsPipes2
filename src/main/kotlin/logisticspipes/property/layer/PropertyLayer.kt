package logisticspipes.property.layer

import logisticspipes.property.ObserverCallback
import logisticspipes.property.Property
import logisticspipes.property.PropertyHolder
import logisticspipes.property.ValueProperty
import java.util.BitSet


/**
 * The property is created with a list of properties that are not being written to.
 * A layer of a property can be retrieved by calling [overlay] with the original property.
 * Whenever a layer receives a write access, the underlying property will be copied to a new property on the [upperLayer].
 * A list of changed properties can be retrieved with [properties],
 * which e.g. can be used with [logisticspipes.network.packets.pipe.PipePropertiesUpdate].
 */
open class PropertyLayer(propertiesIn: Collection<Property<*>>) : PropertyHolder {
  private val lowerLayer: List<Property<*>> = propertiesIn.toList()
  private val upperLayer: MutableList<Property<*>?> = MutableList(propertiesIn.size) { null }
  private val changedIndices: BitSet = BitSet(propertiesIn.size)
  private val observersToRemove: MutableMap<Int, ObserverCallback<*>> = mutableMapOf()

  /**
   * A list consisting only of changed [properties][Property] on this [PropertyLayer].
   */
  override val properties: List<Property<*>>
    get() = changedIndices.stream().mapToObj { upperLayer[it]!! }.toList()

  private fun prepareWrite(idx: Int) {
    upperLayer[idx] = lowerLayer[idx].also { upperLayerProperty ->
      upperLayerProperty.addObserver {
        // set to changed once the copied property is actually changed
        changedIndices.set(idx)
        observersToRemove.remove(idx)?.also { obs ->
          lowerLayer[idx].propertyObservers.remove(obs)
          upperLayerProperty.addObserver(obs)
          obs(upperLayerProperty)
        }
      }
    }
  }

  private fun lookupIndex(prop: Property<*>, propList: List<Property<*>>): Int =
    propList.indexOfFirst { other -> prop === other }.takeUnless { it == -1 }
      ?: throw IllegalArgumentException("Property <$prop> not in this layer")

  fun <T, P : ValueProperty<T>> overlay(valueProp: P): ValuePropertyOverlay<T, P> =
    ValuePropertyOverlayImpl(lookupIndex(valueProp, lowerLayer))

  fun <T, P : Property<T>> overlay(prop: P): PropertyOverlay<T, P> =
    PropertyOverlayImpl(lookupIndex(prop, lowerLayer))

  @Suppress("UNCHECKED_CAST")
  fun <T, P : Property<T>> writeProp(prop: P): P {
    val idx = lookupIndex(prop, lowerLayer)
    if (!changedIndices.get(idx)) {
      prepareWrite(idx)
    }
    return upperLayer[idx]!! as P
  }

  @Suppress("UNCHECKED_CAST")
  fun <T, P : Property<T>> addObserver(prop: P, observer: ObserverCallback<T>) {
    val idx = lookupIndex(prop, lowerLayer)
    if (changedIndices.get(idx)) {
      (upperLayer[idx]!! as P).addObserver(observer)
    } else {
      observersToRemove[idx] = observer as ObserverCallback<*>
      (lowerLayer[idx] as P).addObserver(observer)
    }
  }

  fun unregister() = observersToRemove.forEach { lowerLayer[it.key].propertyObservers.remove(it.value) }

  open inner class PropertyOverlayImpl<T, P : Property<T>>(private val idx: Int) : PropertyOverlay<T, P> {

    @Suppress("UNCHECKED_CAST")
    protected fun lookupRead(): P = if (changedIndices.get(idx)) {
      upperLayer[idx]!! as P
    } else lowerLayer[idx] as P

    @Suppress("UNCHECKED_CAST")
    protected fun lookupWrite(): P {
      if (!changedIndices.get(idx)) {
        prepareWrite(idx)
      }
      return upperLayer[idx]!! as P
    }

    override fun <V> read(func: (P) -> V): V = func(lookupRead())

    override fun <V> write(func: (P) -> V): V = func(lookupWrite())

    override fun isWriteMode(): Boolean = changedIndices.get(idx)
  }

  inner class ValuePropertyOverlayImpl<T, P : ValueProperty<T>>(idx: Int) :
    PropertyOverlayImpl<T, P>(idx), ValuePropertyOverlay<T, P> {
      override fun get(): T = lookupRead().value

      override fun set(value: T) {
        lookupRead().value = value
      }
    }
}
