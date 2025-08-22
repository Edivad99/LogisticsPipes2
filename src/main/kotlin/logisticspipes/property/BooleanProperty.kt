package logisticspipes.property

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag

class BooleanProperty(initialValue: Boolean, override val tagKey: String) : ValueProperty<Boolean>(initialValue) {

    override fun deserializeNBT(provider: HolderLookup.Provider, tag: CompoundTag) {
        if (tag.contains(tagKey)) {
            value = tag.getBoolean(tagKey)
        }
    }

    override fun serializeNBT(provider: HolderLookup.Provider): CompoundTag {
        val tag = CompoundTag()
        tag.putBoolean(tagKey, value)
        return tag
    }

    override fun copyValue(): Boolean = value

    override fun copyProperty(): BooleanProperty = BooleanProperty(copyValue(), tagKey)

    fun toggle(): Boolean = (!value).also { value = it }
}
