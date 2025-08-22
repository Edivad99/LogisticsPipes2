package logisticspipes.property

import logisticspipes.connection.Adjacent
import logisticspipes.connection.DynamicAdjacent
import logisticspipes.connection.NoAdjacent
import logisticspipes.connection.SingleAdjacent
import logisticspipes.pipes.basic.CoreRoutedPipe
import logisticspipes.utils.ConnectionType
import logisticspipes.utils.EnumFacingUtil
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag

class AdjacentProperty @JvmOverloads constructor(
  defaultValue: Adjacent = NoAdjacent,
  private val pipe: CoreRoutedPipe,
  override val tagKey: String
) : ValueProperty<Adjacent>(defaultValue) {

  override fun copyValue(): Adjacent = value // Adjacent is immutable

  override fun copyProperty(): AdjacentProperty = AdjacentProperty(value, pipe, tagKey)

  override fun deserializeNBT(provider: HolderLookup.Provider, tag: CompoundTag) {
    if (tag.contains(tagKey)) {
      val adjacentConnectionsTagList = tag.getList(tagKey, Tag.TAG_STRING.toInt())
      assert(adjacentConnectionsTagList.size in 0..6)
      if (adjacentConnectionsTagList.size == 0) {
        value = NoAdjacent
        return
      }
      val adjacentConnections = (0..5).map { idx -> adjacentConnectionsTagList.getString(idx) }
      val activeConnections = adjacentConnections.withIndex().filter { it.value.isNotBlank() }
      value = when (activeConnections.size) {
        0 -> NoAdjacent
        1 -> SingleAdjacent(
          parent = pipe,
          dir = EnumFacingUtil.getOrientation(activeConnections[0].index)!!,
          adjacentType = ConnectionType.valueOf(activeConnections[0].value),
        )
        else -> DynamicAdjacent(
          parent = pipe,
          cache = Array(6) { idx ->
            adjacentConnections[idx].takeIf { it.isNotBlank() }?.let(ConnectionType::valueOf)
          }
        )
      }
    }
  }

  override fun serializeNBT(provider: HolderLookup.Provider): CompoundTag {
    val tag = CompoundTag()
    tag.put(tagKey, ListTag().also { list ->
      if (value == NoAdjacent) {
        return@also
      }
      Direction.entries.toTypedArray().map { dir -> StringTag.valueOf(value[dir]?.name ?: "") }.forEach(list::add)
    })
    return tag
  }

  fun getDirectionOrNull(): Direction? = (value as? SingleAdjacent)?.dir
}
