package logisticspipes.property

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag

class NullableEnumProperty<E : Enum<E>>(
  private val defaultValue: E?,
  override val tagKey: String,
  private val enumValues: Array<E>,
) : ValueProperty<E?>(defaultValue) {

  override fun deserializeNBT(provider: HolderLookup.Provider, tag: CompoundTag) {
    if (tag.contains(tagKey)) {
      val ordinalValue = tag.getInt(tagKey)
      value = if (ordinalValue == -1) null else enumValues.getOrNull(ordinalValue) ?: defaultValue
    }
  }

  override fun serializeNBT(provider: HolderLookup.Provider): CompoundTag {
    val tag = CompoundTag()
    value?.let { tag.putInt(tagKey, it.ordinal) } ?: tag.putInt(tagKey, -1)
    return tag
  }

  override fun copyValue(): E? = value

  override fun copyProperty(): NullableEnumProperty<out E> =
    NullableEnumProperty(defaultValue, tagKey, enumValues).also { it.value = copyValue() }

  /**
   * This will throw a NPE when the current value is null.
   */
  fun next() = (enumValues.getOrNull(value!!.ordinal + 1) ?: enumValues[0]).also { value = it }
}
